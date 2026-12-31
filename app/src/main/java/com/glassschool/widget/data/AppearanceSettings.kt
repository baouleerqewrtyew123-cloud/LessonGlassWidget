package com.glassschool.widget.data

enum class TimeFormat(val title: String, val sample: String) {
    H24("24 часа", "13:45"),
    H12("12 часов", "1:45 PM");

    companion object {
        fun fromName(raw: String?): TimeFormat =
            entries.firstOrNull { it.name == raw } ?: H24
    }
}

/**
 * Visual style of the app, mirroring GlassAlarm:
 *  - DEFAULT       — deep dark surfaces, classic alarm-app look.
 *  - LIQUID_GLASS  — dark translucent glass with luminous colour orbs and hairline specular rims.
 *  - FROSTED_GLASS — light milky frosted panels over a soft pastel backdrop.
 */
enum class StyleMode(val title: String) {
    DEFAULT("По умолчанию"),
    LIQUID_GLASS("Liquid Glass"),
    FROSTED_GLASS("Frosted Glass");

    companion object {
        fun fromName(raw: String?): StyleMode =
            entries.firstOrNull { it.name == raw } ?: LIQUID_GLASS
    }
}

enum class FontPreset(val title: String) {
    SYSTEM("Системный"),
    SERIF("С засечками"),
    MONOSPACE("Моно"),
    CONDENSED("Узкий"),
}

data class AppearanceSettings(
    val style: StyleMode = StyleMode.LIQUID_GLASS,
    val fontScale: Float = 1f,
    val timeFormat: TimeFormat = TimeFormat.H24,
    val fontPreset: FontPreset = FontPreset.SYSTEM,
    val customFontName: String = "",
    val customFontPath: String = "",
    val fontRevision: Long = 0L,
) {
    val hasCustomFont: Boolean get() = customFontPath.isNotBlank()

    fun normalized(): AppearanceSettings =
        copy(fontScale = fontScale.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE))

    companion object {
        const val MIN_FONT_SCALE = 0.8f
        const val MAX_FONT_SCALE = 1.4f
    }
}
