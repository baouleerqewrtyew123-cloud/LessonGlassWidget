package com.glassschool.widget.ui

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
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
import com.glassschool.widget.data.ReminderSettings
import com.glassschool.widget.data.Weekday
import com.glassschool.widget.data.WidgetBackgroundMode
import com.glassschool.widget.data.formatDayOffRange
import com.glassschool.widget.data.formatVacationShortDate
import com.glassschool.widget.reminders.ReminderNotifier
import com.glassschool.widget.ui.theme.GlassCard
import com.glassschool.widget.ui.theme.LocalGlassPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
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
    val palette = LocalGlassPalette.current
    var blur by remember(background.blur) { mutableFloatStateOf(background.blur) }
    var dim by remember(background.dim) { mutableFloatStateOf(background.dim) }
    var glass by remember(background.glassOpacity) { mutableFloatStateOf(background.glassOpacity) }
    var widgetBlur by remember(background.widgetBlur) { mutableFloatStateOf(background.widgetBlur) }
    var widgetDim by remember(background.widgetDim) { mutableFloatStateOf(background.widgetDim) }

    GlassCard(modifier = modifier.fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Фон приложения",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppBackgroundMode.entries.forEach { mode ->
                    GlassPill(
                        text = mode.title,
                        selected = background.appMode == mode,
                        onClick = { onSave(background.copy(appMode = mode)) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (background.appMode == AppBackgroundMode.IMAGE) {
                val preview by produceState<ImageBitmap?>(null, background.imagePath) {
                    value = withContext(Dispatchers.IO) {
                        if (background.imagePath.isNotBlank()) {
                            val file = File(background.imagePath)
                            if (file.exists()) {
                                runCatching { BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() }.getOrNull()
                            } else {
                                null
                            }
                        } else {
                            null
                        }
                    }
                }
                val bitmap = preview
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = "Превью фона",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp)),
                    )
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
                        )
                        GlassPill(
                            text = "Убрать",
                            selected = false,
                            onClick = onClearImage,
                        )
                    }
                } else {
                    Text(
                        text = "Фото ещё не выбрано — выберите картинку из галереи.",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                    SecondaryButton(
                        text = "Выбрать фото",
                        onClick = onPickImage,
                        modifier = Modifier.fillMaxWidth(),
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
                    .background(Color.White.copy(alpha = 0.08f)),
            )

            Text(
                text = "Фон виджета",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WidgetBackgroundMode.entries.forEach { mode ->
                    GlassPill(
                        text = mode.title,
                        selected = background.widgetMode == mode,
                        onClick = { onSave(background.copy(widgetMode = mode)) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            when (background.widgetMode) {
                WidgetBackgroundMode.CLEAR -> Text(
                    text = "Виджет станет полупрозрачным: под ним будет виден рабочий стол и ваши обои.",
                    color = palette.accent.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )

                WidgetBackgroundMode.IMAGE -> {
                    if (!background.hasImage) {
                        Text(
                            text = "Для фона виджета нужно выбрать фото — оно же используется на фоне приложения.",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        )
                        SecondaryButton(
                            text = "Выбрать фото",
                            onClick = onPickImage,
                            modifier = Modifier.fillMaxWidth(),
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
private fun GlassSlider(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onFinished: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    Column {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 13.sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = valueLabel,
                color = palette.accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            onValueChangeFinished = onFinished,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = palette.accent,
                activeTrackColor = palette.accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.14f),
            ),
        )
    }
}

@Composable
fun ReminderSettingsCard(
    reminder: ReminderSettings,
    onSave: (ReminderSettings) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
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

    GlassCard(modifier = modifier.fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Напоминание перед школой",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (reminder.enabled) {
                            "Придёт ${formatReminderOffset(reminder.minutesBefore)} до первого урока"
                        } else {
                            "Выключено"
                        },
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 12.sp,
                    )
                }
                Switch(
                    checked = reminder.enabled,
                    onCheckedChange = { enabled -> onSave(reminder.copy(enabled = enabled)) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = palette.onAccent,
                        checkedTrackColor = palette.accent,
                        uncheckedThumbColor = Color.White.copy(alpha = 0.65f),
                        uncheckedTrackColor = Color.White.copy(alpha = 0.14f),
                        uncheckedBorderColor = Color.White.copy(alpha = 0.22f),
                    ),
                )
            }

            if (reminder.enabled) {
                Text(
                    text = "ЗА СКОЛЬКО ДО ПЕРВОГО УРОКА",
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
                    ReminderSettings.PRESETS.forEach { preset ->
                        GlassPill(
                            text = formatReminderOffset(preset),
                            selected = reminder.minutesBefore == preset,
                            onClick = { onSave(reminder.copy(minutesBefore = preset)) },
                        )
                    }
                }

                if (notificationsGranted) {
                    Text(
                        text = "Уведомления разрешены ✓",
                        color = palette.accent,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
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
                    )
                }

                GlassTextField(
                    value = messageDraft,
                    onValueChange = { messageDraft = it.take(140) },
                    label = "Текст напоминания",
                    placeholder = ReminderSettings.DEFAULT_MESSAGE,
                )
                SecondaryButton(
                    text = "Сохранить текст",
                    onClick = { onSave(reminder.copy(message = messageDraft)) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = messageDraft.trim() != reminder.message,
                )
                Text(
                    text = "Например: «${ReminderSettings.DEFAULT_MESSAGE}». Уведомление приходит один раз перед первым уроком и не приходит на каникулах, в выходные и в отмеченные выходные дни.",
                    color = Color.White.copy(alpha = 0.42f),
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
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
    val palette = LocalGlassPalette.current
    var messageDraft by remember(dayOffs.message) { mutableStateOf(dayOffs.message) }
    var editor by remember { mutableStateOf<DayOffEditorTarget?>(null) }

    GlassCard(modifier = modifier.fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Выходные дни недели",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Weekday.entries.forEach { day ->
                    val selected = day in dayOffs.weeklyDays
                    GlassPill(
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
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (dayOffs.periods.isEmpty()) {
                Text(
                    text = "Пока нет отмеченных дат",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 12.5.sp,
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
            )

            GlassTextField(
                value = messageDraft,
                onValueChange = { messageDraft = it.take(80) },
                label = "Текст на виджете в выходной",
                placeholder = DayOffSettings.DEFAULT_MESSAGE,
            )
            SecondaryButton(
                text = "Сохранить текст",
                onClick = { onSave(dayOffs.copy(message = messageDraft)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = messageDraft.trim() != dayOffs.message,
            )
            Text(
                text = "Когда наступит выходной, виджет крупно покажет этот текст и отсчёт до следующего учебного дня.",
                color = Color.White.copy(alpha = 0.42f),
                fontSize = 11.sp,
                lineHeight = 15.sp,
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
                text = "Выходной",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = formatDayOffRange(period),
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
                contentDescription = "Изменить выходной",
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
                contentDescription = "Удалить выходной",
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun DayOffEditDialog(
    initial: DayOffPeriod?,
    onDismiss: () -> Unit,
    onSave: (DayOffPeriod) -> Unit,
) {
    val palette = LocalGlassPalette.current
    val today = remember { LocalDate.now() }
    var start by remember { mutableStateOf(initial?.start ?: today) }
    var end by remember { mutableStateOf(initial?.end ?: today) }
    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = palette.surfaceSolid,
        title = {
            Text(
                text = if (initial == null) "Добавить выходной" else "Изменить выходной",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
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
                        error = "Конец не может быть раньше начала"
                    } else {
                        onSave(DayOffPeriod(start = start, end = end))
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
            Spacer(Modifier.height(2.dp))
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
