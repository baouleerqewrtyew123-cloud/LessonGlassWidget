package com.lessonglass.widget

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lessonglass.widget.ai.ImagePreparer
import com.lessonglass.widget.ai.ScheduleAiClient
import com.lessonglass.widget.data.AiProfile
import com.lessonglass.widget.data.AiSettings
import com.lessonglass.widget.data.AppTheme
import com.lessonglass.widget.data.AppearanceSettings
import com.lessonglass.widget.data.Lesson
import com.lessonglass.widget.data.Schedule
import com.lessonglass.widget.data.ScheduleRepository
import com.lessonglass.widget.data.VacationCalendar
import com.lessonglass.widget.data.VacationPeriod
import com.lessonglass.widget.data.Weekday
import com.lessonglass.widget.data.pluralLessons
import com.lessonglass.widget.widget.ScheduleWidgetProvider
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

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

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
        ScheduleWidgetProvider.updateAll(appContext)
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

    private fun applySchedule(
        schedule: Schedule,
        resetImportAfterManualEdit: Boolean = true,
    ) {
        val clean = schedule.sanitized()
        _schedule.value = clean
        repository.saveSchedule(clean)
        ScheduleWidgetProvider.updateAll(appContext)
        if (resetImportAfterManualEdit && _importState.value is ImportUiState.Success) {
            _importState.value = ImportUiState.Idle
        }
    }

    companion object {
        const val MAX_IMAGES = 7
    }
}
