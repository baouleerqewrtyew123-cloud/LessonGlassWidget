package com.glassschool.widget.ui.theme

import android.graphics.Typeface
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.glassschool.widget.data.AppTheme
import com.glassschool.widget.data.AppearanceSettings
import com.glassschool.widget.data.BackgroundSettings
import com.glassschool.widget.data.FontPreset
import com.glassschool.widget.data.StyleMode
import java.io.File

/**
 * Design tokens for all three looks (ported from GlassAlarm 2.4):
 *  - DEFAULT       – deep dark surfaces, classic.
 *  - LIQUID_GLASS  – dark translucent glass with luminous colour orbs and hairline specular rims.
 *  - FROSTED_GLASS – light milky frosted panels over a soft pastel backdrop.
 */
@Immutable
data class GlassColors(
    val isGlass: Boolean,
    val isFrosted: Boolean,
    val isLight: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val cardBorderStrong: Color,
    val cardBorder: Color,
    val cardBorderSoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentSecondary: Color,
    val glowA: Color,
    val glowB: Color,
    val glowC: Color,
    val onAccent: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val fieldBg: Color,
    val fieldBorder: Color,
    val divider: Color,
    val success: Color,
    val danger: Color,
    val navBackground: Color,
    val navSelected: Color,
    /** Opaque-ish container for bottom sheets. */
    val sheet: Color,
    /** Opaque-ish container for dialogs and popup menus. */
    val dialog: Color,
    /** Scrim colour laid over the user background image. */
    val scrim: Color,
    /** Highlight colour for hairlines and specular edges. */
    val specular: Color,
    /** Colour used for soft elevation shadows. */
    val shadow: Color,
)

val LocalGlassColors = staticCompositionLocalOf<GlassColors> {
    error("GlassSchoolTheme missing")
}
val LocalStyleMode = staticCompositionLocalOf<StyleMode> { StyleMode.LIQUID_GLASS }
val LocalAccentTheme = staticCompositionLocalOf<AppTheme> { AppTheme.CRIMSON }
val LocalBackground = staticCompositionLocalOf { BackgroundSettings() }
val LocalGlassAlpha = staticCompositionLocalOf { 1f }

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
    /** Deeper, saturated accents used by the light Frosted Glass style. */
    val lightAccent: Color,
    val lightAccentSecondary: Color,
    val lightGlow: Color,
)

/**
 * Every theme pairs a bright accent with a dark `onAccent` ink color, so primary
 * buttons (accent fill) always keep a high contrast label. The light variants are
 * used by Frosted Glass where the backdrop is milky white. Contrast is checked
 * in [contrastRatio] by `ThemeContrastTest`.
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
        lightAccent = Color(0xFF4F5BD5),
        lightAccentSecondary = Color(0xFF3B82F6),
        lightGlow = Color(0xFF6366F1),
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
        lightAccent = Color(0xFFE11D48),
        lightAccentSecondary = Color(0xFFFB7185),
        lightGlow = Color(0xFFF43F5E),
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
        lightAccent = Color(0xFF2563EB),
        lightAccentSecondary = Color(0xFF0EA5E9),
        lightGlow = Color(0xFF3B82F6),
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
        lightAccent = Color(0xFF7C3AED),
        lightAccentSecondary = Color(0xFFA855F7),
        lightGlow = Color(0xFF8B5CF6),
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
        lightAccent = Color(0xFF059669),
        lightAccentSecondary = Color(0xFF10B981),
        lightGlow = Color(0xFF10B981),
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
        lightAccent = Color(0xFFEA580C),
        lightAccentSecondary = Color(0xFFF97316),
        lightGlow = Color(0xFFFB923C),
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
        lightAccent = Color(0xFFD97706),
        lightAccentSecondary = Color(0xFFEAB308),
        lightGlow = Color(0xFFF59E0B),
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
        lightAccent = Color(0xFF0D9488),
        lightAccentSecondary = Color(0xFF14B8A6),
        lightGlow = Color(0xFF14B8A6),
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
        lightAccent = Color(0xFFDB2777),
        lightAccentSecondary = Color(0xFFEC4899),
        lightGlow = Color(0xFFF472B6),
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
        lightAccent = Color(0xFF4B5563),
        lightAccentSecondary = Color(0xFF6B7280),
        lightGlow = Color(0xFF9CA3AF),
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

/** Accent pair preview for theme swatches, adapted to the active style. */
fun palettePreview(theme: AppTheme, style: StyleMode = StyleMode.LIQUID_GLASS): Pair<Color, Color> {
    val p = paletteFor(theme)
    return if (style == StyleMode.FROSTED_GLASS) {
        p.lightAccent to p.lightAccentSecondary
    } else {
        p.accent to p.accentSecondary
    }
}

