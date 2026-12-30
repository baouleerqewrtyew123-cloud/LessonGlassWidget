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
    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val keyStore: KeyStore by lazy {
        KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    }

    fun put(name: String, value: String): Boolean {
        val prefKey = prefKey(name)
        if (value.isEmpty()) {
            prefs.edit().remove(prefKey).apply()
            return true
        }
        val encrypted = runCatching { encrypt(name, value) }
            .recoverCatching {
                runCatching { keyStore.deleteEntry(KEY_ALIAS) }
                encrypt(name, value)
            }
            .getOrNull() ?: return false
        prefs.edit().putString(prefKey, encrypted).apply()
        return true
    }

    fun get(name: String): String {
        val encrypted = prefs.getString(prefKey(name), null) ?: return ""
        return runCatching { decrypt(name, encrypted) }.getOrDefault("")
    }

    private fun encrypt(name: String, value: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        cipher.updateAAD(name.toByteArray(Charsets.UTF_8))
        val iv = cipher.iv
        val cipherText = cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        val blob = byteArrayOf(iv.size.toByte()) + iv + cipherText
        return Base64.encodeToString(blob, Base64.NO_WRAP)
    }

    private fun decrypt(name: String, encoded: String): String {
        val blob = Base64.decode(encoded, Base64.NO_WRAP)
        if (blob.size < 2) return ""
        val ivLength = blob[0].toInt() and 0xFF
        if (ivLength <= 0 || blob.size < 1 + ivLength + 16) return ""
        val iv = blob.copyOfRange(1, 1 + ivLength)
        val cipherText = blob.copyOfRange(1 + ivLength, blob.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
        cipher.updateAAD(name.toByteArray(Charsets.UTF_8))
        return String(cipher.doFinal(cipherText), Charsets.UTF_8)
    }

    private fun getOrCreateKey(): SecretKey {
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun prefKey(name: String): String = "secret_$name"

    companion object {
        private const val PREFS_NAME = "lesson_glass_secrets"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "lesson_glass_ai_keys"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
