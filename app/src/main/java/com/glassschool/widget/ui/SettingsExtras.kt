package com.glassschool.widget.ui

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Notifications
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassschool.widget.core.formatReminderOffset
import com.glassschool.widget.data.AppBackgroundMode
import com.glassschool.widget.data.BackgroundSettings
import com.glassschool.widget.data.DayOffPeriod
import com.glassschool.widget.data.DayOffSettings
import com.glassschool.widget.data.EventCountdown
import com.glassschool.widget.data.ReminderSettings
import com.glassschool.widget.data.Weekday
import com.glassschool.widget.data.WidgetBackgroundMode
import com.glassschool.widget.data.formatDayOffRange
import com.glassschool.widget.data.formatVacationDayMonth
import com.glassschool.widget.data.formatVacationShortDate
import com.glassschool.widget.reminders.ReminderNotifier
import com.glassschool.widget.ui.theme.LocalGlassColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.math.roundToInt

@Composable
fun BackgroundSettingsCard(
    background: BackgroundSettings,
    onSave: (BackgroundSettings) -> Unit,
    onPickImage: () -> Unit,
    onClearImage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalGlassColors.current
    var blur by remember(background.blur) { mutableFloatStateOf(background.blur) }
    var dim by remember(background.dim) { mutableFloatStateOf(background.dim) }
    var glass by remember(background.glassOpacity) { mutableFloatStateOf(background.glassOpacity) }
    var widgetBlur by remember(background.widgetBlur) { mutableFloatStateOf(background.widgetBlur) }
    var widgetDim by remember(background.widgetDim) { mutableFloatStateOf(background.widgetDim) }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        padding = PaddingValues(16.dp),
        shape = RoundedCornerShape(26.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Фон приложения",
                style = MaterialTheme.typography.titleMedium,
                color = c.textPrimary,
            )
            SegmentedControl(
                options = AppBackgroundMode.entries.map { it to it.title },
                selected = background.appMode,
                onSelect = { mode -> onSave(background.copy(appMode = mode)) },
                modifier = Modifier.fillMaxWidth(),
            )

            if (background.appMode == AppBackgroundMode.IMAGE) {
                BackgroundImagePreview(
                    path = background.imagePath,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    shape = RoundedCornerShape(20.dp),
                )
                if (background.hasImage) {
                    GlassSlider(
                        label = "Размытие фона",
                        valueLabel = "${blur.roundToInt()}",
                        value = blur,
                        range = 0f..40f,
                        onValueChange = { blur = it },
                        onFinished = { onSave(background.copy(blur = blur)) },
                    )
                    GlassSlider(
                        label = "Затемнение фона",
                        valueLabel = "${(dim * 100f).roundToInt()}%",
                        value = dim,
                        range = 0f..0.8f,
                        onValueChange = { dim = it },
                        onFinished = { onSave(background.copy(dim = dim)) },
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SecondaryButton(
                            text = "Заменить фото",
                            onClick = onPickImage,
                            modifier = Modifier.weight(1f),
                            compact = true,
                        )
                        SecondaryButton(
                            text = "Убрать",
                            onClick = onClearImage,
                            modifier = Modifier.weight(1f),
                            compact = true,
                        )
                    }
                } else {
                    Text(
                        text = "Фото ещё не выбрано — выберите картинку из галереи.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                    )
                    SecondaryButton(
                        text = "Выбрать фото",
                        onClick = onPickImage,
                        modifier = Modifier.fillMaxWidth(),
                        compact = true,
                    )
                }
            }

            GlassSlider(
                label = "Плотность стекла",
                valueLabel = "${(glass * 100f).roundToInt()}%",
                value = glass,
                range = 0.35f..1f,
                onValueChange = { glass = it },
                onFinished = { onSave(background.copy(glassOpacity = glass)) },
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(c.divider),
            )

            Text(
                text = "Фон виджета",
                style = MaterialTheme.typography.titleMedium,
                color = c.textPrimary,
            )
            SegmentedControl(
                options = WidgetBackgroundMode.entries.map { it to it.title },
                selected = background.widgetMode,
                onSelect = { mode -> onSave(background.copy(widgetMode = mode)) },
                modifier = Modifier.fillMaxWidth(),
            )

            when (background.widgetMode) {
                WidgetBackgroundMode.CLEAR -> Text(
                    text = "Виджет станет полупрозрачным: под ним будет виден рабочий стол и ваши обои.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.accent,
                )

                WidgetBackgroundMode.IMAGE -> {
                    if (!background.hasImage) {
                        Text(
                            text = "Для фона виджета нужно выбрать фото — оно же используется на фоне приложения.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSecondary,
                        )
                        SecondaryButton(
                            text = "Выбрать фото",
                            onClick = onPickImage,
                            modifier = Modifier.fillMaxWidth(),
                            compact = true,
                        )
                    } else {
                        GlassSlider(
                            label = "Размытие фото на виджете",
                            valueLabel = "${widgetBlur.roundToInt()}",
                            value = widgetBlur,
                            range = 0f..30f,
                            onValueChange = { widgetBlur = it },
                            onFinished = { onSave(background.copy(widgetBlur = widgetBlur)) },
                        )
                        GlassSlider(
                            label = "Затемнение фото на виджете",
                            valueLabel = "${(widgetDim * 100f).roundToInt()}%",
                            value = widgetDim,
                            range = 0f..0.8f,
                            onValueChange = { widgetDim = it },
                            onFinished = { onSave(background.copy(widgetDim = widgetDim)) },
                        )
                    }
                }

                WidgetBackgroundMode.THEME -> Unit
            }
        }
    }
}