fun styleDescription(style: StyleMode): String = when (style) {
    StyleMode.DEFAULT ->
        "Глубокий тёмный фон, чёткий контраст и акцентный цвет — классический вид без стекла."
    StyleMode.LIQUID_GLASS ->
        "Тонкие полупрозрачные стеклянные карточки с волосяной кромкой, светящиеся цветные сферы и мягкие блики."
    StyleMode.FROSTED_GLASS ->
        "Молочные матовые панели на мягком светлом фоне, воздушная глубина и деликатные акценты."
}

fun buildGlassColors(
    style: StyleMode,
    palette: AppTheme,
    glassDepth: Float = 0.5f,
): GlassColors = buildGlassColors(style, paletteFor(palette), glassDepth)

/**
 * Builds the full token set. [glassDepth] 0 -> 0.55x density, 0.5 -> 1x, 1 -> 1.45x
 * and only affects the Liquid / Frosted glass fills.
 */
fun buildGlassColors(
    style: StyleMode,
    p: GlassPalette,
    glassDepth: Float = 0.5f,
): GlassColors {
    val depth = 0.55f + glassDepth.coerceIn(0f, 1f) * 0.9f
    return when (style) {
        StyleMode.LIQUID_GLASS -> GlassColors(
            isGlass = true,
            isFrosted = false,
            isLight = false,
            bgTop = p.background,
            bgBottom = lerp(p.background, Color.Black, 0.45f),
            cardTop = Color(0xFFB9CAFF).copy(alpha = 0.105f * depth),
            cardBottom = Color(0xFF9FB4FF).copy(alpha = 0.038f * depth),
            cardBorderStrong = Color.White.copy(alpha = 0.34f),
            cardBorder = Color.White.copy(alpha = 0.13f),
            cardBorderSoft = Color.White.copy(alpha = 0.035f),
            textPrimary = Color(0xFFF8FAFF),
            textSecondary = Color(0xFFC6D0E8),
            textTertiary = Color(0xFF8D99B8),
            accent = p.accent,
            accentSecondary = p.accentSecondary,
            glowA = p.blobPrimary,
            glowB = p.blobSecondary,
            glowC = p.accent,
            onAccent = p.onAccent,
            surface = Color.White.copy(alpha = 0.065f * depth),
            surfaceHigh = Color.White.copy(alpha = 0.11f * depth),
            fieldBg = Color.White.copy(alpha = 0.055f * depth),
            fieldBorder = Color.White.copy(alpha = 0.13f),
            divider = Color.White.copy(alpha = 0.07f),
            success = Color(0xFF34D399),
            danger = Color(0xFFFF5D7A),
            navBackground = lerp(Color(0xFF05060C), p.background, 0.5f).copy(alpha = 0.64f),
            navSelected = Color.White.copy(alpha = 0.12f),
            sheet = p.surfaceSolid,
            dialog = lerp(p.surfaceSolid, p.background, 0.25f),
            scrim = Color.Black,
            specular = Color.White,
            shadow = Color.Black,
        )
        StyleMode.FROSTED_GLASS -> GlassColors(
            isGlass = true,
            isFrosted = true,
            isLight = true,
            bgTop = Color(0xFFF3F6FD),
            bgBottom = Color(0xFFDCE4F4),
            cardTop = Color.White.copy(alpha = (0.68f * depth).coerceAtMost(0.94f)),
            cardBottom = Color.White.copy(alpha = (0.36f * depth).coerceAtMost(0.82f)),
            cardBorderStrong = Color.White.copy(alpha = 0.98f),
            cardBorder = Color.White.copy(alpha = 0.72f),
            cardBorderSoft = Color.White.copy(alpha = 0.28f),
            textPrimary = Color(0xFF0F1320),
            textSecondary = Color(0xFF4B556B),
            textTertiary = Color(0xFF8792A8),
            accent = p.lightAccent,
            accentSecondary = p.lightAccentSecondary,
            glowA = p.lightGlow,
            glowB = p.lightAccentSecondary,
            glowC = p.accent,
            onAccent = Color.White,
            surface = Color.White.copy(alpha = (0.50f * depth).coerceAtMost(0.85f)),
            surfaceHigh = Color.White.copy(alpha = (0.72f * depth).coerceAtMost(0.95f)),
            fieldBg = Color.White.copy(alpha = (0.56f * depth).coerceAtMost(0.9f)),
            fieldBorder = Color.White.copy(alpha = 0.90f),
            divider = Color(0xFF0F1320).copy(alpha = 0.08f),
            success = Color(0xFF059669),
            danger = Color(0xFFE11D48),
            navBackground = Color.White.copy(alpha = (0.62f * depth).coerceAtMost(0.9f)),
            navSelected = Color.White.copy(alpha = 0.88f),
            sheet = Color(0xFFF6F8FD),
            dialog = Color(0xFFF8FAFF),
            scrim = Color(0xFFE7EDF9),
            specular = Color.White,
            shadow = Color(0xFF1B2A4A),
        )
        StyleMode.DEFAULT -> GlassColors(
            isGlass = false,
            isFrosted = false,
            isLight = false,
            bgTop = Color(0xFF08080D),
            bgBottom = Color(0xFF050508),
            cardTop = Color(0xFF15151B),
            cardBottom = Color(0xFF101015),
            cardBorderStrong = Color.White.copy(alpha = 0.13f),
            cardBorder = Color.White.copy(alpha = 0.055f),
            cardBorderSoft = Color.White.copy(alpha = 0.02f),
            textPrimary = Color(0xFFF5F5F7),
            textSecondary = Color(0xFFA2A2AE),
            textTertiary = Color(0xFF6B6B76),
            accent = p.accent,
            accentSecondary = p.accentSecondary,
            glowA = p.blobPrimary,
            glowB = p.blobSecondary,
            glowC = p.accent,
            onAccent = p.onAccent,
            surface = Color(0xFF1A1A21),
            surfaceHigh = Color(0xFF23232C),
            fieldBg = Color(0xFF17171D),
            fieldBorder = Color.White.copy(alpha = 0.09f),
            divider = Color.White.copy(alpha = 0.06f),
            success = Color(0xFF34D399),
            danger = Color(0xFFFF4D6D),
            navBackground = Color(0xFF0C0C11),
            navSelected = Color.White.copy(alpha = 0.09f),
            sheet = Color(0xFF111116),
            dialog = Color(0xFF17171D),
            scrim = Color.Black,
            specular = Color.White,
            shadow = Color.Black,
        )
    }
}

