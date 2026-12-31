package com.glassschool.widget.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassschool.widget.core.ScheduleEngine
import com.glassschool.widget.core.WidgetState
import com.glassschool.widget.core.formatDaysHours
import com.glassschool.widget.core.formatShortClock
import com.glassschool.widget.data.DayOffSettings
import com.glassschool.widget.data.Lesson
import com.glassschool.widget.data.Schedule
import com.glassschool.widget.data.TimeFormat
import com.glassschool.widget.data.VacationCalendar
import com.glassschool.widget.data.VacationPeriod
import com.glassschool.widget.data.VacationPhase
import com.glassschool.widget.data.VacationStatus
import com.glassschool.widget.data.Weekday
import com.glassschool.widget.data.endText
import com.glassschool.widget.data.formatDetails
import com.glassschool.widget.data.formatMinutes
import com.glassschool.widget.data.formatRoom
import com.glassschool.widget.data.formatVacationRange
import com.glassschool.widget.data.parseTimeToMinutes
import com.glassschool.widget.data.pluralDays
import com.glassschool.widget.data.rangeText
import com.glassschool.widget.data.startText
import com.glassschool.widget.data.pluralLessons
import com.glassschool.widget.ui.theme.GlassCard
import com.glassschool.widget.ui.theme.LocalGlassPalette
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class EditorTarget(val day: Weekday, val original: Lesson?)

@Composable
fun ScheduleScreen(
    schedule: Schedule,
    vacations: List<VacationPeriod>,
    dayOffs: DayOffSettings,
    timeFormat: TimeFormat,
    onSaveLesson: (Weekday, Lesson?, Lesson) -> Unit,
    onDeleteLesson: (Weekday, Lesson) -> Unit,
    onClearDay: (Weekday) -> Unit,
    modifier: Modifier = Modifier,
) {
    val now by produceState(initialValue = ZonedDateTime.now()) {
        while (true) {
            value = ZonedDateTime.now()
            delay(1_000L)
        }
    }
    val state = remember(schedule, now, timeFormat, vacations, dayOffs) {
        ScheduleEngine.stateAt(schedule, now, timeFormat, vacations, dayOffs)
    }
    val today = now.toLocalDate()
    val todayTitle = remember(today) { formatTodayTitle(today) }
    val vacationStatus = remember(vacations, today) {
        VacationCalendar.statusAt(vacations, today)
    }

    var selectedIso by rememberSaveable { mutableIntStateOf(today.dayOfWeek.value) }
    val selectedDay = Weekday.fromIso(selectedIso)
    val lessons = schedule.lessonsFor(selectedDay)

    var editorTarget by remember { mutableStateOf<EditorTarget?>(null) }
    var clearDayTarget by remember { mutableStateOf<Weekday?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeader(
                eyebrow = "GlassSchool",
                title = "Расписание",
                subtitle = todayTitle,
            )
        }
        item {
            Reveal(delayMillis = 40) {
                TodayGlassCard(state = state, now = now)
            }
        }
        val vacation = vacationStatus
        if (vacation != null && vacation.phase == VacationPhase.UPCOMING) {
            item {
                Reveal(delayMillis = 70) {
                    VacationCountdownCard(status = vacation)
                }
            }
        }
        item {
            Reveal(delayMillis = 90) {
                DaySelector(
                    selected = selectedDay,
                    schedule = schedule,
                    onSelect = { day -> selectedIso = day.iso },
                )
            }
        }
        item {
            Reveal(delayMillis = 110) {
                DayHeader(
                    day = selectedDay,
                    lessonCount = lessons.size,
                    onAdd = { editorTarget = EditorTarget(selectedDay, null) },
                    onClear = { clearDayTarget = selectedDay },
                )
            }
        }

        if (lessons.isEmpty()) {
            item {
                Reveal(delayMillis = 130) {
                    EmptyDayCard(onAdd = { editorTarget = EditorTarget(selectedDay, null) })
                }
            }
        } else {
            itemsIndexed(
                items = lessons,
                key = { index, lesson ->
                    "${selectedDay.iso}-${lesson.startMin}-${lesson.endMin}-${lesson.subject}-$index"
                },
            ) { index, lesson ->
                Reveal(delayMillis = 100 + index * 55) {
                    LessonCard(
                        lesson = lesson,
                        timeFormat = timeFormat,
                        onEdit = { editorTarget = EditorTarget(selectedDay, lesson) },
                        onDelete = { onDeleteLesson(selectedDay, lesson) },
                    )
                }
            }
        }
    }

    val target = editorTarget
    if (target != null) {
        LessonEditDialog(
            day = target.day,
            original = target.original,
            existing = schedule.lessonsFor(target.day),
            timeFormat = timeFormat,
            onDismiss = { editorTarget = null },
            onSave = { lesson ->
                onSaveLesson(target.day, target.original, lesson)
                editorTarget = null
            },
        )
    }

    val dayToClear = clearDayTarget
    if (dayToClear != null) {
        ConfirmDialog(
            title = "Очистить ${dayToClear.title.lowercase(Locale.ROOT)}?",
            text = "Все уроки этого дня будут удалены из расписания и виджета.",
            confirmText = "Очистить",
            onConfirm = {
                onClearDay(dayToClear)
                clearDayTarget = null
            },
            onDismiss = { clearDayTarget = null },
        )
    }
}

