package com.glassschool.widget.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassschool.widget.ImportUiState
import com.glassschool.widget.MainViewModel
import com.glassschool.widget.ai.ImagePreparer
import com.glassschool.widget.data.AiSettings
import com.glassschool.widget.data.Schedule
import com.glassschool.widget.data.TimeFormat
import com.glassschool.widget.data.Weekday
import com.glassschool.widget.data.formatTimeRange
import com.glassschool.widget.data.pluralLessons
import com.glassschool.widget.ui.theme.LocalGlassColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ImportScreen(
    images: List<Uri>,
    importState: ImportUiState,
    settings: AiSettings,
    timeFormat: TimeFormat,
    hasSchedule: Boolean,
    onPickPhotos: () -> Unit,
    onRemoveImage: (Uri) -> Unit,
    onRecognize: () -> Unit,
    onReset: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSchedule: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val provider = settings.activeProvider
    val profile = settings.activeProfile
    val model = profile.model.trim().ifEmpty { provider.defaultModel }
    val keyMissing = provider.keyRequired && profile.apiKey.isBlank()
    val isLoading = importState is ImportUiState.Loading
    val state = importState
    var confirmReplace by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            MainHeader(
                title = "Фото → расписание",
                subtitle = "Gemini и любые OpenAI-совместимые vision-модели",
            )
        }
        item {
            Reveal(delayMillis = 40) {
                ProviderSummaryCard(
                    providerTitle = provider.title,
                    model = model,
                    keyMissing = keyMissing,
                    onOpenSettings = onOpenSettings,
                )
            }
        }

        if (state is ImportUiState.Success) {
            item {
                Reveal(delayMillis = 70) {
                    SuccessCard(
                        schedule = state.schedule,
                        onOpenSchedule = onOpenSchedule,
                        onReset = onReset,
                    )
                }
            }
            item {
                ResultPreview(schedule = state.schedule, timeFormat = timeFormat)
            }
            item {
                PrivacyNote()
            }
        } else {
            item {
                Reveal(delayMillis = 70) {
                    PhotoPickerCard(
                        images = images,
                        enabled = !isLoading,
                        onPickPhotos = onPickPhotos,
                        onRemoveImage = onRemoveImage,
                    )
                }
            }

            if (state is ImportUiState.Loading) {
                item {
                    LoadingCard(state = state)
                }
            }
            if (state is ImportUiState.Error) {
                item {
                    ErrorCard(message = state.message)
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton(
                        text = if (state is ImportUiState.Error) {
                            "Попробовать снова"
                        } else {
                            "Распознать и сохранить"
                        },
                        onClick = {
                            if (hasSchedule) confirmReplace = true else onRecognize()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = images.isNotEmpty() && !isLoading && !keyMissing,
                        icon = Icons.Rounded.AutoAwesome,
                    )
                    if (hasSchedule && images.isNotEmpty() && !keyMissing) {
                        Text(
                            text = "AI заменит текущее расписание после успешного распознавания.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalGlassColors.current.textTertiary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                        )
                    }
                    if (keyMissing) {
                        SecondaryButton(
                            text = "Настроить API-ключ",
                            onClick = onOpenSettings,
                            modifier = Modifier.fillMaxWidth(),
                            icon = Icons.Rounded.Settings,
                        )
                    }
                }
            }
            item {
                PrivacyNote()
            }
        }
    }

    if (confirmReplace) {
        ConfirmDialog(
            title = "Заменить расписание?",
            text = "Сейчас в расписании уже есть уроки. После успешного распознавания AI заменит их данными с фото, а виджет обновится автоматически.",
            confirmText = "Распознать и заменить",
            destructive = false,
            onConfirm = {
                confirmReplace = false
                onRecognize()
            },
            onDismiss = { confirmReplace = false },
        )
    }
}

