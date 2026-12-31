package com.glassschool.widget.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassschool.widget.data.AiProvider
import com.glassschool.widget.data.AiSettings
import com.glassschool.widget.data.AppTheme
import com.glassschool.widget.data.AppearanceSettings
import com.glassschool.widget.data.BackgroundSettings
import com.glassschool.widget.data.DayOffSettings
import com.glassschool.widget.data.FontPreset
import com.glassschool.widget.data.ReminderSettings
import com.glassschool.widget.data.TimeFormat
import com.glassschool.widget.data.VacationPeriod
import com.glassschool.widget.data.formatVacationRange
import com.glassschool.widget.data.formatVacationShortDate
import com.glassschool.widget.data.pluralLessons
import com.glassschool.widget.ui.theme.GlassCard
import com.glassschool.widget.ui.theme.LocalGlassPalette
import com.glassschool.widget.ui.theme.paletteFor
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: AiSettings,
    theme: AppTheme,
    appearance: AppearanceSettings,
    background: BackgroundSettings,
    dayOffs: DayOffSettings,
    reminder: ReminderSettings,
    vacations: List<VacationPeriod>,
    totalLessons: Int,
    onSaveVacations: (List<VacationPeriod>) -> Unit,
    onSaveDayOffs: (DayOffSettings) -> Unit,
    onSaveReminder: (ReminderSettings) -> Unit,
    onSaveBackground: (BackgroundSettings) -> Unit,
    onPickBackgroundImage: () -> Unit,
    onClearBackgroundImage: () -> Unit,
    onSaveAi: (AiSettings) -> Unit,
    onThemeChange: (AppTheme) -> Unit,
    onAppearanceSave: (AppearanceSettings) -> Unit,
    onFontScalePreview: (Float) -> Unit,
    onPickFont: () -> Unit,
    onResetCustomFont: () -> Unit,
    onClearAll: () -> Unit,
    onRefreshWidget: () -> Unit,
    onShowOnboarding: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    var draft by remember(settings) { mutableStateOf(settings) }
    var showKey by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var scaleDraft by remember(appearance.fontScale) {
        mutableFloatStateOf(appearance.fontScale)
    }
    var vacationEditor by remember { mutableStateOf<VacationEditorTarget?>(null) }

    val provider = draft.activeProvider
    val profile = draft.activeProfile

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            ScreenHeader(
                eyebrow = "Настройки",
                title = "Вид и напоминания",
                subtitle = "Тема, фон и тексты применяются сразу; настройки AI — по кнопке «Сохранить»",
            )
        }

        item { SectionLabel(text = "Фон и стекло", modifier = Modifier.padding(top = 8.dp)) }
        item {
            BackgroundSettingsCard(
                background = background,
                onSave = onSaveBackground,
                onPickImage = onPickBackgroundImage,
                onClearImage = onClearBackgroundImage,
            )
        }

        item { SectionLabel(text = "Внешний вид · ${AppTheme.entries.size} тем", modifier = Modifier.padding(top = 8.dp)) }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(8.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTheme.entries.chunked(2).forEach { rowThemes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowThemes.forEach { option ->
                                ThemeTile(
                                    option = option,
                                    selected = option == theme,
                                    onClick = { onThemeChange(option) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowThemes.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item { SectionLabel(text = "Шрифт и размер текста", modifier = Modifier.padding(top = 6.dp)) }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.accent.copy(alpha = 0.14f))
                                .border(1.dp, palette.accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Aa",
                                color = palette.accent,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.width(11.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Свой шрифт",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.size(2.dp))
                            Text(
                                text = if (appearance.hasCustomFont) {
                                    "«${appearance.customFontName}» — применён"
                                } else {
                                    "Импортируйте .ttf или .otf с устройства"
                                },
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (appearance.hasCustomFont) {
                            Spacer(Modifier.width(6.dp))
                            GlassPill(
                                text = "Сбросить",
                                selected = false,
                                onClick = onResetCustomFont,
                            )
                        }
                    }

                    SecondaryButton(
                        text = if (appearance.hasCustomFont) {
                            "Заменить шрифт"
                        } else {
                            "Импортировать шрифт (.ttf / .otf)"
                        },
                        onClick = onPickFont,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(
                        text = "ВСТРОЕННЫЕ ВАРИАНТЫ",
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.0.sp,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FontPreset.entries.forEach { preset ->
                            GlassPill(
                                text = preset.title,
                                selected = !appearance.hasCustomFont && appearance.fontPreset == preset,
                                onClick = {
                                    onAppearanceSave(
                                        appearance.copy(
                                            fontPreset = preset,
                                            customFontName = "",
                                            customFontPath = "",
                                        ),
                                    )
                                },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Размер текста",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.size(2.dp))
                            Text(
                                text = "Применяется в приложении и на виджете",
                                color = Color.White.copy(alpha = 0.48f),
                                fontSize = 12.sp,
                            )
                        }
                        Text(
                            text = "${(scaleDraft * 100f).roundToInt()}%",
                            color = palette.accent,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Slider(
                        value = scaleDraft,
                        onValueChange = { raw ->
                            val stepped = (raw * 10f).roundToInt() / 10f
                            scaleDraft = stepped
                            onFontScalePreview(stepped)
                        },
                        onValueChangeFinished = {
                            onAppearanceSave(appearance.copy(fontScale = scaleDraft))
                        },
                        valueRange = AppearanceSettings.MIN_FONT_SCALE..AppearanceSettings.MAX_FONT_SCALE,
                        steps = 5,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.accent,
                            activeTrackColor = palette.accent,
                            inactiveTrackColor = Color.White.copy(alpha = 0.14f),
                            activeTickColor = palette.onAccent.copy(alpha = 0.35f),
                            inactiveTickColor = Color.White.copy(alpha = 0.2f),
                        ),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("80%", color = Color.White.copy(alpha = 0.35f), fontSize = 10.sp)
                        Text("100%", color = Color.White.copy(alpha = 0.35f), fontSize = 10.sp)
                        Text("140%", color = Color.White.copy(alpha = 0.35f), fontSize = 10.sp)
                    }
                    Text(
                        text = "На виджете меняются размер шрифта и формат времени; импортированный TTF/OTF применяется в интерфейсе приложения.",
                        color = Color.White.copy(alpha = 0.38f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                }
            }
        }

        item { SectionLabel(text = "Формат времени", modifier = Modifier.padding(top = 6.dp)) }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Как показывать время уроков, звонков и следующий предмет",
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TimeFormat.entries.forEach { format ->
                            GlassPill(
                                text = format.title,
                                selected = appearance.timeFormat == format,
                                onClick = {
                                    onAppearanceSave(appearance.copy(timeFormat = format))
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Text(
                        text = "Пример: ${appearance.timeFormat.sample}",
                        color = palette.accent.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        item { SectionLabel(text = "Напоминания", modifier = Modifier.padding(top = 6.dp)) }
        item {
            ReminderSettingsCard(
                reminder = reminder,
                onSave = onSaveReminder,
            )
        }

        item { SectionLabel(text = "Выходные", modifier = Modifier.padding(top = 6.dp)) }
        item {
            DayOffSettingsCard(
                dayOffs = dayOffs,
                onSave = onSaveDayOffs,
            )
        }

        item { SectionLabel(text = "Каникулы", modifier = Modifier.padding(top = 6.dp)) }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "У каждой школы свои даты каникул — укажите их сами. Виджет покажет, сколько дней до каникул и сколько осталось.",
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                    if (vacations.isEmpty()) {
                        Text(
                            text = "Каникулы пока не добавлены",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 13.sp,
                        )
                    } else {
                        vacations.forEachIndexed { index, period ->
                            VacationRow(
                                period = period,
                                onEdit = {
                                    vacationEditor = VacationEditorTarget(index, period)
                                },
                                onDelete = {
                                    onSaveVacations(
                                        vacations.filterIndexed { current, _ -> current != index },
                                    )
                                },
                            )
                        }
                    }
                    SecondaryButton(
                        text = "Добавить каникулы",
                        onClick = { vacationEditor = VacationEditorTarget(null, null) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.Add,
                    )
                }
            }
        }

        item { SectionLabel(text = "Нейросеть для фото", modifier = Modifier.padding(top = 6.dp)) }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Выберите провайдера. Gemini работает через нативный API Google, остальные — через OpenAI-совместимый /chat/completions.",
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AiProvider.entries.chunked(2).forEach { rowProviders ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowProviders.forEach { item ->
                                    ProviderChip(
                                        title = item.title,
                                        selected = item == provider,
                                        onClick = { draft = draft.copy(activeProvider = item) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (rowProviders.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    GlassTextField(
                        value = profile.apiKey,
                        onValueChange = { value ->
                            draft = draft.withProfile(provider, profile.copy(apiKey = value))
                        },
                        label = "API-ключ",
                        placeholder = provider.keyHint,
                        visualTransformation = if (showKey) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { showKey = !showKey }
                                    .padding(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (showKey) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = if (showKey) "Скрыть ключ" else "Показать ключ",
                                    tint = Color.White.copy(alpha = 0.55f),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        },
                    )
                    Text(
                        text = if (provider.keyRequired) {
                            "Ключ хранится только на устройстве и шифруется Android Keystore."
                        } else {
                            "Для локального API ключ можно оставить пустым. HTTP разрешён для localhost и домашней сети."
                        },
                        color = Color.White.copy(alpha = 0.42f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )

                    GlassTextField(
                        value = profile.model,
                        onValueChange = { value ->
                            draft = draft.withProfile(provider, profile.copy(model = value))
                        },
                        label = "Модель",
                        placeholder = provider.modelHint,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    )
                    Text(
                        text = "Пример: ${provider.modelHint}. Нужна vision-модель, которая понимает изображения.",
                        color = Color.White.copy(alpha = 0.42f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )

                    if (provider.editableBaseUrl) {
                        GlassTextField(
                            value = profile.baseUrl,
                            onValueChange = { value ->
                                draft = draft.withProfile(provider, profile.copy(baseUrl = value))
                            },
                            label = "Base URL",
                            placeholder = provider.defaultBaseUrl,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        )
                        Text(
                            text = "Можно указать адрес с /v1 (например, http://10.0.2.2:11434/v1 для Ollama) или полный путь …/chat/completions.",
                            color = Color.White.copy(alpha = 0.42f),
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                        )
                    } else {
                        Text(
                            text = "Endpoint: https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent",
                            color = Color.White.copy(alpha = 0.42f),
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                        )
                    }

                    PrimaryButton(
                        text = "Сохранить настройки AI",
                        onClick = { onSaveAi(draft) },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.AutoAwesome,
                    )
                }
            }
        }

        item { SectionLabel(text = "Виджет на главный экран", modifier = Modifier.padding(top = 6.dp)) }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(9.dp))
                    Text(
                        text = "4×2 · обновляется каждую секунду",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "1. Удерживайте палец на свободном месте рабочего стола.\n2. Выберите «Виджеты» → «GlassSchool».\n3. Перетащите «Расписание · GlassSchool» на экран.",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.size(12.dp))
                SecondaryButton(
                    text = "Обновить виджет сейчас",
                    onClick = onRefreshWidget,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.Refresh,
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "На виджете: следующий/текущий предмет, день, живой отсчёт до перемены, конца уроков или начала занятий. Кнопка ↻ обновляет вручную, нажатие на карточку открывает приложение.",
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }

        item { SectionLabel(text = "Данные", modifier = Modifier.padding(top = 6.dp)) }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Расписание на устройстве",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.size(2.dp))
                        Text(
                            text = if (totalLessons == 0) "Пока пусто" else "Сохранено: ${pluralLessons(totalLessons)}",
                            color = Color.White.copy(alpha = 0.52f),
                            fontSize = 12.sp,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = palette.accent.copy(alpha = if (totalLessons > 0) 0.9f else 0.3f),
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.size(12.dp))
                SecondaryButton(
                    text = "Очистить расписание",
                    onClick = { confirmClear = true },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = totalLessons > 0,
                    icon = Icons.Rounded.Delete,
                )
                Spacer(Modifier.size(10.dp))
                SecondaryButton(
                    text = "Пройти обучение заново",
                    onClick = onShowOnboarding,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.AutoAwesome,
                )
            }
        }

        item {
            Text(
                text = "GlassSchool · v1.4.0\nKotlin · Jetpack Compose · Android 16 (API 36) · без рекламы и трекеров",
                color = Color.White.copy(alpha = 0.3f),
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, start = 4.dp),
            )
        }
    }

    if (confirmClear) {
        ConfirmDialog(
            title = "Очистить всё расписание?",
            text = "Все уроки на все дни будут удалены. Виджет покажет подсказку добавить расписание. Это действие нельзя отменить.",
            confirmText = "Очистить всё",
            onConfirm = {
                onClearAll()
                confirmClear = false
            },
            onDismiss = { confirmClear = false },
        )
    }

    val editor = vacationEditor
    if (editor != null) {
        VacationEditDialog(
            originalIndex = editor.index,
            initial = editor.period,
            onDismiss = { vacationEditor = null },
            onSave = { period ->
                val updated = vacations.toMutableList()
                if (editor.index != null && editor.index in updated.indices) {
                    updated[editor.index] = period
                } else {
                    updated.add(period)
                }
                onSaveVacations(updated)
                vacationEditor = null
            },
        )
    }
}

private data class VacationEditorTarget(
    val index: Int?,
    val period: VacationPeriod?,
)

@Composable
private fun VacationRow(
    period: VacationPeriod,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.045f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), shape)
            .padding(start = 12.dp, top = 10.dp, end = 4.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = period.normalizedTitle,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.size(2.dp))
            Text(
                text = formatVacationRange(period),
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onEdit)
                .padding(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Изменить каникулы",
                tint = palette.accent,
                modifier = Modifier.size(19.dp),
            )
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onDelete)
                .padding(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Delete,
                contentDescription = "Удалить каникулы",
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VacationEditDialog(
    originalIndex: Int?,
    initial: VacationPeriod?,
    onDismiss: () -> Unit,
    onSave: (VacationPeriod) -> Unit,
) {
    val palette = LocalGlassPalette.current
    val today = remember { LocalDate.now() }
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var start by remember { mutableStateOf(initial?.start ?: today) }
    var end by remember { mutableStateOf(initial?.end ?: today.plusDays(7)) }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceSolid,
        title = {
            Text(
                text = if (originalIndex == null) "Добавить каникулы" else "Изменить каникулы",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassTextField(
                    value = title,
                    onValueChange = { title = it.take(40) },
                    label = "Название",
                    placeholder = "Например, Осенние",
                )
                VacationDateField(
                    label = "Начало каникул",
                    date = start,
                    onClick = { pickingStart = true },
                )
                VacationDateField(
                    label = "Конец каникул (включительно)",
                    date = end,
                    onClick = { pickingEnd = true },
                )
                error?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (end.isBefore(start)) {
                        error = "Конец каникул не может быть раньше начала"
                    } else {
                        onSave(VacationPeriod(start = start, end = end, title = title.trim()))
                    }
                },
            ) {
                Text(
                    text = "Сохранить",
                    color = palette.accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Отмена", color = Color.White.copy(alpha = 0.6f))
            }
        },
    )

    if (pickingStart) {
        VacationDatePickerDialog(
            initial = start,
            onDismiss = { pickingStart = false },
            onPick = { picked ->
                start = picked
                if (end.isBefore(start)) end = start
                error = null
                pickingStart = false
            },
        )
    }
    if (pickingEnd) {
        VacationDatePickerDialog(
            initial = end,
            onDismiss = { pickingEnd = false },
            onPick = { picked ->
                end = picked
                if (end.isBefore(start)) {
                    error = "Конец каникул не может быть раньше начала"
                } else {
                    error = null
                }
                pickingEnd = false
            },
        )
    }
}

@Composable
private fun VacationDateField(
    label: String,
    date: LocalDate,
    onClick: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.035f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp,
            )
            Spacer(Modifier.size(2.dp))
            Text(
                text = formatVacationShortDate(date),
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Icon(
            imageVector = Icons.Rounded.CalendarMonth,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(20.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VacationDatePickerDialog(
    initial: LocalDate,
    onDismiss: () -> Unit,
    onPick: (LocalDate) -> Unit,
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli(),
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = state.selectedDateMillis
                    if (millis != null) {
                        onPick(
                            Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate(),
                        )
                    } else {
                        onDismiss()
                    }
                },
            ) {
                Text("Готово")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        },
    ) {
        DatePicker(state = state, showModeToggle = false)
    }
}

@Composable
private fun ProviderChip(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                if (selected) palette.accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.045f),
            )
            .border(
                width = 1.dp,
                color = if (selected) palette.accent.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.1f),
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            color = if (selected) palette.accent else Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun ThemeTile(
    option: AppTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val preview = paletteFor(option)
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(
                if (selected) palette.accent.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.035f),
            )
            .border(
                width = 1.dp,
                color = if (selected) palette.accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.10f),
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            preview.accent,
                            preview.background,
                            preview.accentSecondary.copy(alpha = 0.7f),
                        ),
                    ),
                )
                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape),
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = option.title,
            color = Color.White,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Spacer(Modifier.width(3.dp))
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Выбрано",
                tint = palette.accent,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
