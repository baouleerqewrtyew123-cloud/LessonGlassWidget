package com.glassschool.widget.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypts API keys with an AES-256-GCM key that never leaves Android Keystore.
 * The encrypted blobs live in a private SharedPreferences file.
 */
class SecretStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val keyStore: KeyStore by lazy {
        KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    }

    init {
        migrateLegacySecrets()
    }

    /** Re-encrypts keys from the old "lesson_glass" storage once after the rename. */
    private fun migrateLegacySecrets() {
        if (prefs.getBoolean(KEY_MIGRATED, false)) return
        val legacy = appContext.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
        val legacyEntries = legacy.all.filter { (key, value) ->
            key.startsWith(SECRET_PREFIX) && value is String
        }
        legacyEntries.forEach { (prefKey, value) ->
            val name = prefKey.removePrefix(SECRET_PREFIX)
            val plain = runCatching {
                decryptWith(name, value as String, LEGACY_KEY_ALIAS)
            }.getOrNull()
            if (!plain.isNullOrEmpty()) {
                runCatching { encryptWith(name, plain, KEY_ALIAS) }.getOrNull()?.let { blob ->
                    prefs.edit().putString(prefKey, blob).apply()
                }
            }
        }
        prefs.edit().putBoolean(KEY_MIGRATED, true).apply()
        if (legacyEntries.isNotEmpty()) {
            runCatching { keyStore.deleteEntry(LEGACY_KEY_ALIAS) }
            legacy.edit().clear().apply()
        }
    }

    fun put(name: String, value: String): Boolean {
        val prefKey = prefKey(name)
        if (value.isEmpty()) {
            prefs.edit().remove(prefKey).apply()
            return true
        }
        val encrypted = runCatching { encryptWith(name, value, KEY_ALIAS) }
            .recoverCatching {
                runCatching { keyStore.deleteEntry(KEY_ALIAS) }
                encryptWith(name, value, KEY_ALIAS)
            }
            .getOrNull() ?: return false
        prefs.edit().putString(prefKey, encrypted).apply()
        return true
    }

    fun get(name: String): String {
        val encrypted = prefs.getString(prefKey(name), null) ?: return ""
        return runCatching { decryptWith(name, encrypted, KEY_ALIAS) }.getOrDefault("")
    }

    private fun encryptWith(name: String, value: String, alias: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey(alias))
        cipher.updateAAD(name.toByteArray(Charsets.UTF_8))
        val iv = cipher.iv
        val cipherText = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        val blob = byteArrayOf(iv.size.toByte()) + iv + cipherText
        return Base64.encodeToString(blob, Base64.NO_WRAP)
    }

    private fun decryptWith(name: String, encoded: String, alias: String): String {
        val blob = Base64.decode(encoded, Base64.NO_WRAP)
        if (blob.size < 2) return ""
        val ivLength = blob[0].toInt() and 0xFF
        if (ivLength <= 0 || blob.size < 1 + ivLength + 16) return ""
        val iv = blob.copyOfRange(1, 1 + ivLength)
        val cipherText = blob.copyOfRange(1 + ivLength, blob.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(alias), GCMParameterSpec(128, iv))
        cipher.updateAAD(name.toByteArray(Charsets.UTF_8))
        return String(cipher.doFinal(cipherText), Charsets.UTF_8)
    }

    private fun getOrCreateKey(alias: String): SecretKey {
        (keyStore.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun prefKey(name: String): String = "$SECRET_PREFIX$name"

    companion object {
        private const val PREFS_NAME = "glass_school_secrets"
        private const val LEGACY_PREFS_NAME = "lesson_glass_secrets"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "glass_school_ai_keys"
        private const val LEGACY_KEY_ALIAS = "lesson_glass_ai_keys"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val SECRET_PREFIX = "secret_"
        private const val KEY_MIGRATED = "secrets_migrated_from_lesson_glass"
    }
}