@Composable
private fun ProviderSummaryCard(
    providerTitle: String,
    model: String,
    keyMissing: Boolean,
    onOpenSettings: () -> Unit,
) {
    val c = LocalGlassColors.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        shape = RoundedCornerShape(24.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBubble(
                icon = Icons.Rounded.AutoAwesome,
                tint = c.accent,
                background = c.accent.copy(alpha = 0.12f),
                size = 42.dp,
                iconSize = 20.dp,
            )
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "НЕЙРОСЕТЬ",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.0.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = c.textTertiary,
                    maxLines = 1,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$providerTitle · $model",
                    style = MaterialTheme.typography.titleSmall,
                    color = c.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TextButton(onClick = onOpenSettings) {
                Text(
                    text = "Изменить",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        if (keyMissing) {
            Spacer(Modifier.height(10.dp))
            val warnShape = RoundedCornerShape(14.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(warnShape)
                    .background(c.danger.copy(alpha = 0.10f))
                    .border(0.8.dp, c.danger.copy(alpha = 0.28f), warnShape)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = c.danger,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "API-ключ не указан — импорт не запустится",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textPrimary,
                )
            }
        }
    }
}

@Composable
private fun PhotoPickerCard(
    images: List<Uri>,
    enabled: Boolean,
    onPickPhotos: () -> Unit,
    onRemoveImage: (Uri) -> Unit,
) {
    val c = LocalGlassColors.current
    val hintPulse = rememberInfiniteTransition(label = "photo_hint_pulse")
    val iconPulse by hintPulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "photo_hint_icon_pulse",
    )
    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp)) {
        if (images.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .graphicsLayer {
                            scaleX = iconPulse
                            scaleY = iconPulse
                        }
                        .clip(RoundedCornerShape(22.dp))
                        .background(c.accent.copy(alpha = 0.12f))
                        .border(0.8.dp, c.accent.copy(alpha = 0.36f), RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = null,
                        tint = c.accent,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(Modifier.size(13.dp))
                Text(
                    text = "Загрузите фото расписания",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.size(5.dp))
                Text(
                    text = "Подойдёт фото стенда, дневника или скриншот. Можно выбрать до ${MainViewModel.MAX_IMAGES} фото сразу — AI объединит дни в одно расписание.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.size(15.dp))
                PrimaryButton(
                    text = "Выбрать фото",
                    onClick = onPickPhotos,
                    enabled = enabled,
                    icon = Icons.Rounded.PhotoCamera,
                )
            }
        } else {
            Text(
                text = "ФОТО ДЛЯ РАСПОЗНАВАНИЯ · ${images.size}/${MainViewModel.MAX_IMAGES}",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                fontWeight = FontWeight.SemiBold,
                color = c.textTertiary,
            )
            Spacer(Modifier.size(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                images.forEach { uri ->
                    PhotoThumb(
                        uri = uri,
                        enabled = enabled,
                        onRemove = { onRemoveImage(uri) },
                    )
                }
                if (images.size < MainViewModel.MAX_IMAGES) {
                    AddPhotoTile(enabled = enabled, onClick = onPickPhotos)
                }
            }
            Spacer(Modifier.size(10.dp))
            Text(
                text = "Нажмите × на фото, чтобы убрать его. Можно добавить до ${MainViewModel.MAX_IMAGES} изображений.",
                style = MaterialTheme.typography.bodySmall,
                color = c.textTertiary,
            )
        }
    }
}

@Composable
private fun PhotoThumb(
    uri: Uri,
    enabled: Boolean,
    onRemove: () -> Unit,
) {
    val context = LocalContext.current
    val c = LocalGlassColors.current
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = uri) {
        value = withContext(Dispatchers.IO) {
            ImagePreparer.loadThumbnail(context, uri, 360)
        }
    }
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(shape)
            .background(c.surface)
            .border(0.8.dp, c.cardBorder, shape),
    ) {
        val preview = bitmap
        if (preview != null) {
            Image(
                bitmap = preview.asImageBitmap(),
                contentDescription = "Фото расписания",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(22.dp)
                    .align(Alignment.Center),
                color = c.accent,
                strokeWidth = 2.dp,
            )
        }
        if (enabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC08090D))
                    .border(0.75.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Убрать фото",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun AddPhotoTile(enabled: Boolean, onClick: () -> Unit) {
    val c = LocalGlassColors.current
    val shape = RoundedCornerShape(22.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interaction, enabled)
    Column(
        modifier = Modifier
            .size(96.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .background(c.accent.copy(alpha = if (enabled) 0.08f else 0.03f))
            .border(0.8.dp, c.accent.copy(alpha = if (enabled) 0.38f else 0.15f), shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Добавить фото",
            tint = c.accent.copy(alpha = if (enabled) 0.9f else 0.4f),
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.size(3.dp))
        Text(
            text = "Ещё фото",
            style = MaterialTheme.typography.labelSmall,
            color = c.textSecondary,
        )
    }
}

@Composable
private fun LoadingCard(state: ImportUiState.Loading) {
    val c = LocalGlassColors.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        padding = PaddingValues(horizontal = 16.dp, vertical = 15.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(
                modifier = Modifier.size(30.dp),
                color = c.accent,
                strokeWidth = 3.dp,
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Распознаю расписание…",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary,
                )
                Spacer(Modifier.size(3.dp))
                Text(
                    text = "${state.providerTitle} · ${state.model} · ${state.imageCount} фото",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.size(2.dp))
                Text(
                    text = "Обычно занимает 5–30 секунд",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textTertiary,
                )
            }
        }
    }
}

