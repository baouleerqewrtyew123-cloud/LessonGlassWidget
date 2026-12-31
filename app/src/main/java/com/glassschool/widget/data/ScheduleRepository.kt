package com.glassschool.widget.data

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.fonts.Font
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

class ScheduleRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val secretStore = SecretStore(appContext)

    init {
        migrateLegacyPrefs()
    }

    /** Copies settings from the old "lesson_glass_prefs" file once after the app rename. */
    private fun migrateLegacyPrefs() {
        if (prefs.getBoolean(KEY_MIGRATED, false)) return
        val legacy = appContext.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        if (legacy.all.isNotEmpty()) {
            legacy.all.forEach { (key, value) ->
                when (value) {
                    is String -> editor.putString(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                }
            }
        }
        editor.putBoolean(KEY_MIGRATED, true).apply()
    }

    fun loadSchedule(): Schedule = ScheduleJson.decode(prefs.getString(KEY_SCHEDULE, null))

    fun saveSchedule(schedule: Schedule) {
        prefs.edit().putString(KEY_SCHEDULE, ScheduleJson.encode(schedule.sanitized())).apply()
    }

    fun clearSchedule() {
        prefs.edit().remove(KEY_SCHEDULE).apply()
    }

    fun loadVacations(): List<VacationPeriod> =
        VacationJson.decode(prefs.getString(KEY_VACATIONS, null))

    fun saveVacations(periods: List<VacationPeriod>) {
        prefs.edit()
            .putString(KEY_VACATIONS, VacationJson.encode(VacationCalendar.sanitize(periods)))
            .apply()
    }

    fun loadDayOffs(): DayOffSettings =
        DayOffJson.decode(prefs.getString(KEY_DAY_OFFS, null)).sanitize()

    fun saveDayOffs(settings: DayOffSettings) {
        prefs.edit().putString(KEY_DAY_OFFS, DayOffJson.encode(settings.sanitize())).apply()
    }

    fun loadEventCountdown(): EventCountdown =
        EventCountdownJson.decode(prefs.getString(KEY_EVENT_COUNTDOWN, null))

    fun saveEventCountdown(event: EventCountdown) {
        prefs.edit().putString(KEY_EVENT_COUNTDOWN, EventCountdownJson.encode(event.sanitize())).apply()
    }

    fun loadReminder(): ReminderSettings =
        ReminderJson.decode(prefs.getString(KEY_REMINDER, null))

    fun saveReminder(settings: ReminderSettings) {
        prefs.edit().putString(KEY_REMINDER, ReminderJson.encode(settings.normalized())).apply()
    }

    fun loadBackground(): BackgroundSettings {
        val settings = BackgroundJson.decode(prefs.getString(KEY_BACKGROUND, null)).normalized()
        if (settings.imagePath.isNotBlank() && !File(settings.imagePath).exists()) {
            return settings.copy(imagePath = "")
        }
        return settings
    }

    fun saveBackground(settings: BackgroundSettings) {
        prefs.edit().putString(KEY_BACKGROUND, BackgroundJson.encode(settings.normalized())).apply()
    }

    fun backgroundFile(): File = File(appContext.filesDir, "user_background.jpg")

    /** Copies the picked image into app storage, downscaled to at most 1920 px. */
    fun importBackgroundImage(uri: Uri): BackgroundSettings {
        val resolver = appContext.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IllegalArgumentException("Не удалось открыть изображение")
        }
        var sample = 1
        while (bounds.outWidth / sample > 1920 || bounds.outHeight / sample > 1920) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IllegalArgumentException("Не удалось прочитать изображение")
        val file = backgroundFile()
        try {
            FileOutputStream(file).use { output ->
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 92, output)) {
                    throw IOException("Bitmap compression failed")
                }
            }
        } finally {
            bitmap.recycle()
        }
        val updated = loadBackground().copy(imagePath = file.absolutePath).normalized()
        saveBackground(updated)
        return updated
    }

    fun clearBackgroundImage(): BackgroundSettings {
        val file = backgroundFile()
        if (file.exists()) file.delete()
        val updated = loadBackground().copy(imagePath = "").normalized()
        saveBackground(updated)
        return updated
    }

    fun loadOnboardingDone(): Boolean = prefs.getBoolean(KEY_ONBOARDING_DONE, false)

    fun saveOnboardingDone(done: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply()
    }

    fun loadTheme(): AppTheme {
        val raw = prefs.getString(KEY_THEME, AppTheme.CRIMSON.name)
        return AppTheme.entries.firstOrNull { it.name == raw } ?: AppTheme.CRIMSON
    }

    fun saveTheme(theme: AppTheme) {
        prefs.edit().putString(KEY_THEME, theme.name).apply()
    }

    fun loadAppearance(): AppearanceSettings {
        val scale = prefs.getFloat(KEY_FONT_SCALE, 1f)
            .coerceIn(AppearanceSettings.MIN_FONT_SCALE, AppearanceSettings.MAX_FONT_SCALE)
        val timeFormat = TimeFormat.fromName(prefs.getString(KEY_TIME_FORMAT, TimeFormat.H24.name))
        val savedPreset = prefs.getString(KEY_FONT_PRESET, FontPreset.SYSTEM.name)
        val preset = FontPreset.entries.firstOrNull { it.name == savedPreset } ?: FontPreset.SYSTEM
        val savedName = prefs.getString(KEY_CUSTOM_FONT_NAME, "").orEmpty()
        val fontFile = customFontFile()
        val hasFont = savedName.isNotBlank() && fontFile.exists() && fontFile.length() > 1024L
        val style = StyleMode.fromName(prefs.getString(KEY_STYLE, StyleMode.LIQUID_GLASS.name))
        return AppearanceSettings(
            style = style,
            fontScale = scale,
            timeFormat = timeFormat,
            fontPreset = preset,
            customFontName = if (hasFont) savedName else "",
            customFontPath = if (hasFont) fontFile.absolutePath else "",
            fontRevision = prefs.getLong(KEY_FONT_REVISION, 0L),
        )
    }

    fun saveAppearance(settings: AppearanceSettings) {
        val clean = settings.normalized()
        val keepCustomFont = clean.hasCustomFont && File(clean.customFontPath).exists()
        prefs.edit()
            .putString(KEY_STYLE, clean.style.name)
            .putFloat(KEY_FONT_SCALE, clean.fontScale)
            .putString(KEY_TIME_FORMAT, clean.timeFormat.name)
            .putString(KEY_FONT_PRESET, clean.fontPreset.name)
            .putString(KEY_CUSTOM_FONT_NAME, if (keepCustomFont) clean.customFontName else "")
            .putLong(KEY_FONT_REVISION, clean.fontRevision)
            .apply()
        if (!keepCustomFont) {
            customFontFile().delete()
        }
    }

    /**
     * Copies a user-picked TTF/OTF into app-private storage and validates its signature.
     * Throws IllegalArgumentException with a user-facing message when the file is not a font.
     */
    fun importCustomFont(uri: Uri): AppearanceSettings {
        val resolver = appContext.contentResolver
        val displayName = queryDisplayName(resolver, uri)
        val tempFile = File(appContext.filesDir, "custom_font.tmp")
        val input = resolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Не удалось открыть файл шрифта")
        try {
            input.use { source ->
                tempFile.outputStream().use { target -> source.copyTo(target) }
            }
        } catch (error: Exception) {
            tempFile.delete()
            throw IllegalArgumentException("Не удалось скопировать файл шрифта")
        }
        if (tempFile.length() < 1024L) {
            tempFile.delete()
            throw IllegalArgumentException("Файл шрифта слишком маленький или повреждён")
        }
        try {
            validateFontFile(tempFile)
        } catch (error: Exception) {
            tempFile.delete()
            throw IllegalArgumentException("Это не поддерживаемый шрифт TTF/OTF")
        }

        val target = customFontFile()
        if (target.exists()) target.delete()
        if (!tempFile.renameTo(target)) {
            tempFile.copyTo(target, overwrite = true)
            tempFile.delete()
        }

        val cleanName = (displayName ?: "Свой шрифт")
            .substringBeforeLast('.')
            .trim()
            .take(48)
            .ifBlank { "Свой шрифт" }
        val current = loadAppearance()
        val updated = current.copy(
            customFontName = cleanName,
            customFontPath = target.absolutePath,
            fontRevision = current.fontRevision + 1L,
        ).normalized()
        saveAppearance(updated)
        return updated
    }

    fun customFontFile(): File = File(appContext.filesDir, "custom_font.ttf")

    private fun queryDisplayName(resolver: ContentResolver, uri: Uri): String? = runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()

    private fun validateFontFile(file: File) {
        val header = ByteArray(4)
        FileInputStream(file).use { stream ->
            if (stream.read(header) < 4) throw IOException("Font header is too short")
        }
        val tag = String(header, Charsets.ISO_8859_1)
        val isTrueType = header[0].toInt() == 0 && header[1].toInt() == 1 &&
            header[2].toInt() == 0 && header[3].toInt() == 0
        if (tag != "OTTO" && tag != "true" && !isTrueType) {
            throw IOException("Unknown font signature")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Font.Builder(file).build()
        }
    }

    fun loadAiSettings(): AiSettings {
        val root = prefs.getString(KEY_AI, null)?.let { raw ->
            runCatching { JSONObject(raw) }.getOrNull()
        }
        val active = AiProvider.fromId(root?.optString("active"))
        val profilesObject = root?.optJSONObject("profiles")
        val profiles = AiProvider.entries.associateWith { provider ->
            val saved = profilesObject?.optJSONObject(provider.id)
            AiProfile(
                baseUrl = saved?.optString("baseUrl")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: provider.defaultBaseUrl,
                model = saved?.optString("model")?.trim()?.takeIf { it.isNotEmpty() }
                    ?: provider.defaultModel,
                apiKey = secretStore.get(provider.id),
            )
        }
        return AiSettings(activeProvider = active, profiles = profiles)
    }

    /** Returns false only when at least one API key could not be encrypted/stored. */
    fun saveAiSettings(settings: AiSettings): Boolean {
        val profilesObject = JSONObject()
        settings.profiles.forEach { (provider, profile) ->
            profilesObject.put(
                provider.id,
                JSONObject()
                    .put("baseUrl", profile.baseUrl.trim())
                    .put("model", profile.model.trim()),
            )
        }
        val root = JSONObject()
            .put("active", settings.activeProvider.id)
            .put("profiles", profilesObject)
        prefs.edit().putString(KEY_AI, root.toString()).apply()

        var keysSaved = true
        settings.profiles.forEach { (provider, profile) ->
            if (!secretStore.put(provider.id, profile.apiKey.trim())) {
                keysSaved = false
            }
        }
        return keysSaved
    }

    companion object {
        private const val PREFS_NAME = "glass_school_prefs"
        private const val LEGACY_PREFS_NAME = "lesson_glass_prefs"
        private const val KEY_MIGRATED = "prefs_migrated_from_lesson_glass"
        private const val KEY_SCHEDULE = "schedule_json_v1"
        private const val KEY_VACATIONS = "vacations_json_v1"
        private const val KEY_DAY_OFFS = "day_offs_json_v1"
        private const val KEY_EVENT_COUNTDOWN = "event_countdown_json_v1"
        private const val KEY_REMINDER = "reminder_json_v1"
        private const val KEY_BACKGROUND = "background_json_v1"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_THEME = "app_theme"
        private const val KEY_AI = "ai_settings_v1"
        private const val KEY_STYLE = "appearance_style"
        private const val KEY_FONT_SCALE = "appearance_font_scale"
        private const val KEY_TIME_FORMAT = "appearance_time_format"
        private const val KEY_FONT_PRESET = "appearance_font_preset"
        private const val KEY_CUSTOM_FONT_NAME = "appearance_custom_font_name"
        private const val KEY_FONT_REVISION = "appearance_font_revision"
    }
}
