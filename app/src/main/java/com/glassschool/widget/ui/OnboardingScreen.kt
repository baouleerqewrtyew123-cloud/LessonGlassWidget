package com.glassschool.widget.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassschool.widget.R
import com.glassschool.widget.data.AppTheme
import com.glassschool.widget.data.AppearanceSettings
import com.glassschool.widget.data.StyleMode
import com.glassschool.widget.reminders.ReminderNotifier
import com.glassschool.widget.ui.theme.LocalGlassColors
import com.glassschool.widget.ui.theme.styleDescription

private const val STEP_COUNT = 5

@Composable
fun OnboardingScreen(
    theme: AppTheme,
    appearance: AppearanceSettings,
    onThemeChange: (AppTheme) -> Unit,
    onStyleChange: (StyleMode) -> Unit,
    onFinish: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val c = LocalGlassColors.current
    val context = LocalContext.current
    var step by rememberSaveable { mutableIntStateOf(0) }
    var notificationsGranted by remember { mutableStateOf(ReminderNotifier.notificationsAllowed(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> notificationsGranted = granted }

    GlassBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(c.accent),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "GLASSSCHOOL",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.4.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = c.accentSecondary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onFinish) {
                    Text(
                        text = "Пропустить",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.textSecondary,
                    )
                }
            }

            AnimatedContent(
                targetState = step,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                transitionSpec = {
                    val forward = targetState > initialState
                    val direction = if (forward) 1 else -1
                    (slideInHorizontally(
                        animationSpec = tween(420, easing = FastOutSlowInEasing),
                    ) { width -> direction * width / 3 } +
                        fadeIn(tween(320)) +
                        scaleIn(
                            initialScale = 0.94f,
                            animationSpec = tween(420, easing = FastOutSlowInEasing),
                        )) togetherWith
                        (slideOutHorizontally(
                            animationSpec = tween(300, easing = FastOutSlowInEasing),
                        ) { width -> -direction * width / 4 } +
                            fadeOut(tween(200)) +
                            scaleOut(
                                targetScale = 0.96f,
                                animationSpec = tween(300, easing = FastOutSlowInEasing),
                            ))
                },
                label = "onboarding_step",
            ) { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 4.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    when (currentStep) {
                        0 -> WelcomeStep(
                            theme = theme,
                            style = appearance.style,
                            onThemeChange = onThemeChange,
                            onStyleChange = onStyleChange,
                        )
                        1 -> ScheduleStep(onOpenImport = onOpenImport, onOpenSchedule = onOpenSchedule)
                        2 -> WidgetStep()
                        3 -> ReminderStep(
                            granted = notificationsGranted,
                            onRequestPermission = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    notificationsGranted = true
                                }
                            },
                            onOpenSettings = onOpenSettings,
                        )
                        else -> BackgroundStep()
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(STEP_COUNT) { index ->
                    val width by animateDpAsState(
                        targetValue = if (index == step) 24.dp else 7.dp,
                        animationSpec = spring(dampingRatio = 0.6f, stiffness = 480f),
                        label = "onboarding_dot_width",
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (index == step) c.accent else c.cardBorderStrong,
                        animationSpec = tween(280),
                        label = "onboarding_dot_color",
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(width = width, height = 6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(dotColor),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (step > 0) {
                    SecondaryButton(
                        text = "Назад",
                        onClick = { step -= 1 },
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.ArrowBack,
                    )
                }
                PrimaryButton(
                    text = if (step == STEP_COUNT - 1) "Начать" else "Далее",
                    onClick = {
                        if (step == STEP_COUNT - 1) onFinish() else step += 1
                    },
                    modifier = Modifier.weight(1.3f),
                    icon = if (step == STEP_COUNT - 1) {
                        Icons.Rounded.AutoAwesome
                    } else {
                        Icons.Rounded.ArrowForward
                    },
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StepTitle(title: String, subtitle: String) {
    val c = LocalGlassColors.current
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = c.textPrimary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = c.textSecondary,
        )
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, title: String, text: String) {
    val c = LocalGlassColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        IconBubble(
            icon = icon,
            tint = c.accent,
            background = c.accent.copy(alpha = 0.12f),
            size = 38.dp,
            iconSize = 19.dp,
            shape = RoundedCornerShape(12.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = c.textPrimary,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = c.textSecondary,
            )
        }
    }
}

@Composable
private fun WelcomeStep(
    theme: AppTheme,
    style: StyleMode,
    onThemeChange: (AppTheme) -> Unit,
    onStyleChange: (StyleMode) -> Unit,
) {
    val c = LocalGlassColors.current
    val intro = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        intro.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = 180f))
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    val v = intro.value
                    alpha = v.coerceIn(0f, 1f)
                    translationY = (1f - v) * 26.dp.toPx()
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(4.dp))
            // Glass emblem
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .graphicsLayer {
                        val v = intro.value
                        val s = 0.88f + 0.12f * v
                        scaleX = s
                        scaleY = s
                    }
                    .clip(RoundedCornerShape(30.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                c.accent.copy(alpha = 0.95f),
                                c.accentSecondary.copy(alpha = 0.85f),
                            ),
                        ),
                    )
                    .border(
                        width = 0.9.dp,
                        color = c.specular.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(30.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(11.dp)
                        .size(19.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.26f))
                        .border(0.6.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = "GLASSSCHOOL",
                style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 5.sp),
                color = c.accentSecondary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Расписание всегда под рукой",
                style = MaterialTheme.typography.displaySmall,
                color = c.textPrimary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Виджет 4×2, живой отсчёт до звонка, AI-импорт по фото, напоминания и свой фон.",
                style = MaterialTheme.typography.bodyMedium,
                color = c.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }

        SectionLabel(text = "Стиль", modifier = Modifier.fillMaxWidth())
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            StyleTile(
                title = "Обычный",
                selected = style == StyleMode.DEFAULT,
                onClick = { onStyleChange(StyleMode.DEFAULT) },
                modifier = Modifier.weight(1f),
            ) { DefaultStylePreview(Modifier.fillMaxSize()) }
            StyleTile(
                title = "Liquid Glass",
                selected = style == StyleMode.LIQUID_GLASS,
                onClick = { onStyleChange(StyleMode.LIQUID_GLASS) },
                modifier = Modifier.weight(1f),
            ) { LiquidGlassPreview(Modifier.fillMaxSize()) }
            StyleTile(
                title = "Frosted Glass",
                selected = style == StyleMode.FROSTED_GLASS,
                onClick = { onStyleChange(StyleMode.FROSTED_GLASS) },
                modifier = Modifier.weight(1f),
            ) { FrostedGlassPreview(Modifier.fillMaxSize()) }
        }
        AnimatedContent(
            targetState = style,
            transitionSpec = {
                fadeIn(tween(220)) togetherWith fadeOut(tween(140))
            },
            label = "styleDescription",
        ) { current ->
            Text(
                text = styleDescription(current),
                style = MaterialTheme.typography.bodySmall,
                color = c.textSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
            )
        }

        SectionLabel(text = "Цветовая тема · ${AppTheme.entries.size} палитр", modifier = Modifier.fillMaxWidth())
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            shape = RoundedCornerShape(26.dp),
        ) {
            ThemeSwatchRow(theme = theme, onThemeChange = onThemeChange)
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Crimson Glass включена по умолчанию. Нажмите на кружок, чтобы примерить любую палитру — экран перекрасится сразу.",
                style = MaterialTheme.typography.bodySmall,
                color = c.textSecondary,
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FeatureRow(
                icon = Icons.Rounded.CalendarMonth,
                title = "Виджет 4×2",
                text = "текущий или следующий урок, день и отсчёт до звонка прямо на рабочем столе",
            )
            FeatureRow(
                icon = Icons.Rounded.AutoAwesome,
                title = "AI-импорт по фото",
                text = "сфотографируйте дневник — Gemini или OpenAI-совместимая модель соберёт расписание",
            )
            FeatureRow(
                icon = Icons.Rounded.Notifications,
                title = "Напоминания и выходные",
                text = "своё время и текст напоминания, выходные, каникулы и собственное фото на фоне",
            )
        }
    }
}