private fun formatTodayTitle(date: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("ru"))
    return date.format(formatter).replaceFirstChar { it.uppercaseChar() }
}

@Composable
private fun TodayGlassCard(state: WidgetState, now: ZonedDateTime) {
    val palette = LocalGlassPalette.current
    val remaining = state.targetAtMillis?.let { target ->
        (target - now.toInstant().toEpochMilli()).coerceAtLeast(0L)
    }
    val dayMs = 24L * 60L * 60L * 1000L
    val bigCountdown = when {
        remaining == null -> state.vacationBigText.ifBlank { "—" }
        remaining >= dayMs -> formatDaysHours(remaining)
        else -> formatShortClock(remaining)
    }
    val pulse = rememberInfiniteTransition(label = "today_live_pulse")
    val dotAlpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "today_dot_alpha",
    )
    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.accent.copy(alpha = dotAlpha)),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = state.dayLabel,
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.1.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            RowBadge(text = if (state.targetAtMillis != null) "LIVE" else "AI")
        }
        Spacer(Modifier.size(10.dp))
        AnimatedContent(
            targetState = state.hero,
            transitionSpec = {
                (fadeIn(tween(240)) + slideInVertically(
                    animationSpec = tween(300, easing = FastOutSlowInEasing),
                ) { height -> height / 5 }) togetherWith fadeOut(tween(160))
            },
            label = "today_hero_text",
        ) { hero ->
            Text(
                text = hero,
                color = Color.White,
                fontSize = 28.sp,
                lineHeight = 33.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (state.details.isNotBlank()) {
            Spacer(Modifier.size(5.dp))
            Text(
                text = state.details,
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 13.5.sp,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.size(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val blockShape = RoundedCornerShape(20.dp)
            Column(
                modifier = Modifier
                    .weight(1.15f)
                    .clip(blockShape)
                    .background(palette.accent.copy(alpha = 0.10f))
                    .border(1.dp, palette.accent.copy(alpha = 0.24f), blockShape)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(
                    text = state.countdownLabel,
                    color = palette.accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.0.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.size(3.dp))
                AnimatedContent(
                    targetState = bigCountdown,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                    },
                    label = "today_big_countdown",
                ) { value ->
                    Text(
                        text = value,
                        color = Color.White,
                        fontSize = if (value.length > 9) 28.sp else 36.sp,
                        lineHeight = 40.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.nextLabel,
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.0.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.size(4.dp))
                Text(
                    text = state.nextText,
                    color = Color.White.copy(alpha = 0.92f),
                    fontSize = 13.5.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun VacationCountdownCard(status: VacationStatus) {
    val palette = LocalGlassPalette.current
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (status.phase == VacationPhase.ACTIVE) {
                        "КАНИКУЛЫ · ОСТАЛОСЬ"
                    } else {
                        "ДО КАНИКУЛ"
                    },
                    color = palette.accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.0.sp,
                    maxLines = 1,
                )
                Spacer(Modifier.size(3.dp))
                Text(
                    text = status.period.normalizedTitle,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatVacationRange(status.period),
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = pluralDays(status.days),
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DaySelector(
    selected: Weekday,
    schedule: Schedule,
    onSelect: (Weekday) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Weekday.entries.forEach { day ->
            val count = schedule.lessonsFor(day).size
            GlassPill(
                text = if (count > 0) "${day.short} · $count" else day.short,
                selected = day == selected,
                onClick = { onSelect(day) },
            )
        }
    }
}

@Composable
private fun DayHeader(
    day: Weekday,
    lessonCount: Int,
    onAdd: () -> Unit,
    onClear: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = day.title,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (lessonCount == 0) "Свободный день" else pluralLessons(lessonCount),
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp,
            )
        }
        if (lessonCount > 0) {
            Text(
                text = "Очистить",
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onClear)
                    .padding(horizontal = 9.dp, vertical = 8.dp),
            )
        }
        Spacer(Modifier.width(4.dp))
        GlassPill(
            text = "+ Урок",
            selected = true,
            onClick = onAdd,
        )
    }
}

@Composable
private fun EmptyDayCard(onAdd: () -> Unit) {
    val palette = LocalGlassPalette.current
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(34.dp),
            )
            Spacer(Modifier.size(10.dp))
            Text(
                text = "В этот день уроков нет",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.size(5.dp))
            Text(
                text = "Добавьте урок вручную или загрузите фото расписания во вкладке «AI-импорт».",
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.size(14.dp))
            SecondaryButton(
                text = "Добавить урок",
                onClick = onAdd,
                icon = Icons.Rounded.Add,
            )
        }
    }
}