@Composable
fun ReminderSettingsCard(
    reminder: ReminderSettings,
    onSave: (ReminderSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalGlassColors.current
    val context = LocalContext.current
    var notificationsGranted by remember { mutableStateOf(ReminderNotifier.notificationsAllowed(context)) }
    var exactAllowed by remember { mutableStateOf(canScheduleExact(context)) }
    var messageDraft by remember(reminder.message) { mutableStateOf(reminder.message) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> notificationsGranted = granted }
    val exactAlarmLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        exactAllowed = canScheduleExact(context)
        notificationsGranted = ReminderNotifier.notificationsAllowed(context)
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        padding = PaddingValues(16.dp),
        shape = RoundedCornerShape(26.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Напоминание перед школой",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (reminder.enabled) {
                            "Придёт ${formatReminderOffset(reminder.minutesBefore)} до первого урока"
                        } else {
                            "Выключено"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                    )
                }
                Spacer(Modifier.width(10.dp))
                GlassSwitch(
                    checked = reminder.enabled,
                    onCheckedChange = { enabled -> onSave(reminder.copy(enabled = enabled)) },
                )
            }

            if (reminder.enabled) {
                Text(
                    text = "ЗА СКОЛЬКО ДО ПЕРВОГО УРОКА",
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
                    ReminderSettings.PRESETS.forEach { preset ->
                        SelectableChip(
                            text = formatReminderOffset(preset),
                            selected = reminder.minutesBefore == preset,
                            onClick = { onSave(reminder.copy(minutesBefore = preset)) },
                        )
                    }
                }

                if (notificationsGranted) {
                    Text(
                        text = "Уведомления разрешены ✓",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.success,
                    )
                } else {
                    PrimaryButton(
                        text = "Разрешить уведомления",
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                notificationsGranted = ReminderNotifier.notificationsAllowed(context)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.Notifications,
                    )
                }

                if (!exactAllowed) {
                    SecondaryButton(
                        text = "Разрешить точные напоминания",
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                runCatching {
                                    exactAlarmLauncher.launch(
                                        Intent(
                                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                            Uri.parse("package:${context.packageName}"),
                                        ),
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        compact = true,
                    )
                }

                GlassTextField(
                    value = messageDraft,
                    onValueChange = { messageDraft = it.take(140) },
                    label = "Текст напоминания",
                    placeholder = ReminderSettings.DEFAULT_MESSAGE,
                    modifier = Modifier.fillMaxWidth(),
                )
                SecondaryButton(
                    text = "Сохранить текст",
                    onClick = { onSave(reminder.copy(message = messageDraft)) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = messageDraft.trim() != reminder.message,
                    compact = true,
                )
                Text(
                    text = "Например: «${ReminderSettings.DEFAULT_MESSAGE}». Уведомление приходит один раз перед первым уроком и не приходит на каникулах, в выходные и в отмеченные выходные дни.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textTertiary,
                )
            }
        }
    }
}