@Composable
private fun StyleTile(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    preview: @Composable () -> Unit,
) {
    val c = LocalGlassColors.current
    val interaction = remember { MutableInteractionSource() }
    val press = rememberPressScale(interaction)
    val tileScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.965f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "styleTileScale",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) c.accent else c.cardBorder,
        animationSpec = tween(220),
        label = "styleTileBorder",
    )
    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = tileScale * press
                scaleY = tileScale * press
            }
            .clip(RoundedCornerShape(22.dp))
            .background(if (selected) c.accent.copy(alpha = 0.10f) else c.surface)
            .border(if (selected) 1.4.dp else 0.8.dp, borderColor, RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(16.dp)),
        ) {
            preview()
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) c.textPrimary else c.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (selected) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = c.accent,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Spacer(Modifier.height(3.dp))
    }
}

@Composable
private fun DefaultStylePreview(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Color(0xFF0A0A0F))
            .padding(9.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "08:30",
                    color = Color(0xFFF5F5F7),
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp,
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF3B5C)),
                )
            }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(11.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (i == 0) Color(0xFFFF3B5C).copy(alpha = 0.9f)
                                else Color.White.copy(alpha = 0.10f),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun LiquidGlassPreview(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(Color(0xFF0A1028), Color(0xFF1B2454), Color(0xFF3A2A6A)),
            ),
        ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c1 = Offset(size.width * 0.82f, size.height * 0.18f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x995FD8FF), Color.Transparent),
                    center = c1,
                    radius = size.width * 0.55f,
                ),
                radius = size.width * 0.55f,
                center = c1,
            )
            val c2 = Offset(size.width * 0.15f, size.height * 0.9f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x88A78BFA), Color.Transparent),
                    center = c2,
                    radius = size.width * 0.5f,
                ),
                radius = size.width * 0.5f,
                center = c2,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(9.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .border(0.8.dp, Color.White.copy(alpha = 0.36f), RoundedCornerShape(12.dp))
                .padding(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "08:30",
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 17.sp,
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF7DD3FC).copy(alpha = 0.75f)),
                )
            }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { i ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(9.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.22f + 0.08f * i)),
                    )
                }
            }
        }
    }
}