@Composable
private fun LessonCard(
    lesson: Lesson,
    timeFormat: TimeFormat,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        onClick = onEdit,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                modifier = Modifier.width(if (timeFormat == TimeFormat.H12) 70.dp else 56.dp),
            ) {
                Text(
                    text = lesson.startText(timeFormat),
                    color = Color.White,
                    fontSize = if (timeFormat == TimeFormat.H12) 15.sp else 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                Text(
                    text = lesson.endText(timeFormat),
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 12.sp,
                    maxLines = 1,
                )
                Spacer(Modifier.size(5.dp))
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.accent.copy(alpha = 0.65f)),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = lesson.subject,
                    color = Color.White,
                    fontSize = 16.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = formatDetails(formatRoom(lesson.room), lesson.teacher)
                if (meta.isNotBlank()) {
                    Spacer(Modifier.size(3.dp))
                    Text(
                        text = meta,
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
            GlassIconButton(
                icon = Icons.Rounded.Edit,
                contentDescription = "Редактировать урок",
                onClick = onEdit,
                buttonSize = 32.dp,
                iconSize = 16.dp,
                background = Color.Transparent,
            )
            Spacer(Modifier.width(2.dp))
            GlassIconButton(
                icon = Icons.Rounded.Delete,
                contentDescription = "Удалить урок",
                onClick = onDelete,
                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                buttonSize = 32.dp,
                iconSize = 16.dp,
                background = Color.Transparent,
            )
        }
    }
}

@Composable
private fun LessonEditDialog(
    day: Weekday,
    original: Lesson?,
    existing: List<Lesson>,
    timeFormat: TimeFormat,
    onDismiss: () -> Unit,
    onSave: (Lesson) -> Unit,
) {
    val palette = LocalGlassPalette.current
    var start by remember(original, timeFormat) {
        mutableStateOf(original?.startText(timeFormat) ?: formatMinutes(8 * 60 + 30, timeFormat))
    }
    var end by remember(original, timeFormat) {
        mutableStateOf(original?.endText(timeFormat) ?: formatMinutes(9 * 60 + 15, timeFormat))
    }
    var subject by remember(original) { mutableStateOf(original?.subject ?: "") }
    var room by remember(original) { mutableStateOf(original?.room ?: "") }
    var teacher by remember(original) { mutableStateOf(original?.teacher ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = palette.surfaceSolid,
        title = {
            Text(
                text = if (original == null) "Новый урок" else "Редактировать урок",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "${day.title} · расписание",
                    color = palette.accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                )
                GlassTextField(
                    value = subject,
                    onValueChange = {
                        subject = it
                        error = null
                    },
                    label = "Предмет",
                    placeholder = "Например, алгебра",
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassTextField(
                        value = start,
                        onValueChange = {
                            start = it
                            error = null
                        },
                        label = "Начало",
                        placeholder = formatMinutes(8 * 60 + 30, timeFormat),
                        modifier = Modifier.weight(1f),
                    )
                    GlassTextField(
                        value = end,
                        onValueChange = {
                            end = it
                            error = null
                        },
                        label = "Конец",
                        placeholder = formatMinutes(9 * 60 + 15, timeFormat),
                        modifier = Modifier.weight(1f),
                    )
                }
                GlassTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = "Кабинет",
                    placeholder = "204",
                )
                GlassTextField(
                    value = teacher,
                    onValueChange = { teacher = it },
                    label = "Учитель",
                    placeholder = "Необязательно",
                )
                val errorText = error
                if (errorText != null) {
                    Text(
                        text = errorText,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = validate@{
                    val cleanSubject = subject.trim()
                    if (cleanSubject.isEmpty()) {
                        error = "Введите название предмета"
                        return@validate
                    }
                    val startMin = parseTimeToMinutes(start)
                    if (startMin == null) {
                        error = "Начало должно быть в формате ЧЧ:ММ"
                        return@validate
                    }
                    val endMin = parseTimeToMinutes(end)
                    if (endMin == null) {
                        error = "Конец должен быть в формате ЧЧ:ММ"
                        return@validate
                    }
                    if (endMin <= startMin) {
                        error = "Конец урока должен быть позже начала"
                        return@validate
                    }
                    val conflict = existing.firstOrNull { lesson ->
                        lesson != original && lesson.startMin < endMin && startMin < lesson.endMin
                    }
                    if (conflict != null) {
                        error = "Пересекается с «${conflict.subject}» (${conflict.rangeText(timeFormat)})"
                        return@validate
                    }
                    onSave(
                        Lesson(
                            startMin = startMin,
                            endMin = endMin,
                            subject = cleanSubject,
                            room = room.trim(),
                            teacher = teacher.trim(),
                        ),
                    )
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
}
