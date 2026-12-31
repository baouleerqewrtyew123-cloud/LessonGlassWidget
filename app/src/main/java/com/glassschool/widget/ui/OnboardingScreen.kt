package com.glassschool.widget.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassschool.widget.R
import com.glassschool.widget.reminders.ReminderNotifier
import com.glassschool.widget.ui.theme.GlassCard
import com.glassschool.widget.ui.theme.LiquidBackground
import com.glassschool.widget.ui.theme.LocalGlassPalette

private const val STEP_COUNT = 5

@Composable
fun OnboardingScreen(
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
                        color = Color.White.copy(alpha = 0.55f),
                        fontSize = 13.sp,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                when (step) {
                    0 -> WelcomeStep()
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(STEP_COUNT) { index ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(if (index == step) 22.dp else 7.dp, 7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (index == step) palette.accent else Color.White.copy(alpha = 0.22f),
                            ),
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (step > 0) {
                    SecondaryButton(
                        text = "Назад",
                        onClick = { step -= 1 },
                        modifier = Modifier.weight(1f),
                    )
                }
                PrimaryButton(
                    text = if (step == STEP_COUNT - 1) "Начать" else "Далее",
                    onClick = {
                        if (step == STEP_COUNT - 1) onFinish() else step += 1
                    },
                    modifier = Modifier.weight(1.3f),
                )
            }
        }
    }
}

@Composable
private fun StepTitle(title: String, subtitle: String) {
    Column {
        Text(
            text = title,
            color = Color.White,
            fontSize = 28.sp,
            lineHeight = 33.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            color = Color.White.copy(alpha = 0.62f),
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
                .background(palette.accent.copy(alpha = 0.14f))
                .border(1.dp, palette.accent.copy(alpha = 0.28f), RoundedCornerShape(13.dp)),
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
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun WelcomeStep() {
    val palette = LocalGlassPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.accent.copy(alpha = 0.15f))
                    .border(1.dp, palette.accent.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(38.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "GlassSchool",
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Расписание, звонки и каникулы под рукой — на виджете и в приложении",
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            )
        }
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                FeatureRow(
                    icon = Icons.Rounded.CalendarMonth,
                    title = "Живой виджет 4×2",
                    text = "Текущий или следующий урок, день и отсчёт до звонка — в днях и часах",
                )
                FeatureRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "AI-импорт по фото",
                    text = "Расписание со снимка → готовые уроки (Gemini, OpenAI, OpenRouter)",
                )
                FeatureRow(
                    icon = Icons.Rounded.Notifications,
                    title = "Напоминания и выходные",
                    text = "Уведомление перед первым уроком и свои выходные с любым текстом",
                )
                FeatureRow(
                    icon = Icons.Rounded.Palette,
                    title = "Свой фон и стекло",
                    text = "Темы, своё фото с блюром, прозрачный виджет прямо на обоях",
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
                    color = Color.White.copy(alpha = 0.55f),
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
                    color = Color.White.copy(alpha = 0.55f),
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
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(22.dp)),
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
            color = Color.White.copy(alpha = 0.58f),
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
                .background(palette.accent.copy(alpha = 0.16f)),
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
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            modifier = Modifier.weight(1f),
        )
    }
}