@Composable
private fun FrostedGlassPreview(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                listOf(Color(0xFFF6F8FE), Color(0xFFD7E2F5)),
            ),
        ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c1 = Offset(size.width * 0.85f, size.height * 0.1f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x99BFD3FF), Color.Transparent),
                    center = c1,
                    radius = size.width * 0.55f,
                ),
                radius = size.width * 0.55f,
                center = c1,
            )
            val c2 = Offset(size.width * 0.1f, size.height * 0.95f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x88D9C6FF), Color.Transparent),
                    center = c2,
                    radius = size.width * 0.5f,
                ),
                radius = size.width * 0.5f,
                center = c2,
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(9.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Color.White.copy(alpha = 0.62f))
                .border(0.8.dp, Color.White.copy(alpha = 0.95f), RoundedCornerShape(13.dp))
                .padding(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "08:30",
                    color = Color(0xFF0F1320),
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 17.sp,
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3B82F6).copy(alpha = 0.85f)),
                )
            }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { i ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(9.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF0F1320).copy(alpha = 0.07f + 0.04f * i)),
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleStep(onOpenImport: () -> Unit, onOpenSchedule: () -> Unit) {
    val c = LocalGlassColors.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StepTitle(
            title = "Сначала — расписание",
            subtitle = "Два способа заполнить уроки. Можно менять и дополнять вручную в любой момент.",
        )
        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "1. Импорт по фото",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary,
                )
                Text(
                    text = "Сфотографируйте дневник или расписание. Модель распознает дни, время, предметы и кабинеты. Ключ провайдера укажите в «Настройках → Нейросеть для фото».",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                )
                PrimaryButton(
                    text = "Открыть AI-импорт",
                    onClick = onOpenImport,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.AutoAwesome,
                )
            }
        }
        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "2. Вручную",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary,
                )
                Text(
                    text = "Выберите день и нажмите «+ Урок»: время, предмет, кабинет и учитель.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary,
                )
                SecondaryButton(
                    text = "Открыть расписание",
                    onClick = onOpenSchedule,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.CalendarMonth,
                )
            }
        }
    }
}