@Composable
private fun ErrorCard(message: String) {
    val c = LocalGlassColors.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        padding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            IconBubble(
                icon = Icons.Rounded.ErrorOutline,
                tint = c.danger,
                background = c.danger.copy(alpha = 0.10f),
                size = 38.dp,
                iconSize = 19.dp,
                shape = RoundedCornerShape(12.dp),
            )
            Spacer(Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Не получилось",
                    style = MaterialTheme.typography.titleSmall,
                    color = c.textPrimary,
                )
                Spacer(Modifier.size(3.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                )
            }
        }
    }
}

@Composable
private fun SuccessCard(
    schedule: Schedule,
    onOpenSchedule: () -> Unit,
    onReset: () -> Unit,
) {
    val c = LocalGlassColors.current
    GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(
                icon = Icons.Rounded.CheckCircle,
                tint = c.success,
                background = c.success.copy(alpha = 0.12f),
                size = 44.dp,
                iconSize = 22.dp,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Расписание сохранено",
                    style = MaterialTheme.typography.titleLarge,
                    color = c.textPrimary,
                )
                Spacer(Modifier.size(3.dp))
                Text(
                    text = "${pluralLessons(schedule.totalLessons)} · ${pluralDays(schedule.schoolDays)} · виджет уже обновлён",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                )
            }
        }
        Spacer(Modifier.size(15.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PrimaryButton(
                text = "Открыть",
                onClick = onOpenSchedule,
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.CalendarMonth,
                compact = true,
            )
            SecondaryButton(
                text = "Новое фото",
                onClick = onReset,
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.PhotoCamera,
                compact = true,
            )
        }
    }
}

@Composable
private fun ResultPreview(schedule: Schedule, timeFormat: TimeFormat) {
    val c = LocalGlassColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(text = "Что записал AI", modifier = Modifier.padding(top = 4.dp))
        Weekday.entries.forEach { day ->
            val lessons = schedule.lessonsFor(day)
            if (lessons.isNotEmpty()) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = day.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = c.textPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        RowBadge(text = pluralLessons(lessons.size))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = formatTimeRange(
                                lessons.first().startMin,
                                lessons.last().endMin,
                                timeFormat,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textTertiary,
                        )
                    }
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = lessons.joinToString(" · ") { it.subject },
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyNote() {
    val c = LocalGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = c.textTertiary,
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Фото отправляются напрямую выбранному провайдеру AI. API-ключ хранится зашифрованным на устройстве. Проверьте расписание после импорта.",
            style = MaterialTheme.typography.bodySmall,
            color = c.textTertiary,
        )
    }
}

private fun pluralDays(count: Int): String {
    val mod100 = count % 100
    val mod10 = count % 10
    val word = when {
        mod100 in 11..14 -> "дней"
        mod10 == 1 -> "день"
        mod10 in 2..4 -> "дня"
        else -> "дней"
    }
    return "$count $word"
}
