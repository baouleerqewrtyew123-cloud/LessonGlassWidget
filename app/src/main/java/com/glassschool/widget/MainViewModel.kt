package com.glassschool.widget

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.glassschool.widget.ai.ImagePreparer
import com.glassschool.widget.ai.ScheduleAiClient
import com.glassschool.widget.data.AiProfile
import com.glassschool.widget.data.AiSettings
import com.glassschool.widget.data.AppTheme
import com.glassschool.widget.data.AppearanceSettings
import com.glassschool.widget.data.BackgroundSettings
import com.glassschool.widget.data.DayOffSettings
import com.glassschool.widget.data.EventCountdown
import com.glassschool.widget.data.Lesson
import com.glassschool.widget.data.ReminderSettings
import com.glassschool.widget.data.Schedule
import com.glassschool.widget.data.ScheduleRepository
import com.glassschool.widget.data.VacationCalendar
import com.glassschool.widget.data.VacationPeriod
import com.glassschool.widget.data.Weekday
import com.glassschool.widget.data.pluralLessons
import com.glassschool.widget.reminders.ReminderScheduler
import com.glassschool.widget.widget.ScheduleWidgetProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

sealed interface ImportUiState {
    data object Idle : ImportUiState

    data class Loading(
        val providerTitle: String,
        val model: String,
        val imageCount: Int,
    ) : ImportUiState

    data class Success(val schedule: Schedule) : ImportUiState
    data class Error(val message: String) : ImportUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val repository = ScheduleRepository(appContext)

    private val _schedule = MutableStateFlow(repository.loadSchedule())
    val schedule: StateFlow<Schedule> = _schedule.asStateFlow()

    private val _vacations = MutableStateFlow(repository.loadVacations())
    val vacations: StateFlow<List<VacationPeriod>> = _vacations.asStateFlow()

    private val _theme = MutableStateFlow(repository.loadTheme())
    val theme: StateFlow<AppTheme> = _theme.asStateFlow()

    private val _aiSettings = MutableStateFlow(repository.loadAiSettings())
    val aiSettings: StateFlow<AiSettings> = _aiSettings.asStateFlow()

    private val _appearance = MutableStateFlow(repository.loadAppearance())
    val appearance: StateFlow<AppearanceSettings> = _appearance.asStateFlow()

    private val _selectedImages = MutableStateFlow<List<Uri>>(emptyList())
    val selectedImages: StateFlow<List<Uri>> = _selectedImages.asStateFlow()

    private val _importState = MutableStateFlow<ImportUiState>(ImportUiState.Idle)
    val importState: StateFlow<ImportUiState> = _importState.asStateFlow()

    private val _dayOffs = MutableStateFlow(repository.loadDayOffs())
    val dayOffs: StateFlow<DayOffSettings> = _dayOffs.asStateFlow()

    private val _reminder = MutableStateFlow(repository.loadReminder())
    val reminder: StateFlow<ReminderSettings> = _reminder.asStateFlow()

    private val _eventCountdown = MutableStateFlow(repository.loadEventCountdown())
    val eventCountdown: StateFlow<EventCountdown> = _eventCountdown.asStateFlow()

    private val _background = MutableStateFlow(repository.loadBackground())
    val background: StateFlow<BackgroundSettings> = _background.asStateFlow()

