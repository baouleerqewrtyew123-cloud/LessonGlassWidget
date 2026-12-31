package com.glassschool.widget.ui.theme

import android.graphics.BitmapFactory
import android.graphics.Typeface
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.semantics.Role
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

/**
 * Every theme pairs a bright accent with a dark `onAccent` ink color, so primary
 * buttons (accent fill) always keep a high contrast label. Secondary buttons use a
 * dark translucent fill with a white label. Contrast is checked in [contrastRatio].
 */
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
        onAccent = Color(0xFF1B0710),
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

/** WCAG 2.x relative luminance contrast ratio, used by unit tests for button palettes. */
fun contrastRatio(foreground: Color, background: Color): Float {
    val lighter = maxOf(luminance(foreground), luminance(background))
    val darker = minOf(luminance(foreground), luminance(background))
    return (lighter + 0.05f) / (darker + 0.05f)
}

private fun luminance(color: Color): Float {
    fun channel(value: Float): Float =
        if (value <= 0.03928f) value / 12.92f else Math.pow(((value + 0.055f) / 1.055f).toDouble(), 2.4).toFloat()
    return 0.2126f * channel(color.red) + 0.7152f * channel(color.green) + 0.0722f * channel(color.blue)
}

/** Crimson Glass is the product default, including on the very first welcome screen. */
val DefaultAppTheme: AppTheme = AppTheme.CRIMSON

val LocalGlassPalette = staticCompositionLocalOf { paletteFor(DefaultAppTheme) }
val LocalBackground = staticCompositionLocalOf { BackgroundSettings() }
val LocalGlassAlpha = staticCompositionLocalOf { 1f }

