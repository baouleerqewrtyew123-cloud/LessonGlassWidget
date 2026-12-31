package com.glassschool.widget

import androidx.compose.ui.graphics.Color
import com.glassschool.widget.data.AppTheme
import com.glassschool.widget.ui.theme.DefaultAppTheme
import com.glassschool.widget.ui.theme.contrastRatio
import com.glassschool.widget.ui.theme.paletteFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the button contrast bug: bright accent buttons must use dark ink, while
 * secondary buttons (dark translucent glass) keep a white label readable.
 */
class ThemeContrastTest {

    @Test
    fun primaryButtonAccentKeepsReadableContrastInEveryTheme() {
        AppTheme.entries.forEach { theme ->
            val palette = paletteFor(theme)
            val onAccentVsAccent = contrastRatio(palette.onAccent, palette.accent)
            val onAccentVsAccentSecondary = contrastRatio(palette.onAccent, palette.accentSecondary)
            assertTrue(
                "$theme: onAccent on accent is only %.2f:1".format(onAccentVsAccent),
                onAccentVsAccent >= 4.5f,
            )
            assertTrue(
                "$theme: onAccent on accentSecondary is only %.2f:1".format(onAccentVsAccentSecondary),
                onAccentVsAccentSecondary >= 4.5f,
            )
        }
    }

    @Test
    fun secondaryButtonWhiteLabelIsReadableOnDarkGlass() {
        AppTheme.entries.forEach { theme ->
            val palette = paletteFor(theme)
            val onBackground = contrastRatio(Color.White, palette.background)
            val onSurface = contrastRatio(Color.White, palette.surfaceSolid)
            assertTrue(
                "$theme: white label on background is only %.2f:1".format(onBackground),
                onBackground >= 4.5f,
            )
            assertTrue(
                "$theme: white label on surface is only %.2f:1".format(onSurface),
                onSurface >= 4.5f,
            )
        }
    }

    @Test
    fun accentTextIsReadableOnDarkBackgrounds() {
        AppTheme.entries.forEach { theme ->
            val palette = paletteFor(theme)
            val onBackground = contrastRatio(palette.accent, palette.background)
            assertTrue(
                "$theme: accent label on background is only %.2f:1".format(onBackground),
                onBackground >= 4.5f,
            )
        }
    }

    @Test
    fun defaultThemeIsCrimsonGlass() {
        assertEquals(AppTheme.CRIMSON, DefaultAppTheme)
        assertEquals("Crimson Glass", DefaultAppTheme.title)
        // Crimson Glass must also be the first palette fallback for the theme locals.
        assertEquals(Color(0xFFFF5C7A), paletteFor(DefaultAppTheme).accent)
        assertEquals(Color(0xFF1B0710), paletteFor(DefaultAppTheme).onAccent)
    }
}