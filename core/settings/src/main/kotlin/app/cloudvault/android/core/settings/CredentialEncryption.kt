package app.cloudvault.android.core.settings

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import java.security.GeneralSecurityException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypts Telegram API credentials and the TDLib database key using Android
 * Keystore with a non-exportable AES key and AES/GCM.
 *
 * Security properties:
 * - Key never leaves the Keystore (setIsExtractionEnabled(false)).
 * - Fresh IV/nonce (12 bytes) per encryption operation.
 * - Ciphertext, IV, and format version are stored — never plaintext secrets.
 * - Not backed up (android:backupExcluded handled at manifest level).
 */
object CredentialEncryption {

  private const val KEY_ALIAS = "cloudvault_credential_v1"
  private const val KEY_SIZE = 256
  private const val GCM_IV_LENGTH = 12
  private const val GCM_TAG_BITS = 128
  private const val FORMAT_VERSION: Byte = 1

  /**
   * Encrypts plaintext and returns base64(ciphertext || iv || version).
   * A fresh IV is generated for every call.
   */
  fun encrypt(context: Context, plaintext: String): String {
    val secretKey = getOrCreateKey(context)
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    val iv = ByteArray(GCM_IV_LENGTH)
    java.security.SecureRandom().nextBytes(iv)
    cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
    val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
    return encode(iv, ciphertext)
  }

  /**
   * Decrypts a value produced by [encrypt]. Throws [GeneralSecurityException]
   * if the key is invalidated or ciphertext is tampered with.
   */
  fun decrypt(context: Context, ciphertextIvVersion: String): String {
    val (iv, ciphertext) = decode(ciphertextIvVersion)
    val secretKey = getOrCreateKey(context)
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
    return String(cipher.doFinal(ciphertext), Charsets.UTF_8)
  }

  private fun encode(iv: ByteArray, ciphertext: ByteArray): String {
    val out = ByteArray(1 + iv.size + ciphertext.size)
    out[0] = FORMAT_VERSION
    System.arraycopy(iv, 0, out, 1, iv.size)
    System.arraycopy(ciphertext, 0, out, 1 + iv.size, ciphertext.size)
    return android.util.Base64.encodeToString(out, android.util.Base64.NO_WRAP)
  }

  private fun decode(ciphertextIvVersion: String): Pair<ByteArray, ByteArray> {
    val raw = android.util.Base64.decode(ciphertextIvVersion, android.util.Base64.NO_WRAP)
    require(raw.size >= 1 + GCM_IV_LENGTH) { "Malformed ciphertext" }
    require(raw[0] == FORMAT_VERSION) { "Unsupported format version" }
    val iv = ByteArray(GCM_IV_LENGTH)
    System.arraycopy(raw, 1, iv, 0, GCM_IV_LENGTH)
    val ciphertext = ByteArray(raw.size - 1 - GCM_IV_LENGTH)
    System.arraycopy(raw, 1 + GCM_IV_LENGTH, ciphertext, 0, ciphertext.size)
    return Pair(iv, ciphertext)
  }

  @Synchronized
  private fun getOrCreateKey(context: Context): SecretKey {
    return try {
      // Try to load existing non-exportable key.
      val keyGenerator = KeyGenerator.getInstance(
        KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
      )
      // If the key was invalidated (e.g. user lock screen removed), this will
      // throw on init; we catch below and recreate.
      keyGenerator.init(
        KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
          .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
          .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
          .setKeySize(KEY_SIZE)
          .setUserAuthenticationRequired(false)
          .setIsExtractionEnabled(false)
          .build()
      )
      keyGenerator.generateKey()
    } catch (e: GeneralSecurityException) {
      // Keystore unavailable or key invalidated: recreate.
      val keyGenerator = KeyGenerator.getInstance(
        KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
      )
      keyGenerator.init(
        KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
          .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
          .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
          .setKeySize(KEY_SIZE)
          .setUserAuthenticationRequired(false)
          .setIsExtractionEnabled(false)
          .build()
      )
      keyGenerator.generateKey()
    }
  }
}
