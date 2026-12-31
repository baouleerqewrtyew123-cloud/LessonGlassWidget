package com.glassschool.widget.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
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
import com.glassschool.widget.ui.theme.GlassCard
import com.glassschool.widget.ui.theme.LocalGlassPalette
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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeader(
                eyebrow = "AI-импорт",
                title = "Фото → расписание",
                subtitle = "Gemini и любые OpenAI-совместимые vision-модели",
            )
        }
        item {
            ProviderSummaryCard(
                providerTitle = provider.title,
                model = model,
                keyMissing = keyMissing,
                onOpenSettings = onOpenSettings,
            )
        }

        if (state is ImportUiState.Success) {
            item {
                SuccessCard(
                    schedule = state.schedule,
                    onOpenSchedule = onOpenSchedule,
                    onReset = onReset,
                )
            }
            item {
                ResultPreview(schedule = state.schedule, timeFormat = timeFormat)
            }
            item {
                PrivacyNote()
            }
        } else {
            item {
                PhotoPickerCard(
                    images = images,
                    enabled = !isLoading,
                    onPickPhotos = onPickPhotos,
                    onRemoveImage = onRemoveImage,
                )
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
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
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
    val palette = LocalGlassPalette.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
        shape = RoundedCornerShape(22.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.14f))
                    .border(1.dp, palette.accent.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "НЕЙРОСЕТЬ",
                    color = Color.White.copy(alpha = 0.42f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.0.sp,
                )
                Spacer(Modifier.size(2.dp))
                Text(
                    text = "$providerTitle · $model",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "Изменить",
                color = palette.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenSettings)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            )
        }
        if (keyMissing) {
            Spacer(Modifier.size(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.10f))
                    .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "API-ключ не указан — импорт не запустится",
                    color = Color(0xFFFFC2C2),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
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
    val palette = LocalGlassPalette.current
    val hintPulse = rememberInfiniteTransition(label = "photo_hint_pulse")
    val iconPulse by hintPulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "photo_hint_icon_pulse",
    )
    GlassCard(modifier = Modifier.fillMaxWidth()) {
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
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    palette.accent.copy(alpha = 0.26f),
                                    Color.White.copy(alpha = 0.04f),
                                ),
                            ),
                        )
                        .border(1.dp, palette.accent.copy(alpha = 0.42f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(29.dp),
                    )
                }
                Spacer(Modifier.size(13.dp))
                Text(
                    text = "Загрузите фото расписания",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.size(5.dp))
                Text(
                    text = "Подойдёт фото стенда, дневника или скриншот. Можно выбрать до ${MainViewModel.MAX_IMAGES} фото сразу — AI объединит дни в одно расписание.",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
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
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.1.sp,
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
                color = Color.White.copy(alpha = 0.48f),
                fontSize = 12.sp,
                lineHeight = 17.sp,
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
    val palette = LocalGlassPalette.current
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = uri) {
        value = withContext(Dispatchers.IO) {
            ImagePreparer.loadThumbnail(context, uri, 360)
        }
    }
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.13f), shape),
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
                modifier = Modifier.size(22.dp).align(Alignment.Center),
                color = palette.accent,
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
                    .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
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
    val palette = LocalGlassPalette.current
    val shape = RoundedCornerShape(20.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 800f),
        label = "add_photo_press",
    )
    Column(
        modifier = Modifier
            .size(96.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .background(palette.accent.copy(alpha = if (enabled) 0.08f else 0.03f))
            .border(1.dp, palette.accent.copy(alpha = if (enabled) 0.35f else 0.15f), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.accent.copy(alpha = 0.3f)),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Добавить фото",
            tint = palette.accent.copy(alpha = if (enabled) 0.9f else 0.4f),
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.size(3.dp))
        Text(
            text = "Ещё фото",
            color = Color.White.copy(alpha = if (enabled) 0.65f else 0.3f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun LoadingCard(state: ImportUiState.Loading) {
    val palette = LocalGlassPalette.current
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 15.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(
                modifier = Modifier.size(30.dp),
                color = palette.accent,
                strokeWidth = 3.dp,
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Распознаю расписание…",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.size(3.dp))
                Text(
                    text = "${state.providerTitle} · ${state.model} · ${state.imageCount} фото",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.size(2.dp))
                Text(
                    text = "Обычно занимает 5–30 секунд",
                    color = Color.White.copy(alpha = 0.42f),
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun ErrorCard(message: String) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Не получилось",
                    color = Color(0xFFFFD0D0),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.size(3.dp))
                Text(
                    text = message,
                    color = Color.White.copy(alpha = 0.76f),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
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
    val palette = LocalGlassPalette.current
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.16f))
                    .border(1.dp, palette.accent.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(23.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Расписание сохранено",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.size(3.dp))
                Text(
                    text = "${pluralLessons(schedule.totalLessons)} · ${pluralDays(schedule.schoolDays)} · виджет уже обновлён",
                    color = Color.White.copy(alpha = 0.56f),
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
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
            )
            SecondaryButton(
                text = "Новое фото",
                onClick = onReset,
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.PhotoCamera,
            )
        }
    }
}

@Composable
private fun ResultPreview(schedule: Schedule, timeFormat: TimeFormat) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(text = "Что записал AI", modifier = Modifier.padding(top = 2.dp))
        Weekday.entries.forEach { day ->
            val lessons = schedule.lessonsFor(day)
            if (lessons.isNotEmpty()) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = day.title,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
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
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp,
                        )
                    }
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = lessons.joinToString(" · ") { it.subject },
                        color = Color.White.copy(alpha = 0.62f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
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
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.34f),
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Фото отправляются напрямую выбранному провайдеру AI. API-ключ хранится зашифрованным на устройстве. Проверьте расписание после импорта.",
            color = Color.White.copy(alpha = 0.4f),
            fontSize = 11.sp,
            lineHeight = 16.sp,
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
