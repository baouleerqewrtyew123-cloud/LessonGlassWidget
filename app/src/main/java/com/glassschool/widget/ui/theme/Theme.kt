package com.glassschool.widget.ui.theme

import android.graphics.BitmapFactory
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.glassschool.widget.data.AppBackgroundMode
import com.glassschool.widget.data.AppTheme
import com.glassschool.widget.data.AppearanceSettings
import com.glassschool.widget.data.BackgroundSettings
import com.glassschool.widget.data.FontPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Immutable
data class GlassPalette(
    val background: Color,
    val surfaceSolid: Color,
    val accent: Color,
    val accentSecondary: Color,
    val onAccent: Color,
    val glassTop: Color,
    val glassBottom: Color,
    val glassBorder: Color,
    val blobPrimary: Color,
    val blobSecondary: Color,
    val minimal: Boolean,
)

fun paletteFor(theme: AppTheme): GlassPalette = when (theme) {
    AppTheme.GRAPHITE -> GlassPalette(
        background = Color(0xFF08090D),
        surfaceSolid = Color(0xFF12141B),
        accent = Color(0xFFDCE8FF),
        accentSecondary = Color(0xFF8EA9DB),
        onAccent = Color(0xFF0A0C12),
        glassTop = Color(0xCC242835),
        glassBottom = Color(0xB312141B),
        glassBorder = Color(0x3DFFFFFF),
        blobPrimary = Color(0xFF4A6FB5),
        blobSecondary = Color(0xFF7A86A6),
        minimal = false,
    )

    AppTheme.CRIMSON -> GlassPalette(
        background = Color(0xFF0B0709),
        surfaceSolid = Color(0xFF1A0D13),
        accent = Color(0xFFFF5C7A),
        accentSecondary = Color(0xFFFFA07E),
        onAccent = Color(0xFFFFFFFF),
        glassTop = Color(0xCC351520),
        glassBottom = Color(0xB312080D),
        glassBorder = Color(0x45FF6B81),
        blobPrimary = Color(0xFFFF2D55),
        blobSecondary = Color(0xFF7A1E3A),
        minimal = false,
    )

    AppTheme.BLUE -> GlassPalette(
        background = Color(0xFF070B14),
        surfaceSolid = Color(0xFF0D1524),
        accent = Color(0xFF66B8FF),
        accentSecondary = Color(0xFF8FD0FF),
        onAccent = Color(0xFF06101C),
        glassTop = Color(0xCC132842),
        glassBottom = Color(0xB308101D),
        glassBorder = Color(0x3D66B8FF),
        blobPrimary = Color(0xFF2D7DFF),
        blobSecondary = Color(0xFF2A4FA0),
        minimal = false,
    )

    AppTheme.PURPLE -> GlassPalette(
        background = Color(0xFF0B0814),
        surfaceSolid = Color(0xFF150F24),
        accent = Color(0xFFC49BFF),
        accentSecondary = Color(0xFFE0B8FF),
        onAccent = Color(0xFF12081F),
        glassTop = Color(0xCC26173F),
        glassBottom = Color(0xB30D0818),
        glassBorder = Color(0x3DC49BFF),
        blobPrimary = Color(0xFF8B5CF6),
        blobSecondary = Color(0xFF5B2CA0),
        minimal = false,
    )

    AppTheme.GREEN -> GlassPalette(
        background = Color(0xFF06100B),
        surfaceSolid = Color(0xFF0D1A13),
        accent = Color(0xFF6EF0AE),
        accentSecondary = Color(0xFFA7F3D0),
        onAccent = Color(0xFF04140C),
        glassTop = Color(0xCC102B1E),
        glassBottom = Color(0xB307120C),
        glassBorder = Color(0x3D6EF0AE),
        blobPrimary = Color(0xFF10B981),
        blobSecondary = Color(0xFF1F6A4A),
        minimal = false,
    )

    AppTheme.ORANGE -> GlassPalette(
        background = Color(0xFF110A05),
        surfaceSolid = Color(0xFF1D110A),
        accent = Color(0xFFFFAE6B),
        accentSecondary = Color(0xFFFFC89A),
        onAccent = Color(0xFF1F0E04),
        glassTop = Color(0xCC351A0C),
        glassBottom = Color(0xB3140A05),
        glassBorder = Color(0x3DFFAE6B),
        blobPrimary = Color(0xFFFF7A1A),
        blobSecondary = Color(0xFF9A4A1A),
        minimal = false,
    )

    AppTheme.YELLOW -> GlassPalette(
        background = Color(0xFF100E05),
        surfaceSolid = Color(0xFF1B170A),
        accent = Color(0xFFFFE066),
        accentSecondary = Color(0xFFFFF0A8),
        onAccent = Color(0xFF1C1705),
        glassTop = Color(0xCC302810),
        glassBottom = Color(0xB3131006),
        glassBorder = Color(0x3DFFE066),
        blobPrimary = Color(0xFFF5C518),
        blobSecondary = Color(0xFF8A7318),
        minimal = false,
    )

    AppTheme.TEAL -> GlassPalette(
        background = Color(0xFF051012),
        surfaceSolid = Color(0xFF0A1B1E),
        accent = Color(0xFF5EEAD4),
        accentSecondary = Color(0xFF99F6E4),
        onAccent = Color(0xFF041618),
        glassTop = Color(0xCC0E2C30),
        glassBottom = Color(0xB3061315),
        glassBorder = Color(0x3D5EEAD4),
        blobPrimary = Color(0xFF14B8A6),
        blobSecondary = Color(0xFF1A6B7A),
        minimal = false,
    )

    AppTheme.PINK -> GlassPalette(
        background = Color(0xFF110810),
        surfaceSolid = Color(0xFF1E0F1C),
        accent = Color(0xFFFF8FD0),
        accentSecondary = Color(0xFFFFB8DF),
        onAccent = Color(0xFF1F0816),
        glassTop = Color(0xCC341330),
        glassBottom = Color(0xB3140912),
        glassBorder = Color(0x3DFF8FD0),
        blobPrimary = Color(0xFFFF4FA3),
        blobSecondary = Color(0xFF8A2A64),
        minimal = false,
    )

    AppTheme.MINIMAL -> GlassPalette(
        background = Color(0xFF0A0A0B),
        surfaceSolid = Color(0xFF151517),
        accent = Color(0xFFF2F2F2),
        accentSecondary = Color(0xFFA8A8A8),
        onAccent = Color(0xFF0A0A0B),
        glassTop = Color(0xFF141416),
        glassBottom = Color(0xFF101012),
        glassBorder = Color(0x2EFFFFFF),
        blobPrimary = Color.Transparent,
        blobSecondary = Color.Transparent,
        minimal = true,
    )
}

