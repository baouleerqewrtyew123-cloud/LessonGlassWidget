package com.glassschool.widget.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.glassschool.widget.MainViewModel
import com.glassschool.widget.ui.theme.GlassSchoolTheme
import com.glassschool.widget.ui.theme.LiquidBackground
import com.glassschool.widget.ui.theme.LocalGlassAlpha
import com.glassschool.widget.ui.theme.LocalGlassPalette

private data class NavItem(
    val label: String,
    val icon: ImageVector,
    val index: Int,
)

@Composable
fun GlassSchoolApp(viewModel: MainViewModel = viewModel()) {
    val schedule by viewModel.schedule.collectAsStateWithLifecycle()
    val vacations by viewModel.vacations.collectAsStateWithLifecycle()
    val theme by viewModel.theme.collectAsStateWithLifecycle()
    val settings by viewModel.aiSettings.collectAsStateWithLifecycle()
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()
    val background by viewModel.background.collectAsStateWithLifecycle()
    val dayOffs by viewModel.dayOffs.collectAsStateWithLifecycle()
    val reminder by viewModel.reminder.collectAsStateWithLifecycle()
    val onboardingDone by viewModel.onboardingDone.collectAsStateWithLifecycle()
    val images by viewModel.selectedImages.collectAsStateWithLifecycle()
    val importState by viewModel.importState.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    var tab by rememberSaveable { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(MainViewModel.MAX_IMAGES),
    ) { uris ->
        viewModel.onImagesPicked(uris)
    }
    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.importFont(uri)
    }
    val backgroundPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) viewModel.importBackgroundImage(uri)
    }

    LaunchedEffect(message) {
        val text = message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessage()
        }
    }

    GlassSchoolTheme(theme = theme, appearance = appearance, background = background) {
        AnimatedContent(
            targetState = onboardingDone,
            transitionSpec = {
                (fadeIn(tween(520, easing = FastOutSlowInEasing)) +
                    scaleIn(initialScale = 0.94f, animationSpec = tween(560, easing = FastOutSlowInEasing))) togetherWith
                    (fadeOut(tween(320)) +
                        scaleOut(targetScale = 1.04f, animationSpec = tween(420, easing = FastOutSlowInEasing)))
            },
            label = "root_onboarding_transition",
            modifier = Modifier.fillMaxSize(),
        ) { done ->
            if (!done) {
                OnboardingScreen(
                    theme = theme,
                    onThemeChange = { selectedTheme -> viewModel.setTheme(selectedTheme) },
                    onFinish = { viewModel.completeOnboarding() },
                    onOpenSchedule = {
                        tab = 0
                        viewModel.completeOnboarding()
                    },
                    onOpenImport = {
                        tab = 1
                        viewModel.completeOnboarding()
                    },
                    onOpenSettings = {
                        tab = 2
                        viewModel.completeOnboarding()
                    },
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                ) {
                    LiquidBackground()
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            GlassDock(
                                selected = tab,
                                onSelect = { index -> tab = index },
                            )
                        },
                    ) { innerPadding ->
                        AnimatedContent(
                            targetState = tab,
                            transitionSpec = {
                                val direction = if (targetState > initialState) 1 else -1
                                (slideInHorizontally(
                                    animationSpec = tween(400, easing = FastOutSlowInEasing),
                                ) { width -> direction * width / 4 } +
                                    fadeIn(tween(300)) +
                                    scaleIn(
                                        initialScale = 0.96f,
                                        animationSpec = tween(400, easing = FastOutSlowInEasing),
                                    )) togetherWith
                                    (slideOutHorizontally(
                                        animationSpec = tween(300, easing = FastOutSlowInEasing),
                                    ) { width -> -direction * width / 5 } +
                                        fadeOut(tween(200)) +
                                        scaleOut(
                                            targetScale = 0.97f,
                                            animationSpec = tween(300, easing = FastOutSlowInEasing),
                                        ))
                            },
                            label = "tab_content_transition",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) { currentTab ->
                            Box(modifier = Modifier.fillMaxSize()) {
                                when (currentTab) {
                                    0 -> ScheduleScreen(
                                        schedule = schedule,
                                        vacations = vacations,
                                        dayOffs = dayOffs,
                                        timeFormat = appearance.timeFormat,
                                        onSaveLesson = { day, original, lesson ->
                                            viewModel.saveLesson(day, original, lesson)
                                        },
                                        onDeleteLesson = { day, lesson ->
                                            viewModel.deleteLesson(day, lesson)
                                        },
                                        onClearDay = { day -> viewModel.clearDay(day) },
                                    )

                                    1 -> ImportScreen(
                                        images = images,
                                        importState = importState,
                                        settings = settings,
                                        timeFormat = appearance.timeFormat,
                                        hasSchedule = schedule.hasLessons,
                                        onPickPhotos = {
                                            picker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                            )
                                        },
                                        onRemoveImage = { uri -> viewModel.removeImage(uri) },
                                        onRecognize = { viewModel.recognizeSchedule() },
                                        onReset = { viewModel.resetImport() },
                                        onOpenSettings = { tab = 2 },
                                        onOpenSchedule = { tab = 0 },
                                    )

                                    else -> SettingsScreen(
                                        settings = settings,
                                        theme = theme,
                                        appearance = appearance,
                                        background = background,
                                        dayOffs = dayOffs,
                                        reminder = reminder,
                                        vacations = vacations,
                                        totalLessons = schedule.totalLessons,
                                        onSaveVacations = { updated -> viewModel.saveVacations(updated) },
                                        onSaveDayOffs = { updated -> viewModel.saveDayOffs(updated) },
                                        onSaveReminder = { updated -> viewModel.saveReminder(updated) },
                                        onSaveBackground = { updated -> viewModel.saveBackground(updated) },
                                        onPickBackgroundImage = {
                                            backgroundPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                            )
                                        },
                                        onClearBackgroundImage = { viewModel.clearBackgroundImage() },
                                        onSaveAi = { updated -> viewModel.saveAiSettings(updated) },
                                        onThemeChange = { selectedTheme -> viewModel.setTheme(selectedTheme) },
                                        onAppearanceSave = { updated -> viewModel.saveAppearance(updated) },
                                        onFontScalePreview = { scale -> viewModel.previewFontScale(scale) },
                                        onPickFont = { fontPicker.launch(arrayOf("*/*")) },
                                        onResetCustomFont = { viewModel.resetCustomFont() },
                                        onClearAll = { viewModel.clearSchedule() },
                                        onRefreshWidget = { viewModel.refreshWidgets() },
                                        onShowOnboarding = { viewModel.showOnboardingAgain() },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating glass dock:
 *  - slides/scales in on first frame,
 *  - a glowing selection pill slides between items with a spring,
 *  - only the active item expands its label,
 *  - every tap gets a bounce and a ripple.
 */
@Composable
private fun GlassDock(
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val palette = LocalGlassPalette.current
    val glassAlpha = LocalGlassAlpha.current
    val barShape = RoundedCornerShape(30.dp)
    val itemShape = RoundedCornerShape(22.dp)
    val items = remember {
        listOf(
            NavItem("Расписание", Icons.Rounded.CalendarMonth, 0),
            NavItem("AI-импорт", Icons.Rounded.AutoAwesome, 1),
            NavItem("Настройки", Icons.Rounded.Settings, 2),
        )
    }
    val barTop by animateColorAsState(
        targetValue = palette.glassTop.copy(alpha = (palette.glassTop.alpha * glassAlpha).coerceAtLeast(0.55f)),
        animationSpec = tween(400),
        label = "dock_top",
    )
    val barBottom by animateColorAsState(
        targetValue = palette.glassBottom.copy(alpha = (palette.glassBottom.alpha * glassAlpha).coerceAtLeast(0.6f)),
        animationSpec = tween(400),
        label = "dock_bottom",
    )
    val glow by rememberInfiniteTransition(label = "dock_glow").animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "dock_glow_value",
    )
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val enter by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f),
        label = "dock_enter",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .graphicsLayer {
                alpha = enter
                translationY = (1f - enter) * 72.dp.toPx()
                val enterScale = 0.92f + 0.08f * enter
                scaleX = enterScale
                scaleY = enterScale
            }
            .shadow(
                elevation = 24.dp,
                shape = barShape,
                ambientColor = palette.accent.copy(alpha = 0.32f),
                spotColor = palette.accent.copy(alpha = 0.42f),
            )
            .clip(barShape)
            .background(Brush.verticalGradient(listOf(barTop, barBottom)))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.30f),
                        palette.glassBorder.copy(alpha = 0.65f),
                    ),
                ),
                shape = barShape,
            )
            .padding(5.dp),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val spacing = 4.dp
            val itemWidth = (maxWidth - spacing * 2) / 3
            val indicatorX by animateDpAsState(
                targetValue = itemWidth * selected + spacing * selected,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                label = "dock_indicator_x",
            )
            // Sliding selection pill.
            Box(
                modifier = Modifier
                    .offset(x = indicatorX)
                    .width(itemWidth)
                    .height(50.dp)
                    .clip(itemShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.accent.copy(alpha = 0.30f),
                                palette.accent.copy(alpha = 0.12f),
                            ),
                        ),
                    )
                    .border(1.dp, palette.accent.copy(alpha = 0.55f), itemShape)
                    .drawBehind {
                        val radius = size.width * 0.95f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.accent.copy(alpha = glow * 0.45f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width / 2f, 0f),
                                radius = radius,
                            ),
                            radius = radius,
                            center = Offset(size.width / 2f, 0f),
                        )
                    },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val isSelected = selected == item.index
                    val interactionSource = remember(item.index) { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val pressScale by animateFloatAsState(
                        targetValue = if (pressed) 0.86f else 1f,
                        animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f),
                        label = "dock_item_press",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.16f else 1f,
                        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
                        label = "dock_item_icon_scale",
                    )
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) palette.accent else Color.White.copy(alpha = 0.64f),
                        animationSpec = tween(260),
                        label = "dock_item_tint",
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) palette.accent else Color.White.copy(alpha = 0.74f),
                        animationSpec = tween(260),
                        label = "dock_item_label",
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .clip(itemShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(color = palette.accent.copy(alpha = 0.26f)),
                                role = Role.Tab,
                                onClick = { onSelect(item.index) },
                            ),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                },
                        )
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn(tween(200)) +
                                expandHorizontally(
                                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                                    expandFrom = Alignment.Start,
                                ),
                            exit = fadeOut(tween(120)) +
                                shrinkHorizontally(
                                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                                    shrinkTowards = Alignment.Start,
                                ),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = item.label,
                                    color = labelColor,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}