/** Thin, airy 2026 typography: light display weights and tighter tracking on big numerals. */
private fun scaledTypography(base: Typography, family: FontFamily): Typography = base.copy(
    displayLarge = base.displayLarge.copy(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 46.sp, lineHeight = 50.sp, letterSpacing = (-1.4).sp),
    displayMedium = base.displayMedium.copy(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-1.2).sp),
    displaySmall = base.displaySmall.copy(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 33.sp, lineHeight = 38.sp, letterSpacing = (-0.8).sp),
    headlineLarge = base.headlineLarge.copy(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 33.sp, letterSpacing = (-0.4).sp),
    headlineMedium = base.headlineMedium.copy(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 29.sp, letterSpacing = (-0.3).sp),
    headlineSmall = base.headlineSmall.copy(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 25.sp),
    titleLarge = base.titleLarge.copy(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 19.sp, lineHeight = 24.sp),
    titleMedium = base.titleMedium.copy(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 21.sp),
    titleSmall = base.titleSmall.copy(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 19.sp),
    bodyLarge = base.bodyLarge.copy(fontFamily = family, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = base.bodyMedium.copy(fontFamily = family, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = base.bodySmall.copy(fontFamily = family, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = base.labelLarge.copy(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 19.sp),
    labelMedium = base.labelMedium.copy(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = base.labelSmall.copy(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 10.sp, lineHeight = 13.sp),
)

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

@Composable
private fun animateGlassColors(target: GlassColors): GlassColors {
    val t = updateTransition(targetState = target, label = "glass_colors")
    val spec = tween<Color>(durationMillis = 420, easing = FastOutSlowInEasing)
    val bgTop by t.animateColor(transitionSpec = { spec }, label = "bgTop") { it.bgTop }
    val bgBottom by t.animateColor(transitionSpec = { spec }, label = "bgBottom") { it.bgBottom }
    val cardTop by t.animateColor(transitionSpec = { spec }, label = "cardTop") { it.cardTop }
    val cardBottom by t.animateColor(transitionSpec = { spec }, label = "cardBottom") { it.cardBottom }
    val cardBorderStrong by t.animateColor(transitionSpec = { spec }, label = "cardBorderStrong") { it.cardBorderStrong }
    val cardBorder by t.animateColor(transitionSpec = { spec }, label = "cardBorder") { it.cardBorder }
    val cardBorderSoft by t.animateColor(transitionSpec = { spec }, label = "cardBorderSoft") { it.cardBorderSoft }
    val textPrimary by t.animateColor(transitionSpec = { spec }, label = "textPrimary") { it.textPrimary }
    val textSecondary by t.animateColor(transitionSpec = { spec }, label = "textSecondary") { it.textSecondary }
    val textTertiary by t.animateColor(transitionSpec = { spec }, label = "textTertiary") { it.textTertiary }
    val accent by t.animateColor(transitionSpec = { spec }, label = "accent") { it.accent }
    val accentSecondary by t.animateColor(transitionSpec = { spec }, label = "accentSecondary") { it.accentSecondary }
    val glowA by t.animateColor(transitionSpec = { spec }, label = "glowA") { it.glowA }
    val glowB by t.animateColor(transitionSpec = { spec }, label = "glowB") { it.glowB }
    val glowC by t.animateColor(transitionSpec = { spec }, label = "glowC") { it.glowC }
    val onAccent by t.animateColor(transitionSpec = { spec }, label = "onAccent") { it.onAccent }
    val surface by t.animateColor(transitionSpec = { spec }, label = "surface") { it.surface }
    val surfaceHigh by t.animateColor(transitionSpec = { spec }, label = "surfaceHigh") { it.surfaceHigh }
    val fieldBg by t.animateColor(transitionSpec = { spec }, label = "fieldBg") { it.fieldBg }
    val fieldBorder by t.animateColor(transitionSpec = { spec }, label = "fieldBorder") { it.fieldBorder }
    val divider by t.animateColor(transitionSpec = { spec }, label = "divider") { it.divider }
    val success by t.animateColor(transitionSpec = { spec }, label = "success") { it.success }
    val danger by t.animateColor(transitionSpec = { spec }, label = "danger") { it.danger }
    val navBackground by t.animateColor(transitionSpec = { spec }, label = "navBackground") { it.navBackground }
    val navSelected by t.animateColor(transitionSpec = { spec }, label = "navSelected") { it.navSelected }
    val sheet by t.animateColor(transitionSpec = { spec }, label = "sheet") { it.sheet }
    val dialog by t.animateColor(transitionSpec = { spec }, label = "dialog") { it.dialog }
    val scrim by t.animateColor(transitionSpec = { spec }, label = "scrim") { it.scrim }
    val specular by t.animateColor(transitionSpec = { spec }, label = "specular") { it.specular }
    val shadow by t.animateColor(transitionSpec = { spec }, label = "shadow") { it.shadow }
    return GlassColors(
        isGlass = target.isGlass,
        isFrosted = target.isFrosted,
        isLight = target.isLight,
        bgTop = bgTop,
        bgBottom = bgBottom,
        cardTop = cardTop,
        cardBottom = cardBottom,
        cardBorderStrong = cardBorderStrong,
        cardBorder = cardBorder,
        cardBorderSoft = cardBorderSoft,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        textTertiary = textTertiary,
        accent = accent,
        accentSecondary = accentSecondary,
        glowA = glowA,
        glowB = glowB,
        glowC = glowC,
        onAccent = onAccent,
        surface = surface,
        surfaceHigh = surfaceHigh,
        fieldBg = fieldBg,
        fieldBorder = fieldBorder,
        divider = divider,
        success = success,
        danger = danger,
        navBackground = navBackground,
        navSelected = navSelected,
        sheet = sheet,
        dialog = dialog,
        scrim = scrim,
        specular = specular,
        shadow = shadow,
    )
}

@Composable
fun GlassSchoolTheme(
    theme: AppTheme,
    appearance: AppearanceSettings = AppearanceSettings(),
    background: BackgroundSettings = BackgroundSettings(),
    content: @Composable () -> Unit,
) {
    val targetColors = remember(theme, appearance.style) {
        buildGlassColors(appearance.style, paletteFor(theme))
    }
    val colors = animateGlassColors(targetColors)
    val colorScheme = remember(colors) {
        if (colors.isLight) {
            lightColorScheme(
                primary = colors.accent,
                onPrimary = colors.onAccent,
                primaryContainer = colors.accent.copy(alpha = 0.16f),
                onPrimaryContainer = colors.textPrimary,
                secondary = colors.accentSecondary,
                onSecondary = colors.onAccent,
                background = colors.bgTop,
                onBackground = colors.textPrimary,
                surface = colors.sheet,
                onSurface = colors.textPrimary,
                surfaceVariant = colors.surfaceHigh,
                onSurfaceVariant = colors.textSecondary,
                outline = colors.cardBorder,
                outlineVariant = colors.divider,
                error = colors.danger,
                onError = Color.White,
            )
        } else {
            darkColorScheme(
                primary = colors.accent,
                onPrimary = colors.onAccent,
                primaryContainer = colors.accent.copy(alpha = 0.18f),
                onPrimaryContainer = colors.textPrimary,
                secondary = colors.accentSecondary,
                onSecondary = colors.onAccent,
                background = colors.bgTop,
                onBackground = colors.textPrimary,
                surface = colors.sheet,
                onSurface = colors.textPrimary,
                surfaceVariant = colors.surfaceHigh,
                onSurfaceVariant = colors.textSecondary,
                outline = colors.cardBorder,
                outlineVariant = colors.divider,
                error = colors.danger,
                onError = Color.White,
            )
        }
    }
    val fontFamily = remember(
        appearance.customFontPath,
        appearance.fontRevision,
        appearance.fontPreset,
    ) {
        customFontFamily(appearance) ?: presetFontFamily(appearance.fontPreset)
    }
    val typography = remember(fontFamily) { scaledTypography(Typography(), fontFamily) }
    val density = LocalDensity.current
    val scaledDensity = Density(
        density = density.density,
        fontScale = density.fontScale * appearance.fontScale,
    )

    CompositionLocalProvider(
        LocalGlassColors provides colors,
        LocalStyleMode provides appearance.style,
        LocalAccentTheme provides theme,
        LocalBackground provides background,
        LocalGlassAlpha provides background.glassOpacity.coerceIn(0.35f, 1f),
        LocalDensity provides scaledDensity,
        LocalTextStyle provides TextStyle(fontFamily = fontFamily),
        LocalContentColor provides colors.textPrimary,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}