val LocalGlassPalette = staticCompositionLocalOf { paletteFor(AppTheme.GRAPHITE) }
val LocalBackground = staticCompositionLocalOf { BackgroundSettings() }
val LocalGlassAlpha = staticCompositionLocalOf { 1f }

@Composable
fun GlassSchoolTheme(
    theme: AppTheme,
    appearance: AppearanceSettings = AppearanceSettings(),
    background: BackgroundSettings = BackgroundSettings(),
    content: @Composable () -> Unit,
) {
    val palette = paletteFor(theme)
    val colorScheme = darkColorScheme(
        primary = palette.accent,
        onPrimary = palette.onAccent,
        primaryContainer = palette.accent.copy(alpha = 0.18f),
        onPrimaryContainer = Color.White,
        secondary = palette.accentSecondary,
        onSecondary = palette.onAccent,
        background = palette.background,
        onBackground = Color.White,
        surface = palette.surfaceSolid,
        onSurface = Color.White,
        surfaceVariant = palette.surfaceSolid,
        onSurfaceVariant = Color.White.copy(alpha = 0.65f),
        outline = Color.White.copy(alpha = 0.2f),
        error = Color(0xFFFF7A7A),
        onError = Color(0xFF240505),
    )
    val fontFamily = remember(
        appearance.customFontPath,
        appearance.fontRevision,
        appearance.fontPreset,
    ) {
        customFontFamily(appearance) ?: presetFontFamily(appearance.fontPreset)
    }
    val typography = remember(fontFamily) { Typography().withFontFamily(fontFamily) }
    val density = LocalDensity.current
    val scaledDensity = Density(
        density = density.density,
        fontScale = density.fontScale * appearance.fontScale,
    )

    CompositionLocalProvider(
        LocalGlassPalette provides palette,
        LocalBackground provides background,
        LocalGlassAlpha provides background.glassOpacity,
        LocalDensity provides scaledDensity,
        LocalTextStyle provides TextStyle(fontFamily = fontFamily, color = Color.White),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}

private fun customFontFamily(appearance: AppearanceSettings): FontFamily? {
    if (appearance.customFontPath.isBlank()) return null
    val file = File(appearance.customFontPath)
    if (!file.exists()) return null
    return runCatching {
        FontFamily(Typeface.createFromFile(file))
    }.getOrNull()
}

private fun presetFontFamily(preset: FontPreset): FontFamily = when (preset) {
    FontPreset.SYSTEM -> FontFamily.SansSerif
    FontPreset.SERIF -> FontFamily.Serif
    FontPreset.MONOSPACE -> FontFamily.Monospace
    FontPreset.CONDENSED -> FontFamily(
        Typeface.create("sans-serif-condensed", Typeface.NORMAL),
    )
}

private fun Typography.withFontFamily(family: FontFamily): Typography = copy(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family),
)

