package com.glassschool.widget

import androidx.compose.ui.graphics.Color
import com.glassschool.widget.data.AppTheme
import com.glassschool.widget.data.StyleMode
import com.glassschool.widget.ui.theme.buildGlassColors
import com.glassschool.widget.ui.theme.contrastRatio
import com.glassschool.widget.ui.theme.paletteFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the GlassAlarm-style token sets:
 *  - Liquid Glass is dark glass that borrows the theme accent;
 *  - Frosted Glass is a light milky style with readable text and accents;
 *  - Default is the classic opaque dark look.
 */
class GlassStyleTest {

    @Test
    fun liquidGlassIsDarkAndUsesThemeAccent() {
        AppTheme.entries.forEach { theme ->
            val palette = paletteFor(theme)
            val colors = buildGlassColors(StyleMode.LIQUID_GLASS, theme)
            assertTrue("$theme: liquid must be glass", colors.isGlass)
            assertFalse("$theme: liquid must not be frosted", colors.isFrosted)
            assertFalse("$theme: liquid must be dark", colors.isLight)
            assertEquals(palette.accent, colors.accent)
            assertEquals(palette.accentSecondary, colors.accentSecondary)
            assertEquals(palette.onAccent, colors.onAccent)
            val text = contrastRatio(colors.textPrimary, colors.bgTop)
            assertTrue("$theme: liquid text contrast is only %.2f:1".format(text), text >= 7f)
        }
    }

    @Test
    fun frostedGlassIsLightAndKeepsTextReadable() {
        AppTheme.entries.forEach { theme ->
            val colors = buildGlassColors(StyleMode.FROSTED_GLASS, theme)
            assertTrue("$theme: frosted must be glass", colors.isGlass)
            assertTrue("$theme: frosted must be light", colors.isFrosted)
            assertTrue("$theme: frosted must be light", colors.isLight)
            val text = contrastRatio(colors.textPrimary, colors.bgTop)
            assertTrue("$theme: frosted text contrast is only %.2f:1".format(text), text >= 7f)
            val accent = contrastRatio(colors.accent, Color.White)
            assertTrue("$theme: frosted accent on white is only %.2f:1".format(accent), accent >= 3f)
        }
    }

    @Test
    fun defaultStyleIsOpaqueDark() {
        AppTheme.entries.forEach { theme ->
            val colors = buildGlassColors(StyleMode.DEFAULT, theme)
            assertFalse("$theme: default must not be glass", colors.isGlass)
            assertFalse("$theme: default must be dark", colors.isLight)
            val text = contrastRatio(colors.textPrimary, colors.bgTop)
            assertTrue("$theme: default text contrast is only %.2f:1".format(text), text >= 7f)
        }
    }

    @Test
    fun styleModeParsingFallsBackToLiquidGlass() {
        assertEquals(StyleMode.LIQUID_GLASS, StyleMode.fromName(null))
        assertEquals(StyleMode.LIQUID_GLASS, StyleMode.fromName("unknown"))
        assertEquals(StyleMode.FROSTED_GLASS, StyleMode.fromName("FROSTED_GLASS"))
        assertEquals(StyleMode.DEFAULT, StyleMode.fromName("DEFAULT"))
    }
}