@Composable
fun GlassSchoolTheme(
    theme: AppTheme,
    appearance: AppearanceSettings = AppearanceSettings(),
    background: BackgroundSettings = BackgroundSettings(),
    content: @Composable () -> Unit,
) {
    val target = paletteFor(theme)
    val transition = updateTransition(targetState = target, label = "palette_transition")
    val paletteBackground by transition.animateColor(
        transitionSpec = { tween(420, easing = FastOutSlowInEasing) },
        label = "palette_background",
    ) { state -> state.background }
    val paletteSurfaceSolid by transition.animateColor(
        transitionSpec = { tween(420, easing = FastOutSlowInEasing) },
        label = "palette_surface",
    ) { state -> state.surfaceSolid }
    val paletteAccent by transition.animateColor(
        transitionSpec = { tween(420, easing = FastOutSlowInEasing) },
        label = "palette_accent",
    ) { state -> state.accent }
    val paletteAccentSecondary by transition.animateColor(
        transitionSpec = { tween(420, easing = FastOutSlowInEasing) },
        label = "palette_accent_secondary",
    ) { state -> state.accentSecondary }
    val paletteOnAccent by transition.animateColor(
        transitionSpec = { tween(420, easing = FastOutSlowInEasing) },
        label = "palette_on_accent",
    ) { state -> state.onAccent }
    val paletteGlassTop by transition.animateColor(
        transitionSpec = { tween(420, easing = FastOutSlowInEasing) },
        label = "palette_glass_top",
    ) { state -> state.glassTop }
    val paletteGlassBottom by transition.animateColor(
        transitionSpec = { tween(420, easing = FastOutSlowInEasing) },
        label = "palette_glass_bottom",
    ) { state -> state.glassBottom }
    val paletteGlassBorder by transition.animateColor(
        transitionSpec = { tween(420, easing = FastOutSlowInEasing) },
        label = "palette_glass_border",
    ) { state -> state.glassBorder }
    val paletteBlobPrimary by transition.animateColor(
        transitionSpec = { tween(420, easing = FastOutSlowInEasing) },
        label = "palette_blob_primary",
    ) { state -> state.blobPrimary }
    val paletteBlobSecondary by transition.animateColor(
        transitionSpec = { tween(420, easing = FastOutSlowInEasing) },
        label = "palette_blob_secondary",
    ) { state -> state.blobSecondary }
    val palette = GlassPalette(
        background = paletteBackground,
        surfaceSolid = paletteSurfaceSolid,
        accent = paletteAccent,
        accentSecondary = paletteAccentSecondary,
        onAccent = paletteOnAccent,
        glassTop = paletteGlassTop,
        glassBottom = paletteGlassBottom,
        glassBorder = paletteGlassBorder,
        blobPrimary = paletteBlobPrimary,
        blobSecondary = paletteBlobSecondary,
        minimal = target.minimal,
    )
    val colorScheme = darkColorScheme(
        primary = palette.accent,
        onPrimary = palette.onAccent,
        primaryContainer = palette.accent.copy(alpha = 0.20f),
        onPrimaryContainer = Color.White,
        secondary = palette.accentSecondary,
        onSecondary = palette.onAccent,
        secondaryContainer = palette.accent.copy(alpha = 0.16f),
        onSecondaryContainer = Color.White,
        tertiary = palette.accentSecondary,
        onTertiary = palette.onAccent,
        background = palette.background,
        onBackground = Color.White,
        surface = palette.surfaceSolid,
        onSurface = Color.White,
        surfaceVariant = palette.surfaceSolid,
        onSurfaceVariant = Color.White.copy(alpha = 0.72f),
        surfaceContainerLowest = palette.background,
        surfaceContainerLow = palette.surfaceSolid,
        surfaceContainer = palette.surfaceSolid,
        surfaceContainerHigh = palette.glassTop.copy(alpha = 1f),
        surfaceContainerHighest = palette.glassTop.copy(alpha = 1f),
        inverseSurface = Color(0xFFF1EEF0),
        inverseOnSurface = Color(0xFF17131A),
        inversePrimary = palette.background,
        outline = Color.White.copy(alpha = 0.24f),
        outlineVariant = Color.White.copy(alpha = 0.12f),
        error = Color(0xFFFF7A85),
        onError = Color(0xFF2A0509),
        scrim = Color.Black,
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
        // Never bake a white color into the global text style: Material components
        // (buttons, snackbars, chips...) rely on LocalContentColor for readable contrast.
        LocalTextStyle provides TextStyle(fontFamily = fontFamily),
        LocalContentColor provides Color.White,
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
    val infinite = rememberInfiniteTransition(label = "liquid_background")
    val phaseA by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "liquid_phase_a",
    )
    val phaseB by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(21000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "liquid_phase_b",
    )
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
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val driftX = (phaseA - 0.5f) * width * 0.18f
            val driftY = (phaseB - 0.5f) * height * 0.10f

            if (!palette.minimal) {
                val radiusOne = width * (0.95f + 0.08f * phaseB)
                val centerOne = Offset(width * 0.92f + driftX, height * 0.06f + driftY * 0.6f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.blobPrimary.copy(alpha = 0.40f + 0.10f * phaseB),
                            Color.Transparent,
                        ),
                        center = centerOne,
                        radius = radiusOne,
                    ),
                    radius = radiusOne,
                    center = centerOne,
                )

                val radiusTwo = width * (1.05f + 0.06f * phaseA)
                val centerTwo = Offset(-width * 0.12f - driftX * 0.8f, height * 0.72f - driftY)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.blobSecondary.copy(alpha = 0.26f + 0.08f * phaseA),
                            Color.Transparent,
                        ),
                        center = centerTwo,
                        radius = radiusTwo,
                    ),
                    radius = radiusTwo,
                    center = centerTwo,
                )

                val radiusThree = width * 0.8f
                val centerThree = Offset(width * 0.86f + driftX * 0.6f, height * 0.97f + driftY * 0.4f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.blobPrimary.copy(alpha = 0.12f + 0.08f * phaseA),
                            Color.Transparent,
                        ),
                        center = centerThree,
                        radius = radiusThree,
                    ),
                    radius = radiusThree,
                    center = centerThree,
                )

                val radiusFour = width * 0.62f
                val centerFour = Offset(width * 0.22f + driftX * 0.5f, height * 0.18f - driftY * 0.5f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.accent.copy(alpha = 0.10f + 0.07f * phaseB),
                            Color.Transparent,
                        ),
                        center = centerFour,
                        radius = radiusFour,
                    ),
                    radius = radiusFour,
                    center = centerFour,
                )
            }

            // Slow diagonal light sweep — keeps the glass alive even in Minimal.
            val sweep = width * 0.55f
            val sweepX = -sweep + (width + sweep * 2f) * phaseA
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.045f), Color.Transparent),
                    start = Offset(sweepX, 0f),
                    end = Offset(sweepX + sweep, height),
                ),
                topLeft = Offset(sweepX * 0.4f, 0f),
                size = Size(width, height),
            )

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.04f), Color.Transparent),
                    startY = 0f,
                    endY = height * 0.28f,
                ),
            )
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

    // Cards fade and glide in when composed (also when lazily scrolled into view).
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val appear by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing),
        label = "glass_card_appear",
    )

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = 800f,
        ),
        label = "glass_card_press",
    )

    var cardModifier = modifier
        .graphicsLayer {
            alpha = appear
            translationY = (1f - appear) * 18.dp.toPx()
            scaleX = pressScale
            scaleY = pressScale
        }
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
        cardModifier = cardModifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = palette.accent.copy(alpha = 0.35f)),
            role = Role.Button,
            onClick = onClick,
        )
    }
    Column(
        modifier = cardModifier.padding(contentPadding),
        content = content,
    )
}