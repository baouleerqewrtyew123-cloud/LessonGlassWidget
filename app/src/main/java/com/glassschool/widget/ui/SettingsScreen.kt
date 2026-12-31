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
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassschool.widget.data.AiProvider
import com.glassschool.widget.data.AiSettings
import com.glassschool.widget.data.AppTheme
import com.glassschool.widget.data.AppearanceSettings
import com.glassschool.widget.data.BackgroundSettings
import com.glassschool.widget.data.DayOffSettings
import com.glassschool.widget.data.EventCountdown
import com.glassschool.widget.data.FontPreset
import com.glassschool.widget.data.ReminderSettings
import com.glassschool.widget.data.StyleMode
import com.glassschool.widget.data.TimeFormat
import com.glassschool.widget.data.VacationPeriod
import com.glassschool.widget.data.formatVacationRange
import com.glassschool.widget.data.formatVacationShortDate
import com.glassschool.widget.data.pluralLessons
import com.glassschool.widget.ui.theme.LocalGlassColors
import com.glassschool.widget.ui.theme.styleDescription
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
    eventCountdown: EventCountdown,
    totalLessons: Int,
    onSaveVacations: (List<VacationPeriod>) -> Unit,
    onSaveEventCountdown: (EventCountdown) -> Unit,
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
    val c = LocalGlassColors.current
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
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            MainHeader(
                title = "Настройки",
                subtitle = "Стиль, фон, напоминания, нейросеть и виджет",
            )
        }

        item { SectionLabel(text = "Стиль и стекло") }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(14.dp),
                shape = RoundedCornerShape(26.dp),
            ) {
                SegmentedControl(
                    options = listOf(
                        StyleMode.DEFAULT to "Обычный",
                        StyleMode.LIQUID_GLASS to "Liquid Glass",
                        StyleMode.FROSTED_GLASS to "Frosted Glass",
                    ),
                    selected = appearance.style,
                    onSelect = { style -> onAppearanceSave(appearance.copy(style = style)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = styleDescription(appearance.style),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }

        item { SectionLabel(text = "Фон и стекло") }
        item {
            BackgroundSettingsCard(
                background = background,
                onSave = onSaveBackground,
                onPickImage = onPickBackgroundImage,
                onClearImage = onClearBackgroundImage,
            )
        }

        item { SectionLabel(text = "Внешний вид · ${AppTheme.entries.size} палитр") }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(10.dp),
                shape = RoundedCornerShape(26.dp),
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

        item { SectionLabel(text = "Шрифт и размер текста") }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(16.dp),
                shape = RoundedCornerShape(26.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(c.accent.copy(alpha = 0.15f))
                                .border(1.dp, c.accent.copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Aa",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = c.accent,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Свой шрифт",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.textPrimary,
                            )
                            Text(
                                text = if (appearance.hasCustomFont) {
                                    "«${appearance.customFontName}» — применён"
                                } else {
                                    "Импортируйте .ttf или .otf с устройства"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (appearance.hasCustomFont) c.success else c.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (appearance.hasCustomFont) {
                            TextButton(onClick = onResetCustomFont) {
                                Text(
                                    text = "Сбросить",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.accent,
                                )
                            }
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
                        compact = true,
                    )

                    Text(
                        text = "ВСТРОЕННЫЕ ВАРИАНТЫ",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = c.textTertiary,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FontPreset.entries.forEach { preset ->
                            SelectableChip(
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

                    GlassSlider(
                        label = "Размер текста",
                        valueLabel = "${(scaleDraft * 100f).roundToInt()}%",
                        value = scaleDraft,
                        range = AppearanceSettings.MIN_FONT_SCALE..AppearanceSettings.MAX_FONT_SCALE,
                        steps = 5,
                        onValueChange = { raw ->
                            val stepped = (raw * 10f).roundToInt() / 10f
                            scaleDraft = stepped
                            onFontScalePreview(stepped)
                        },
                        onFinished = {
                            onAppearanceSave(appearance.copy(fontScale = scaleDraft))
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("80%", style = MaterialTheme.typography.labelSmall, color = c.textTertiary)
                        Text("100%", style = MaterialTheme.typography.labelSmall, color = c.textTertiary)
                        Text("140%", style = MaterialTheme.typography.labelSmall, color = c.textTertiary)
                    }
                    Text(
                        text = "Применяется в приложении и на виджете. На виджете меняются размер шрифта и формат времени; импортированный TTF/OTF применяется в интерфейсе приложения.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textTertiary,
                    )
                }
            }
        }

        item { SectionLabel(text = "Формат времени") }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(14.dp),
                shape = RoundedCornerShape(26.dp),
            ) {
                SegmentedControl(
                    options = TimeFormat.entries.map { it to it.title },
                    selected = appearance.timeFormat,
                    onSelect = { format -> onAppearanceSave(appearance.copy(timeFormat = format)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Пример: ${appearance.timeFormat.sample} — время уроков, звонков и следующего предмета.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }

        item { SectionLabel(text = "Напоминания") }
        item {
            ReminderSettingsCard(
                reminder = reminder,
                onSave = onSaveReminder,
            )
        }

        item { SectionLabel(text = "Выходные") }
        item {
            DayOffSettingsCard(
                dayOffs = dayOffs,
                onSave = onSaveDayOffs,
            )
        }

        item { SectionLabel(text = "Каникулы") }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(16.dp),
                shape = RoundedCornerShape(26.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "У каждой школы свои даты каникул — укажите их сами. Виджет покажет, сколько дней до каникул и сколько осталось.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                    )
                    if (vacations.isEmpty()) {
                        Text(
                            text = "Каникулы пока не добавлены",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textTertiary,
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
                        compact = true,
                    )
                }
            }
        }

        item { SectionLabel(text = "Свой отсчёт") }
        item {
            EventCountdownCard(
                event = eventCountdown,
                onSave = onSaveEventCountdown,
            )
        }

        item { SectionLabel(text = "Нейросеть для фото") }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(16.dp),
                shape = RoundedCornerShape(26.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Выберите провайдера. Gemini работает через нативный API Google, остальные — через OpenAI-совместимый /chat/completions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AiProvider.entries.chunked(2).forEach { rowProviders ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                rowProviders.forEach { item ->
                                    SelectableChip(
                                        text = item.title,
                                        selected = item == provider,
                                        onClick = { draft = draft.copy(activeProvider = item) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp),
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
                                    imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showKey) "Скрыть ключ" else "Показать ключ",
                                    tint = c.textSecondary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = if (provider.keyRequired) {
                            "Ключ хранится только на устройстве и шифруется Android Keystore."
                        } else {
                            "Для локального API ключ можно оставить пустым. HTTP разрешён для localhost и домашней сети."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textTertiary,
                    )

                    GlassTextField(
                        value = profile.model,
                        onValueChange = { value ->
                            draft = draft.withProfile(provider, profile.copy(model = value))
                        },
                        label = "Модель",
                        placeholder = provider.modelHint,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = "Пример: ${provider.modelHint}. Нужна vision-модель, которая понимает изображения.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textTertiary,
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
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = "Можно указать адрес с /v1 (например, http://10.0.2.2:11434/v1 для Ollama) или полный путь …/chat/completions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textTertiary,
                        )
                    } else {
                        Text(
                            text = "Endpoint: https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textTertiary,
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

        item { SectionLabel(text = "Виджет на главный экран") }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(16.dp),
                shape = RoundedCornerShape(26.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(
                        icon = Icons.Rounded.Palette,
                        tint = c.accent,
                        background = c.accent.copy(alpha = 0.12f),
                        size = 42.dp,
                        iconSize = 20.dp,
                    )
                    Spacer(Modifier.width(11.dp))
                    Text(
                        text = "4×2 · обновляется каждую секунду",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary,
                    )
                }
                Spacer(Modifier.size(10.dp))
                Text(
                    text = "1. Удерживайте палец на свободном месте рабочего стола.\n2. Выберите «Виджеты» → «GlassSchool».\n3. Перетащите «Расписание · GlassSchool» на экран.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                )
                Spacer(Modifier.size(12.dp))
                SecondaryButton(
                    text = "Обновить виджет сейчас",
                    onClick = onRefreshWidget,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.Refresh,
                    compact = true,
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "На виджете: следующий/текущий предмет, день, живой отсчёт до перемены, конца уроков или начала занятий. Кнопка ↻ обновляет вручную, нажатие на карточку открывает приложение.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textTertiary,
                )
            }
        }

        item { SectionLabel(text = "Данные") }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(16.dp),
                shape = RoundedCornerShape(26.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Расписание на устройстве",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary,
                        )
                        Spacer(Modifier.size(2.dp))
                        Text(
                            text = if (totalLessons == 0) "Пока пусто" else "Сохранено: ${pluralLessons(totalLessons)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSecondary,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = c.accent.copy(alpha = if (totalLessons > 0) 0.9f else 0.3f),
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
                    compact = true,
                )
                Spacer(Modifier.size(8.dp))
                SecondaryButton(
                    text = "Пройти обучение заново",
                    onClick = onShowOnboarding,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.AutoAwesome,
                    compact = true,
                )
            }
        }

        item {
            Text(
                text = "GlassSchool · v2.0.0\nKotlin · Jetpack Compose · Android 16 (API 36) · без рекламы и трекеров",
                style = MaterialTheme.typography.bodySmall,
                color = c.textTertiary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, start = 4.dp),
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
    val c = LocalGlassColors.current
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.surface)
            .border(0.8.dp, c.cardBorder, shape)
            .padding(start = 12.dp, top = 8.dp, end = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = period.normalizedTitle,
                style = MaterialTheme.typography.titleSmall,
                color = c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.size(2.dp))
            Text(
                text = formatVacationRange(period),
                style = MaterialTheme.typography.bodySmall,
                color = c.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        GlassIconButton(
            icon = Icons.Rounded.Edit,
            contentDescription = "Изменить каникулы",
            onClick = onEdit,
            size = 34.dp,
            iconSize = 17.dp,
            tint = c.accent,
            background = Color.Transparent,
        )
        Spacer(Modifier.width(4.dp))
        GlassIconButton(
            icon = Icons.Rounded.Delete,
            contentDescription = "Удалить каникулы",
            onClick = onDelete,
            size = 34.dp,
            iconSize = 17.dp,
            tint = c.textSecondary,
            background = Color.Transparent,
        )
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
    val c = LocalGlassColors.current
    val today = remember { LocalDate.now() }
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var start by remember { mutableStateOf(initial?.start ?: today) }
    var end by remember { mutableStateOf(initial?.end ?: today.plusDays(7)) }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = c.dialog,
        title = {
            Text(
                text = if (originalIndex == null) "Добавить каникулы" else "Изменить каникулы",
                style = MaterialTheme.typography.headlineSmall,
                color = c.textPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassTextField(
                    value = title,
                    onValueChange = { title = it.take(40) },
                    label = "Название",
                    placeholder = "Например, Осенние",
                    modifier = Modifier.fillMaxWidth(),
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
                        style = MaterialTheme.typography.bodySmall,
                        color = c.danger,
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
                    style = MaterialTheme.typography.labelLarge,
                    color = c.accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Отмена",
                    style = MaterialTheme.typography.labelLarge,
                    color = c.textSecondary,
                )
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
    val c = LocalGlassColors.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.fieldBg)
            .border(0.8.dp, c.fieldBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = c.textTertiary,
            )
            Spacer(Modifier.size(2.dp))
            Text(
                text = formatVacationShortDate(date),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = c.textPrimary,
            )
        }
        Icon(
            imageVector = Icons.Rounded.CalendarMonth,
            contentDescription = null,
            tint = c.accent,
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