    private val _onboardingDone = MutableStateFlow(repository.loadOnboardingDone())
    val onboardingDone: StateFlow<Boolean> = _onboardingDone.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        ReminderScheduler.schedule(appContext)
    }

    fun clearMessage() {
        _message.value = null
    }

    fun setTheme(theme: AppTheme) {
        _theme.value = theme
        repository.saveTheme(theme)
        ScheduleWidgetProvider.updateAll(appContext)
    }

    fun saveVacations(periods: List<VacationPeriod>) {
        val clean = VacationCalendar.sanitize(periods)
        _vacations.value = clean
        repository.saveVacations(clean)
        refreshWidgetsAndReminders()
    }

    fun saveDayOffs(settings: DayOffSettings) {
        val clean = settings.sanitize()
        _dayOffs.value = clean
        repository.saveDayOffs(clean)
        refreshWidgetsAndReminders()
    }

    fun saveReminder(settings: ReminderSettings) {
        val clean = settings.normalized()
        _reminder.value = clean
        repository.saveReminder(clean)
        ReminderScheduler.schedule(appContext)
    }

    fun saveEventCountdown(event: EventCountdown) {
        val clean = event.sanitize()
        _eventCountdown.value = clean
        repository.saveEventCountdown(clean)
        ScheduleWidgetProvider.updateAll(appContext)
        _message.value = if (clean.isSet) "Отсчёт добавлен в виджет" else "Отсчёт убран"
    }

    fun saveBackground(settings: BackgroundSettings) {
        val clean = settings.normalized()
        _background.value = clean
        repository.saveBackground(clean)
        ScheduleWidgetProvider.updateAll(appContext)
    }

    fun importBackgroundImage(uri: Uri) {
        viewModelScope.launch {
            try {
                val updated = withContext(Dispatchers.IO) {
                    repository.importBackgroundImage(uri)
                }
                _background.value = updated
                ScheduleWidgetProvider.updateAll(appContext)
                _message.value = "Фон установлен"
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                _message.value = error.message?.takeIf { it.isNotBlank() }
                    ?: "Не удалось загрузить изображение"
            }
        }
    }

    fun clearBackgroundImage() {
        val updated = repository.clearBackgroundImage()
        _background.value = updated
        ScheduleWidgetProvider.updateAll(appContext)
        _message.value = "Своё фото убрано"
    }

    fun completeOnboarding() {
        repository.saveOnboardingDone(true)
        _onboardingDone.value = true
    }

    fun showOnboardingAgain() {
        repository.saveOnboardingDone(false)
        _onboardingDone.value = false
    }

    fun previewFontScale(scale: Float) {
        _appearance.value = _appearance.value.copy(
            fontScale = scale.coerceIn(
                AppearanceSettings.MIN_FONT_SCALE,
                AppearanceSettings.MAX_FONT_SCALE,
            ),
        )
    }

    fun saveAppearance(settings: AppearanceSettings) {
        var clean = settings.normalized()
        if (clean.hasCustomFont && !File(clean.customFontPath).exists()) {
            clean = clean.copy(customFontName = "", customFontPath = "")
        }
        _appearance.value = clean
        repository.saveAppearance(clean)
        ScheduleWidgetProvider.updateAll(appContext)
    }

    fun resetCustomFont() {
        saveAppearance(
            _appearance.value.copy(
                customFontName = "",
                customFontPath = "",
            ),
        )
        _message.value = "Свой шрифт сброшен"
    }

    fun importFont(uri: Uri) {
        viewModelScope.launch {
            try {
                val updated = withContext(Dispatchers.IO) {
                    repository.importCustomFont(uri)
                }
                _appearance.value = updated
                ScheduleWidgetProvider.updateAll(appContext)
                _message.value = "Шрифт «${updated.customFontName}» применён"
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                _message.value = error.message?.takeIf { it.isNotBlank() }
                    ?: "Не удалось импортировать шрифт"
            }
        }
    }

    fun saveAiSettings(settings: AiSettings) {
        val normalized = settings.copy(
            profiles = settings.profiles.mapValues { (_, profile) ->
                AiProfile(
                    baseUrl = profile.baseUrl.trim(),
                    model = profile.model.trim(),
                    apiKey = profile.apiKey.trim(),
                )
            },
        )
        _aiSettings.value = normalized
        val saved = repository.saveAiSettings(normalized)
        _message.value = if (saved) {
            "Настройки AI сохранены"
        } else {
            "Не удалось сохранить API-ключ в Android Keystore"
        }
    }

    fun onImagesPicked(uris: List<Uri>) {
        if (_importState.value is ImportUiState.Loading) return
        _selectedImages.value = (_selectedImages.value + uris)
            .distinctBy { it.toString() }
            .take(MAX_IMAGES)
        if (_importState.value !is ImportUiState.Idle) {
            _importState.value = ImportUiState.Idle
        }
    }

    fun removeImage(uri: Uri) {
        if (_importState.value is ImportUiState.Loading) return
        _selectedImages.value = _selectedImages.value.filterNot { it == uri }
        if (_importState.value is ImportUiState.Success || _importState.value is ImportUiState.Error) {
            _importState.value = ImportUiState.Idle
        }
    }

    fun resetImport() {
        if (_importState.value is ImportUiState.Loading) return
        _selectedImages.value = emptyList()
        _importState.value = ImportUiState.Idle
    }

    fun recognizeSchedule() {
        if (_importState.value is ImportUiState.Loading) return
        val images = _selectedImages.value
        if (images.isEmpty()) {
            _message.value = "Сначала выберите фото расписания"
            return
        }

        val settings = _aiSettings.value
        val provider = settings.activeProvider
        val profile = settings.activeProfile
        val model = profile.model.trim().ifEmpty { provider.defaultModel }
        val baseUrl = profile.baseUrl.trim().ifEmpty { provider.defaultBaseUrl }

        val validationError = when {
            provider.keyRequired && profile.apiKey.isBlank() ->
                "Укажите API-ключ для ${provider.title} в настройках"
            model.isBlank() -> "Укажите модель AI в настройках"
            baseUrl.isBlank() -> "Укажите Base URL API в настройках"
            else -> null
        }
        if (validationError != null) {
            _importState.value = ImportUiState.Error(validationError)
            return
        }

        _importState.value = ImportUiState.Loading(
            providerTitle = provider.title,
            model = model,
            imageCount = images.size,
        )

        viewModelScope.launch {
            try {
                val recognized = withContext(Dispatchers.IO) {
                    val prepared = images.map { uri -> ImagePreparer.prepare(appContext, uri) }
                    ScheduleAiClient.recognize(settings, prepared)
                }
                applySchedule(recognized, resetImportAfterManualEdit = false)
                _importState.value = ImportUiState.Success(recognized)
                _message.value = "Расписание сохранено: ${pluralLessons(recognized.totalLessons)}"
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                _importState.value = ImportUiState.Error(
                    error.message?.takeIf { it.isNotBlank() }
                        ?: "Не удалось распознать расписание",
                )
            }
        }
    }

    fun saveLesson(day: Weekday, original: Lesson?, lesson: Lesson) {
        val lessons = _schedule.value.days[day].orEmpty().toMutableList()
        if (original != null) lessons.remove(original)
        lessons.add(lesson)
        val updated = Schedule(_schedule.value.days + (day to lessons)).sanitized()
        applySchedule(updated)
    }

    fun deleteLesson(day: Weekday, lesson: Lesson) {
        val remaining = _schedule.value.days[day].orEmpty().filterNot { it == lesson }
        val days = _schedule.value.days.toMutableMap()
        if (remaining.isEmpty()) days.remove(day) else days[day] = remaining
        applySchedule(Schedule(days))
    }

    fun clearDay(day: Weekday) {
        val days = _schedule.value.days.toMutableMap()
        days.remove(day)
        applySchedule(Schedule(days))
    }

    fun clearSchedule() {
        applySchedule(Schedule())
    }

    fun refreshWidgets() {
        ScheduleWidgetProvider.updateAll(appContext)
        _message.value = "Виджет обновлён"
    }

    private fun refreshWidgetsAndReminders() {
        ScheduleWidgetProvider.updateAll(appContext)
        ReminderScheduler.schedule(appContext)
    }

    private fun applySchedule(
        schedule: Schedule,
        resetImportAfterManualEdit: Boolean = true,
    ) {
        val clean = schedule.sanitized()
        _schedule.value = clean
        repository.saveSchedule(clean)
        refreshWidgetsAndReminders()
        if (resetImportAfterManualEdit && _importState.value is ImportUiState.Success) {
            _importState.value = ImportUiState.Idle
        }
    }

    companion object {
        const val MAX_IMAGES = 7
    }
}
