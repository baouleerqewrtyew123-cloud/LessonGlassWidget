package com.glassschool.widget.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassschool.widget.R
import com.glassschool.widget.data.AppTheme
import com.glassschool.widget.reminders.ReminderNotifier
import com.glassschool.widget.ui.theme.GlassCard
import com.glassschool.widget.ui.theme.LiquidBackground
import com.glassschool.widget.ui.theme.LocalGlassPalette

private const val STEP_COUNT = 5

@Composable
fun OnboardingScreen(
    theme: AppTheme,
    onThemeChange: (AppTheme) -> Unit,
    onFinish: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val palette = LocalGlassPalette.current
    val context = LocalContext.current
    var step by rememberSaveable { mutableIntStateOf(0) }
    var notificationsGranted by remember { mutableStateOf(ReminderNotifier.notificationsAllowed(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> notificationsGranted = granted }

    val brandPulse by rememberInfiniteTransition(label = "onboarding_brand")
        .animateFloat(
            initialValue = 0.35f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "onboarding_brand_pulse",
        )

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = brandPulse)),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "GLASSSCHOOL",
                    color = palette.accent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.2.sp,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onFinish) {
                    Text(
                        text = "Пропустить",
                        color = Color.White.copy(alpha = 0.76f),
                        fontSize = 13.sp,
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
                        .padding(vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    when (currentStep) {
                        0 -> WelcomeStep(theme = theme, onThemeChange = onThemeChange)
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
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(STEP_COUNT) { index ->
                    val width by animateDpAsState(
                        targetValue = if (index == step) 26.dp else 7.dp,
                        animationSpec = spring(dampingRatio = 0.6f, stiffness = 480f),
                        label = "onboarding_dot_width",
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (index == step) palette.accent else Color.White.copy(alpha = 0.26f),
                        animationSpec = tween(280),
                        label = "onboarding_dot_color",
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(width = width, height = 7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(dotColor),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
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
        }
    }
}

@Composable
private fun StepTitle(title: String, subtitle: String) {
    Column {
        AnimatedGradientText(
            text = title,
            modifier = Modifier.fillMaxWidth(),
            fontSize = 28,
            lineHeight = 33,
            textAlign = TextAlign.Start,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp,
            lineHeight = 21.sp,
        )
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, title: String, text: String) {
    val palette = LocalGlassPalette.current
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(palette.accent.copy(alpha = 0.16f))
                .border(1.dp, palette.accent.copy(alpha = 0.32f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = text,
                color = Color.White.copy(alpha = 0.64f),
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun FeatureChip(
    icon: ImageVector,
    title: String,
    text: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.glassTop.copy(alpha = 0.72f),
                        palette.glassBottom.copy(alpha = 0.58f),
                    ),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.12f), shape)
            .padding(horizontal = 11.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(palette.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(15.dp),
                )
            }
            Spacer(Modifier.width(7.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.64f),
            fontSize = 11.5.sp,
            lineHeight = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun WelcomeStep(theme: AppTheme, onThemeChange: (AppTheme) -> Unit) {
    val palette = LocalGlassPalette.current
    val infinite = rememberInfiniteTransition(label = "welcome_hero")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "welcome_pulse_value",
    )
    val float by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "welcome_float_value",
    )
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
        ),
        label = "welcome_ring_spin",
    )
    val glow by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "welcome_glow_value",
    )
    val iconFloat by animateFloatAsState(
        targetValue = float,
        animationSpec = tween(120),
        label = "welcome_icon_float",
    )

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(modifier = Modifier.size(108.dp), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .graphicsLayer {
                            rotationZ = spin
                            scaleX = pulse
                            scaleY = pulse
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(
                                    Color.Transparent,
                                    palette.accent.copy(alpha = 0.85f),
                                    palette.accentSecondary.copy(alpha = 0.85f),
                                    Color.Transparent,
                                    palette.accent.copy(alpha = 0.55f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .size(94.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    palette.accent.copy(alpha = 0.20f + 0.22f * glow),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .graphicsLayer { translationY = iconFloat }
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    palette.glassTop.copy(alpha = 0.96f),
                                    palette.glassBottom.copy(alpha = 0.96f),
                                ),
                            ),
                        )
                        .border(1.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(26.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(38.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            AnimatedGradientText(
                text = "GlassSchool",
                fontSize = 40,
                lineHeight = 44,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Расписание, звонки и каникулы под рукой — на виджете и в приложении",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ЦВЕТОВАЯ ТЕМА",
                            color = palette.accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.3.sp,
                        )
                        Spacer(Modifier.height(3.dp))
                        AnimatedContent(
                            targetState = theme,
                            transitionSpec = {
                                (fadeIn(tween(220)) +
                                    scaleIn(initialScale = 0.9f, animationSpec = tween(240))) togetherWith
                                    fadeOut(tween(140))
                            },
                            label = "welcome_theme_name",
                        ) { current ->
                            Text(
                                text = current.title,
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    AnimatedVisibility(
                        visible = theme == AppTheme.CRIMSON,
                        enter = fadeIn(tween(200)) + expandVertically(tween(200)),
                        exit = fadeOut(tween(120)) + shrinkVertically(tween(160)),
                    ) {
                        RowBadge(text = "По умолчанию")
                    }
                }
                ThemeSwatchRow(theme = theme, onThemeChange = onThemeChange)
                Text(
                    text = "Crimson Glass включена по умолчанию. Нажмите на кружок, чтобы примерить любую из 10 тем — экран перекрасится сразу.",
                    color = Color.White.copy(alpha = 0.66f),
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FeatureChip(
                    icon = Icons.Rounded.CalendarMonth,
                    title = "Виджет 4×2",
                    text = "урок и отсчёт до звонка",
                    modifier = Modifier.weight(1f),
                )
                FeatureChip(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "AI-импорт",
                    text = "расписание по фото",
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FeatureChip(
                    icon = Icons.Rounded.Notifications,
                    title = "Напоминания",
                    text = "перед первым уроком",
                    modifier = Modifier.weight(1f),
                )
                FeatureChip(
                    icon = Icons.Rounded.Palette,
                    title = "Свой фон",
                    text = "фото, блюр и стекло",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ScheduleStep(onOpenImport: () -> Unit, onOpenSchedule: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StepTitle(
            title = "Сначала — расписание",
            subtitle = "Два способа заполнить уроки. Можно менять и дополнять вручную в любой момент.",
        )
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "1. Импорт по фото",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Сфотографируйте дневник или расписание. Модель распознает дни, время, предметы и кабинеты. Ключ провайдера укажите в «Настройках → Нейросеть для фото».",
                    color = Color.White.copy(alpha = 0.64f),
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                )
                PrimaryButton(
                    text = "Открыть AI-импорт",
                    onClick = onOpenImport,
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Rounded.AutoAwesome,
                )
            }
        }
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "2. Вручную",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Выберите день и нажмите «+ Урок»: время, предмет, кабинет и учитель.",
                    color = Color.White.copy(alpha = 0.64f),
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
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
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp)),
        )
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
    val palette = LocalGlassPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StepTitle(
            title = "Напоминания и выходные",
            subtitle = "GlassSchool может заранее напомнить о школе и красиво показать выходной день.",
        )
        GlassCard(modifier = Modifier.fillMaxWidth()) {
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
                        color = palette.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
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
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StepTitle(
            title = "Свой фон и стекло",
            subtitle = "10 готовых тем — или собственное фото с размытием и прозрачным стеклом.",
        )
        GlassCard(modifier = Modifier.fillMaxWidth()) {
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
            color = Color.White.copy(alpha = 0.66f),
            fontSize = 13.sp,
            lineHeight = 19.sp,
        )
    }
}

@Composable
private fun NumberedHint(number: String, text: String) {
    val palette = LocalGlassPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(50))
                .background(palette.accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                color = palette.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.84f),
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            modifier = Modifier.weight(1f),
        )
    }
}