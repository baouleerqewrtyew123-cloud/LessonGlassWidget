package com.glassschool.widget.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
        if (!onboardingDone) {
            OnboardingScreen(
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
                        GlassNavBar(
                            selected = tab,
                            onSelect = { index -> tab = index },
                        )
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        when (tab) {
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

@Composable
private fun GlassNavBar(
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val palette = LocalGlassPalette.current
    val glassAlpha = LocalGlassAlpha.current
    val barShape = RoundedCornerShape(28.dp)
    val itemShape = RoundedCornerShape(22.dp)
    val items = listOf(
        NavItem("Расписание", Icons.Rounded.CalendarMonth, 0),
        NavItem("AI-импорт", Icons.Rounded.AutoAwesome, 1),
        NavItem("Настройки", Icons.Rounded.Settings, 2),
    )
    val barBackground = if (palette.minimal) {
        palette.surfaceSolid.copy(alpha = glassAlpha)
    } else {
        palette.glassBottom.copy(alpha = palette.glassBottom.alpha * glassAlpha)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(barShape)
            .background(barBackground)
            .border(1.dp, palette.glassBorder, barShape)
            .padding(5.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items.forEach { item ->
                val isSelected = selected == item.index
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(itemShape)
                        .background(
                            if (isSelected) palette.accent.copy(alpha = 0.16f) else Color.Transparent,
                        )
                        .clickable { onSelect(item.index) }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (isSelected) palette.accent else Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = item.label,
                        color = if (isSelected) palette.accent else Color.White.copy(alpha = 0.62f),
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
