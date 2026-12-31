package com.glassschool.widget.data

import org.json.JSONObject

data class ReminderSettings(
    val enabled: Boolean = false,
    val minutesBefore: Int = 60,
    val message: String = DEFAULT_MESSAGE,
) {
    fun normalized(): ReminderSettings = copy(
        minutesBefore = minutesBefore.coerceIn(MIN_MINUTES, MAX_MINUTES),
        message = message.trim().take(140).ifBlank { DEFAULT_MESSAGE },
    )

    companion object {
        const val DEFAULT_MESSAGE = "Пора выходить в школу и собрать портфель"
        const val MIN_MINUTES = 0
        const val MAX_MINUTES = 180
        val PRESETS = listOf(15, 30, 45, 60, 90, 120)
    }
}

object ReminderJson {
    fun encode(settings: ReminderSettings): String {
        val clean = settings.normalized()
        return JSONObject()
            .put("enabled", clean.enabled)
            .put("minutesBefore", clean.minutesBefore)
            .put("message", clean.message)
            .toString()
    }

    fun decode(raw: String?): ReminderSettings {
        if (raw.isNullOrBlank()) return ReminderSettings()
        return runCatching {
            val root = JSONObject(raw)
            ReminderSettings(
                enabled = root.optBoolean("enabled", false),
                minutesBefore = root.optInt("minutesBefore", 60),
                message = root.optString("message", ReminderSettings.DEFAULT_MESSAGE),
            ).normalized()
        }.getOrDefault(ReminderSettings())
    }
}
