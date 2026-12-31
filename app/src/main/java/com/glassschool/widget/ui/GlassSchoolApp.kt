package com.glassschool.widget.ui

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.glassschool.widget.MainViewModel
import com.glassschool.widget.ui.theme.GlassSchoolTheme
import com.glassschool.widget.ui.theme.LocalGlassColors
import kotlin.math.roundToInt

private data class NavItem(
    val label: String,
    val icon: ImageVector,
    val index: Int,
)

@Composable
fun GlassSchoolApp(viewModel: MainViewModel = viewModel()) {
    val schedule by viewModel.schedule.collectAsStateWithLifecycle()
    val vacations by viewModel.vacations.collectAsStateWithLifecycle()
    val eventCountdown by viewModel.eventCountdown.collectAsStateWithLifecycle()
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
    val tabStateHolder = rememberSaveableStateHolder()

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
        val colors = LocalGlassColors.current
        val view = LocalView.current
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = colors.isLight
            controller.isAppearanceLightNavigationBars = colors.isLight
        }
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
                    appearance = appearance,
                    onThemeChange = { selectedTheme -> viewModel.setTheme(selectedTheme) },
                    onStyleChange = { style ->
                        viewModel.saveAppearance(appearance.copy(style = style))
                    },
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
                GlassBackground {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .statusBarsPadding(),
                            ) {
                                AnimatedContent(
                                    targetState = tab,
                                    transitionSpec = {
                                        val forward = targetState > initialState
                                        (
                                            fadeIn(tween(220)) +
                                                slideInHorizontally(
                                                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f),
                                                ) { if (forward) it / 8 else -it / 8 } +
                                                scaleIn(initialScale = 0.97f, animationSpec = tween(260))
                                            ) togetherWith (
                                            fadeOut(tween(140)) +
                                                slideOutHorizontally(tween(180)) { if (forward) -it / 14 else it / 14 } +
                                                scaleOut(targetScale = 0.985f, animationSpec = tween(180))
                                            )
                                    },
                                    label = "tab_content_transition",
                                    modifier = Modifier.fillMaxSize(),
                                ) { currentTab ->
                                    tabStateHolder.SaveableStateProvider(currentTab) {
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
                                                    eventCountdown = eventCountdown,
                                                    totalLessons = schedule.totalLessons,
                                                    onSaveVacations = { updated -> viewModel.saveVacations(updated) },
                                                    onSaveEventCountdown = { updated -> viewModel.saveEventCountdown(updated) },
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

                            GlassBottomBar(
                                selected = tab,
                                onSelect = { index -> tab = index },
                            )
                        }
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(start = 16.dp, end = 16.dp, bottom = 82.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Floating thin glass dock in the GlassAlarm 2.4 style:
 *  - 58 dp capsule with a hairline rim and soft shadow,
 *  - a sliding glass selection pill behind the items,
 *  - the active icon springs up and scales, the label brightens,
 *  - every tap gets a press bounce and a haptic click.
 */
@Composable
private fun GlassBottomBar(
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val c = LocalGlassColors.current
    val haptics = LocalHapticFeedback.current
    val items = remember {
        listOf(
            NavItem("Расписание", Icons.Rounded.CalendarMonth, 0),
            NavItem("AI-импорт", Icons.Rounded.AutoAwesome, 1),
            NavItem("Настройки", Icons.Rounded.Settings, 2),
        )
    }
    val selectedIndex = items.indexOfFirst { it.index == selected }.coerceAtLeast(0)
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 420f),
        label = "dockIndex",
    )
    val indicatorColor by animateColorAsState(
        targetValue = when {
            c.isFrosted -> c.accent.copy(alpha = 0.13f)
            c.isGlass -> c.accent.copy(alpha = 0.16f)
            else -> Color.White.copy(alpha = 0.08f)
        },
        animationSpec = tween(260),
        label = "dockIndicator",
    )
    val shape = RoundedCornerShape(30.dp)
    val indicatorShape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Transparent,
                        c.bgBottom.copy(alpha = if (c.isLight) 0.20f else 0.34f),
                    ),
                ),
            )
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 8.dp),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = shape,
                    ambientColor = c.shadow.copy(alpha = 0.45f),
                    spotColor = c.shadow.copy(alpha = 0.55f),
                )
                .clip(shape)
                .background(c.navBackground)
                .border(0.8.dp, c.cardBorderStrong, shape)
                .padding(4.dp),
        ) {
            val density = LocalDensity.current
            val itemWidth = maxWidth / items.size
            val itemWidthPx = with(density) { itemWidth.toPx() }

            // Sliding glass selection pill behind the dock items.
            Box(
                modifier = Modifier
                    .offset { IntOffset((animatedIndex * itemWidthPx).roundToInt(), 0) }
                    .width(itemWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 1.5.dp)
                    .clip(indicatorShape)
                    .background(indicatorColor)
                    .then(
                        if (c.isGlass) {
                            Modifier.border(0.8.dp, c.accent.copy(alpha = 0.35f), indicatorShape)
                        } else {
                            Modifier
                        },
                    ),
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = selected == item.index
                    val iconColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            if (c.isLight) c.accent else c.accentSecondary
                        } else {
                            c.textTertiary
                        },
                        animationSpec = tween(220),
                        label = "dockIconColor$index",
                    )
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) c.textPrimary else c.textTertiary,
                        animationSpec = tween(220),
                        label = "dockTextColor$index",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.14f else 1f,
                        animationSpec = spring(dampingRatio = 0.45f, stiffness = 480f),
                        label = "dockIconScale$index",
                    )
                    val iconLift by animateFloatAsState(
                        targetValue = if (isSelected) -1.5f else 0f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                        label = "dockIconLift$index",
                    )
                    val labelAlpha by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0.70f,
                        animationSpec = tween(220),
                        label = "dockLabelAlpha$index",
                    )
                    val interaction = remember { MutableInteractionSource() }
                    val pressScale = rememberPressScale(interaction)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .clip(indicatorShape)
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                            ) {
                                if (!isSelected) {
                                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                                    onSelect(item.index)
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = iconColor,
                            modifier = Modifier
                                .size(21.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                    translationY = iconLift.dp.toPx()
                                },
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, letterSpacing = 0.2.sp),
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.graphicsLayer { alpha = labelAlpha },
                        )
                    }
                }
            }
        }
    }
}