@Composable
fun LiquidBackground(modifier: Modifier = Modifier) {
    val palette = LocalGlassPalette.current
    val settings = LocalBackground.current
    val image by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = settings.appMode,
        key2 = settings.imagePath,
    ) {
        value = withContext(Dispatchers.IO) {
            if (settings.appMode == AppBackgroundMode.IMAGE && settings.imagePath.isNotBlank()) {
                val file = File(settings.imagePath)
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
    Box(modifier = modifier.fillMaxSize().background(palette.background)) {
        val photo = image
        if (photo != null) {
            Image(
                bitmap = photo,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.06f
                        scaleY = 1.06f
                    }
                    .blur(settings.blur.dp),
            )
            if (settings.dim > 0f) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = settings.dim)))
            }
        }
        if (!palette.minimal) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                val radiusOne = width * 0.95f
                val centerOne = Offset(width * 0.92f, height * 0.06f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.blobPrimary.copy(alpha = 0.42f),
                            Color.Transparent,
                        ),
                        center = centerOne,
                        radius = radiusOne,
                    ),
                    radius = radiusOne,
                    center = centerOne,
                )

                val radiusTwo = width * 1.05f
                val centerTwo = Offset(-width * 0.12f, height * 0.72f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.blobSecondary.copy(alpha = 0.28f),
                            Color.Transparent,
                        ),
                        center = centerTwo,
                        radius = radiusTwo,
                    ),
                    radius = radiusTwo,
                    center = centerTwo,
                )

                val radiusThree = width * 0.8f
                val centerThree = Offset(width * 0.86f, height * 0.97f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.blobPrimary.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                        center = centerThree,
                        radius = radiusThree,
                    ),
                    radius = radiusThree,
                    center = centerThree,
                )

                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.035f), Color.Transparent),
                        startY = 0f,
                        endY = height * 0.28f,
                    ),
                )
            }
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(28.dp),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalGlassPalette.current
    val glassAlpha = LocalGlassAlpha.current
    val glassTop = palette.glassTop.copy(alpha = palette.glassTop.alpha * glassAlpha)
    val glassBottom = palette.glassBottom.copy(alpha = palette.glassBottom.alpha * glassAlpha)
    val fill = if (palette.minimal) {
        Modifier.background(glassTop)
    } else {
        Modifier.background(
            Brush.verticalGradient(listOf(glassTop, glassBottom)),
        )
    }
    var cardModifier = modifier
        .clip(shape)
        .then(fill)
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (palette.minimal) 0.18f else 0.36f),
                    palette.glassBorder.copy(alpha = 0.45f),
                ),
            ),
            shape = shape,
        )
    if (onClick != null) {
        cardModifier = cardModifier.clickable(onClick = onClick)
    }
    Column(
        modifier = cardModifier.padding(contentPadding),
        content = content,
    )
}