@Composable
private fun WidgetStep() {
    val c = LocalGlassColors.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StepTitle(
            title = "Виджет на рабочий стол",
            subtitle = "Он обновляется сам и показывает отсчёт до звонка без открытия приложения.",
        )
        Image(
            painter = painterResource(R.drawable.widget_preview),
            contentDescription = "Превью виджета GlassSchool",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 190.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(0.8.dp, c.cardBorderStrong, RoundedCornerShape(22.dp)),
        )
        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                NumberedHint("1", "Удерживайте палец на свободном месте рабочего стола")
                NumberedHint("2", "Выберите «Виджеты» и найдите GlassSchool")
                NumberedHint("3", "Перетащите «Расписание · GlassSchool» на экран")
            }
        }
    }
}

@Composable
private fun ReminderStep(
    granted: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val c = LocalGlassColors.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StepTitle(
            title = "Напоминания и выходные",
            subtitle = "GlassSchool может заранее напомнить о школе и красиво показать выходной день.",
        )
        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureRow(
                    icon = Icons.Rounded.Notifications,
                    title = "Напоминание перед первым уроком",
                    text = "Например, за 60 минут: «Пора выходить в школу и собрать портфель». Время и текст настраиваются.",
                )
                FeatureRow(
                    icon = Icons.Rounded.CheckCircle,
                    title = "Свои выходные",
                    text = "Отметьте дату или день недели — виджет напишет ваш текст, например «Сегодня выходной — отдыхай».",
                )
                if (granted) {
                    Text(
                        text = "Уведомления разрешены ✓",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.success,
                    )
                } else {
                    PrimaryButton(
                        text = "Разрешить уведомления",
                        onClick = onRequestPermission,
                        modifier = Modifier.fillMaxWidth(),
                        icon = Icons.Rounded.Notifications,
                    )
                }
                SecondaryButton(
                    text = "Настроить напоминания",
                    onClick = onOpenSettings,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun BackgroundStep() {
    val c = LocalGlassColors.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StepTitle(
            title = "Свой фон и стекло",
            subtitle = "Три стиля, 10 цветовых палитр — или собственное фото с размытием и прозрачным стеклом.",
        )
        GlassCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                FeatureRow(
                    icon = Icons.Rounded.Palette,
                    title = "Фото на фоне приложения",
                    text = "Выберите картинку, настройте блюр и затемнение — стеклянные карточки останутся поверх.",
                )
                FeatureRow(
                    icon = Icons.Rounded.CheckCircle,
                    title = "Стекло любой плотности",
                    text = "Слайдер «Плотность стекла» делает карточки почти прозрачными.",
                )
                FeatureRow(
                    icon = Icons.Rounded.CalendarMonth,
                    title = "Виджет на обоях",
                    text = "В настройках виджета выберите «Прозрачный» или «Своё фото» — будет виден рабочий стол.",
                )
            }
        }
        Text(
            text = "Всё это доступно в разделе «Настройки». Удачного учебного года!",
            style = MaterialTheme.typography.bodySmall,
            color = c.textSecondary,
        )
    }
}

@Composable
private fun NumberedHint(number: String, text: String) {
    val c = LocalGlassColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(c.accent.copy(alpha = 0.16f))
                .border(0.8.dp, c.accent.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = c.accent,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = c.textPrimary.copy(alpha = 0.86f),
            modifier = Modifier.weight(1f),
        )
    }
}
