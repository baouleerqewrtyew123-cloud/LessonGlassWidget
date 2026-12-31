package com.glassschool.widget.data

import org.json.JSONObject

enum class AppBackgroundMode(val title: String) {
    THEME("Тема"),
    IMAGE("Своё фото"),
}

enum class WidgetBackgroundMode(val title: String) {
    THEME("Тема"),
    CLEAR("Прозрачный"),
    IMAGE("Своё фото"),
}

data class BackgroundSettings(
    val appMode: AppBackgroundMode = AppBackgroundMode.THEME,
    val imagePath: String = "",
    val blur: Float = 12f,
    val dim: Float = 0.32f,
    val glassOpacity: Float = 1f,
    val widgetMode: WidgetBackgroundMode = WidgetBackgroundMode.THEME,
    val widgetBlur: Float = 10f,
    val widgetDim: Float = 0.32f,
) {
    val hasImage: Boolean get() = imagePath.isNotBlank()

    fun normalized(): BackgroundSettings = copy(
        blur = blur.coerceIn(0f, 40f),
        dim = dim.coerceIn(0f, 0.8f),
        glassOpacity = glassOpacity.coerceIn(0.35f, 1f),
        widgetBlur = widgetBlur.coerceIn(0f, 30f),
        widgetDim = widgetDim.coerceIn(0f, 0.8f),
    )
}

object BackgroundJson {
    fun encode(settings: BackgroundSettings): String {
        val clean = settings.normalized()
        return JSONObject()
            .put("appMode", clean.appMode.name)
            .put("imagePath", clean.imagePath)
            .put("blur", clean.blur.toDouble())
            .put("dim", clean.dim.toDouble())
            .put("glassOpacity", clean.glassOpacity.toDouble())
            .put("widgetMode", clean.widgetMode.name)
            .put("widgetBlur", clean.widgetBlur.toDouble())
            .put("widgetDim", clean.widgetDim.toDouble())
            .toString()
    }

    fun decode(raw: String?): BackgroundSettings {
        if (raw.isNullOrBlank()) return BackgroundSettings()
        return runCatching {
            val root = JSONObject(raw)
            BackgroundSettings(
                appMode = AppBackgroundMode.entries
                    .firstOrNull { it.name == root.optString("appMode") } ?: AppBackgroundMode.THEME,
                imagePath = root.optString("imagePath"),
                blur = root.optDouble("blur", 12.0).toFloat(),
                dim = root.optDouble("dim", 0.32).toFloat(),
                glassOpacity = root.optDouble("glassOpacity", 1.0).toFloat(),
                widgetMode = WidgetBackgroundMode.entries
                    .firstOrNull { it.name == root.optString("widgetMode") } ?: WidgetBackgroundMode.THEME,
                widgetBlur = root.optDouble("widgetBlur", 10.0).toFloat(),
                widgetDim = root.optDouble("widgetDim", 0.32).toFloat(),
            ).normalized()
        }.getOrDefault(BackgroundSettings())
    }
}