private fun canScheduleExact(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
    val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return true
    return alarmManager.canScheduleExactAlarms()
}

private data class DayOffEditorTarget(
    val index: Int?,
    val period: DayOffPeriod?,
)

@Composable
fun DayOffSettingsCard(
    dayOffs: DayOffSettings,
    onSave: (DayOffSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalGlassColors.current
    var messageDraft by remember(dayOffs.message) { mutableStateOf(dayOffs.message) }
    var editor by remember { mutableStateOf<DayOffEditorTarget?>(null) }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        padding = PaddingValues(16.dp),
        shape = RoundedCornerShape(26.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(
                text = "Выходные дни недели",
                style = MaterialTheme.typography.titleMedium,
                color = c.textPrimary,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Weekday.entries.forEach { day ->
                    val selected = day in dayOffs.weeklyDays
                    SelectableChip(
                        text = day.short,
                        selected = selected,
                        onClick = {
                            val updated = if (selected) {
                                dayOffs.weeklyDays - day
                            } else {
                                dayOffs.weeklyDays + day
                            }
                            onSave(dayOffs.copy(weeklyDays = updated))
                        },
                    )
                }
            }

            Text(
                text = "Отдельные даты",
                style = MaterialTheme.typography.titleMedium,
                color = c.textPrimary,
            )
            if (dayOffs.periods.isEmpty()) {
                Text(
                    text = "Пока нет отмеченных дат",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textTertiary,
                )
            } else {
                dayOffs.periods.forEachIndexed { index, period ->
                    DayOffRow(
                        period = period,
                        onEdit = { editor = DayOffEditorTarget(index, period) },
                        onDelete = {
                            onSave(
                                dayOffs.copy(
                                    periods = dayOffs.periods.filterIndexed { current, _ -> current != index },
                                ),
                            )
                        },
                    )
                }
            }
            SecondaryButton(
                text = "Добавить выходной",
                onClick = { editor = DayOffEditorTarget(null, null) },
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Rounded.Add,
                compact = true,
            )

            GlassTextField(
                value = messageDraft,
                onValueChange = { messageDraft = it.take(80) },
                label = "Текст на виджете в выходной",
                placeholder = DayOffSettings.DEFAULT_MESSAGE,
                modifier = Modifier.fillMaxWidth(),
            )
            SecondaryButton(
                text = "Сохранить текст",
                onClick = { onSave(dayOffs.copy(message = messageDraft)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = messageDraft.trim() != dayOffs.message,
                compact = true,
            )
            Text(
                text = "Когда наступит выходной, виджет крупно покажет этот текст и отсчёт до следующего учебного дня.",
                style = MaterialTheme.typography.bodySmall,
                color = c.textTertiary,
            )
        }
    }

    val target = editor
    if (target != null) {
        DayOffEditDialog(
            initial = target.period,
            onDismiss = { editor = null },
            onSave = { period ->
                val updated = dayOffs.periods.toMutableList()
                if (target.index != null && target.index in updated.indices) {
                    updated[target.index] = period
                } else {
                    updated.add(period)
                }
                onSave(dayOffs.copy(periods = updated))
                editor = null
            },
        )
    }
}

@Composable
private fun DayOffRow(
    period: DayOffPeriod,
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
                text = "Выходной",
                style = MaterialTheme.typography.titleSmall,
                color = c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = formatDayOffRange(period),
                style = MaterialTheme.typography.bodySmall,
                color = c.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        GlassIconButton(
            icon = Icons.Rounded.Edit,
            contentDescription = "Изменить выходной",
            onClick = onEdit,
            size = 34.dp,
            iconSize = 17.dp,
            tint = c.accent,
            background = Color.Transparent,
        )
        Spacer(Modifier.width(4.dp))
        GlassIconButton(
            icon = Icons.Rounded.Delete,
            contentDescription = "Удалить выходной",
            onClick = onDelete,
            size = 34.dp,
            iconSize = 17.dp,
            tint = c.textSecondary,
            background = Color.Transparent,
        )
    }
}

@Composable
private fun DayOffEditDialog(
    initial: DayOffPeriod?,
    onDismiss: () -> Unit,
    onSave: (DayOffPeriod) -> Unit,
) {
    val c = LocalGlassColors.current
    val today = remember { LocalDate.now() }
    var start by remember { mutableStateOf(initial?.start ?: today) }
    var end by remember { mutableStateOf(initial?.end ?: today) }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = c.dialog,
        title = {
            Text(
                text = if (initial == null) "Добавить выходной" else "Изменить выходной",
                style = MaterialTheme.typography.headlineSmall,
                color = c.textPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DayOffDateField(
                    label = "Дата (или начало периода)",
                    date = start,
                    onClick = { pickingStart = true },
                )
                DayOffDateField(
                    label = "Конец периода (включительно)",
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
                        error = "Конец не может быть раньше начала"
                    } else {
                        onSave(DayOffPeriod(start = start, end = end))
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
        DayOffDatePickerDialog(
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
        DayOffDatePickerDialog(
            initial = end,
            onDismiss = { pickingEnd = false },
            onPick = { picked ->
                end = picked
                if (end.isBefore(start)) {
                    error = "Конец не может быть раньше начала"
                } else {
                    error = null
                }
                pickingEnd = false
            },
        )
    }
}

@Composable
private fun DayOffDateField(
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
            Spacer(Modifier.height(2.dp))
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
private fun DayOffDatePickerDialog(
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
fun EventCountdownCard(
    event: EventCountdown,
    onSave: (EventCountdown) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalGlassColors.current
    var titleDraft by remember(event.title) { mutableStateOf(event.title) }
    var dateDraft by remember(event.date) { mutableStateOf(event.date) }
    var pickerOpen by remember { mutableStateOf(false) }
    val today = remember { LocalDate.now() }
    val draft = EventCountdown(title = titleDraft, date = dateDraft).sanitize()
    val saved = event.sanitize()
    val chipPreview = draft.chipText(today)
    val datePassed = dateDraft != null && dateDraft!!.isBefore(today) && titleDraft.isNotBlank()

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        padding = PaddingValues(16.dp),
        shape = RoundedCornerShape(26.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconBubble(
                    icon = Icons.Rounded.CalendarMonth,
                    tint = c.accent,
                    background = c.accent.copy(alpha = 0.14f),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Свой отсчёт",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary,
                    )
                    Text(
                        text = "Маленький чип в уголке виджета: день рождения, экзамен, праздник",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                    )
                }
            }

            GlassTextField(
                value = titleDraft,
                onValueChange = { titleDraft = it.take(EventCountdown.MAX_TITLE_LENGTH) },
                label = "Название",
                placeholder = "День рождения",
                modifier = Modifier.fillMaxWidth(),
            )

            SecondaryButton(
                text = dateDraft?.let { "Дата: ${formatVacationDayMonth(it)}" } ?: "Выбрать дату",
                onClick = { pickerOpen = true },
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Rounded.CalendarMonth,
                compact = true,
            )

            when {
                chipPreview.isNotBlank() -> Text(
                    text = "На виджете: «$chipPreview»",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                )

                datePassed -> Text(
                    text = "Дата уже прошла — выберите будущую, чтобы отсчёт появился.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textTertiary,
                )

                else -> Text(
                    text = "Отсчёт сам исчезнет с виджета после выбранной даты.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textTertiary,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SecondaryButton(
                    text = "Сохранить",
                    onClick = { onSave(draft) },
                    modifier = Modifier.weight(1f),
                    enabled = draft != saved && draft.isSet && dateDraft?.isBefore(today) != true,
                    compact = true,
                )
                if (saved.isSet) {
                    SecondaryButton(
                        text = "Убрать",
                        onClick = { onSave(EventCountdown()) },
                        modifier = Modifier.weight(1f),
                        compact = true,
                    )
                }
            }
        }
    }

    if (pickerOpen) {
        DayOffDatePickerDialog(
            initial = dateDraft ?: today,
            onDismiss = { pickerOpen = false },
            onPick = { picked ->
                dateDraft = picked
                pickerOpen = false
            },
        )
    }
}
