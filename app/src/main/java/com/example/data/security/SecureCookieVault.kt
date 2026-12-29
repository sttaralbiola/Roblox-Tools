package com.example.data.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.data.model.CookieInspection
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecureCookieVault(context: Context) {
  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  private val inMemorySessionCookies = ConcurrentHashMap<Long, String>()

  private fun getOrCreateKey(): SecretKey {
    val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    val existing = keyStore.getKey(KEY_ALIAS, null)
    if (existing is SecretKey) return existing

    val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
    val spec = KeyGenParameterSpec.Builder(
      KEY_ALIAS,
      KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
    )
      .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
      .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
      .setKeySize(256)
      .build()
    keyGen.init(spec)
    return keyGen.generateKey()
  }

  private fun encrypt(plainText: String): String {
    val cipher = Cipher.getInstance(TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
    val iv = cipher.iv
    val encrypted = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
    val combined = ByteArray(1 + iv.size + encrypted.size)
    combined[0] = iv.size.toByte()
    System.arraycopy(iv, 0, combined, 1, iv.size)
    System.arraycopy(encrypted, 0, combined, 1 + iv.size, encrypted.size)
    return Base64.encodeToString(combined, Base64.NO_WRAP)
  }

  private fun decrypt(encoded: String): String? {
    return runCatching {
      val combined = Base64.decode(encoded, Base64.NO_WRAP)
      val ivSize = combined[0].toInt() and 0xFF
      if (ivSize <= 0 || ivSize > 32 || combined.size <= 1 + ivSize) return null
      val iv = combined.copyOfRange(1, 1 + ivSize)
      val ciphertext = combined.copyOfRange(1 + ivSize, combined.size)
      val cipher = Cipher.getInstance(TRANSFORMATION)
      cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
      String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8)
    }.getOrNull()
  }

  fun storeCookie(userId: Long, rawCookie: String, persistEncrypted: Boolean) {
    val cleaned = normalizeCookie(rawCookie)
    inMemorySessionCookies[userId] = cleaned
    if (persistEncrypted) {
      runCatching {
        val payload = encrypt(cleaned)
        prefs.edit().putString("$KEY_PREFIX$userId", payload).apply()
      }
    } else {
      prefs.edit().remove("$KEY_PREFIX$userId").apply()
    }
  }

  fun getCookie(userId: Long): String? {
    inMemorySessionCookies[userId]?.let { return it }
    val encrypted = runCatching { prefs.getString("$KEY_PREFIX$userId", null) }.getOrNull() ?: return null
    val decrypted = decrypt(encrypted)
    if (decrypted != null) {
      inMemorySessionCookies[userId] = decrypted
    }
    return decrypted
  }

  fun hasPersistedCookie(userId: Long): Boolean = prefs.contains("$KEY_PREFIX$userId")

  fun removeCookie(userId: Long) {
    inMemorySessionCookies.remove(userId)
    prefs.edit().remove("$KEY_PREFIX$userId").apply()
  }

  fun setWarningAcknowledged(acknowledged: Boolean) {
    prefs.edit().putBoolean(KEY_WARNING_ACK, acknowledged).apply()
  }

  fun isWarningAcknowledged(): Boolean = prefs.getBoolean(KEY_WARNING_ACK, false)

  fun setLastActiveUserId(userId: Long?) {
    if (userId == null) {
      prefs.edit().remove(KEY_ACTIVE_USER).apply()
    } else {
      prefs.edit().putLong(KEY_ACTIVE_USER, userId).apply()
    }
  }

  fun getLastActiveUserId(): Long? {
    val value = prefs.getLong(KEY_ACTIVE_USER, -1L)
    return if (value > 0L) value else null
  }

  fun panicWipe() {
    inMemorySessionCookies.clear()
    prefs.edit().clear().apply()
    runCatching {
      val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
      if (keyStore.containsAlias(KEY_ALIAS)) {
        keyStore.deleteEntry(KEY_ALIAS)
      }
    }
  }

  companion object {
    private const val PREFS_NAME = "rbxforge_vault"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "rbxforge_aes_gcm_key_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val KEY_PREFIX = "enc_ck_"
    private const val KEY_WARNING_ACK = "warning_ack"
    private const val KEY_ACTIVE_USER = "active_uid"
    private const val ROBLOX_WARNING_PREFIX = "_|WARNING:-DO-NOT-SHARE-THIS."

    fun normalizeCookie(input: String): String {
      var s = input.trim()
      if (s.startsWith("Cookie:", ignoreCase = true)) {
        s = s.substringAfter(":").trim()
      }
      if (s.startsWith(".ROBLOSECURITY=", ignoreCase = true)) {
        s = s.substringAfter("=").trim()
      }
      s = s.trim('"', '\'', ';', ' ', '\n', '\r', '\t')
      if (s.contains(";")) {
        s = s.substringBefore(";").trim()
      }
      return s
    }

    fun maskCookie(cookie: String): String {
      val clean = normalizeCookie(cookie)
      if (clean.length <= 24) return "••••••••••••"
      return "${clean.take(18)}••••••${clean.takeLast(8)}"
    }

    fun inspectFormat(raw: String): CookieInspection {
      val clean = normalizeCookie(raw)
      if (clean.isBlank()) {
        return CookieInspection(
          isValidStructure = false,
          hasWarningHeader = false,
          length = 0,
          normalizedPreview = "",
          issues = listOf("Cookie input is empty."),
        )
      }
      val issues = mutableListOf<String>()
      val hasPrefix = clean.startsWith(ROBLOX_WARNING_PREFIX)
      if (!hasPrefix) {
        issues += "Missing standard _|WARNING:-DO-NOT-SHARE-THIS. header."
      }
      if (clean.length < 180) {
        issues += "Cookie length (${clean.length}) appears shorter than typical Roblox tokens."
      }
      if (clean.any { it.isWhitespace() }) {
        issues += "Contains whitespace or line breaks inside token."
      }
      if (clean.any { it.code < 33 || it.code > 126 }) {
        issues += "Contains non-ASCII or control characters."
      }
      val looksValid = clean.length >= 100 && !clean.any { it.isWhitespace() } && hasPrefix
      return CookieInspection(
        isValidStructure = looksValid,
        hasWarningHeader = hasPrefix,
        length = clean.length,
        normalizedPreview = maskCookie(clean),
        issues = issues,
      )
    }
  }
}
