package app.cloudvault.android.core.settings

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypts Telegram API credentials and the TDLib database key using Android
 * Keystore with a non-exportable AES key and AES/GCM.
 *
 * Security properties:
 * - Key never leaves the Keystore (AndroidKeyStore SecretKeys are non-exportable by design).
 * - Fresh IV/nonce (12 bytes) per encryption operation.
 * - Ciphertext, IV, and format version are stored — never plaintext secrets.
 * - Not backed up (android:allowBackup="false" handled at manifest level).
 */
object CredentialEncryption {

  private const val KEY_ALIAS = "cloudvault_credential_v1"
  private const val KEY_SIZE = 256
  private const val GCM_IV_LENGTH = 12
  private const val GCM_TAG_BITS = 128
  private const val FORMAT_VERSION: Byte = 1

  /**
   * Encrypts plaintext and returns base64(version || iv || ciphertext).
   * A fresh IV is generated for every call.
   */
  fun encrypt(context: Context, plaintext: String): String {
    val secretKey = getOrCreateKey()
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.ENCRYPT_MODE, secretKey)
    val iv = cipher.iv ?: ByteArray(GCM_IV_LENGTH).also { SecureRandom().nextBytes(it) }
    val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
    return encode(iv, ciphertext)
  }

  /**
   * Decrypts a value produced by [encrypt]. Throws [GeneralSecurityException]
   * if the key is invalidated or ciphertext is tampered with.
   */
  fun decrypt(context: Context, ciphertextIvVersion: String): String {
    val (iv, ciphertext) = decode(ciphertextIvVersion)
    val secretKey = getOrCreateKey()
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
    return String(cipher.doFinal(ciphertext), Charsets.UTF_8)
  }

  private fun encode(iv: ByteArray, ciphertext: ByteArray): String {
    val out = ByteArray(1 + iv.size + ciphertext.size)
    out[0] = FORMAT_VERSION
    System.arraycopy(iv, 0, out, 1, iv.size)
    System.arraycopy(ciphertext, 0, out, 1 + iv.size, ciphertext.size)
    return Base64.encodeToString(out, Base64.NO_WRAP)
  }

  private fun decode(ciphertextIvVersion: String): Pair<ByteArray, ByteArray> {
    val raw = Base64.decode(ciphertextIvVersion, Base64.NO_WRAP)
    require(raw.size >= 1 + GCM_IV_LENGTH) { "Malformed ciphertext" }
    require(raw[0] == FORMAT_VERSION) { "Unsupported format version" }
    val iv = ByteArray(GCM_IV_LENGTH)
    System.arraycopy(raw, 1, iv, 0, GCM_IV_LENGTH)
    val ciphertext = ByteArray(raw.size - 1 - GCM_IV_LENGTH)
    System.arraycopy(raw, 1 + GCM_IV_LENGTH, ciphertext, 0, ciphertext.size)
    return Pair(iv, ciphertext)
  }

  @Synchronized
  private fun getOrCreateKey(): SecretKey {
    return try {
      val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
      val existingKey = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
      if (existingKey != null) {
        existingKey
      } else {
        generateKey()
      }
    } catch (e: GeneralSecurityException) {
      generateKey()
    }
  }

  private fun generateKey(): SecretKey {
    val keyGenerator = KeyGenerator.getInstance(
      KeyProperties.KEY_ALGORITHM_AES,
      "AndroidKeyStore",
    )
    keyGenerator.init(
      KeyGenParameterSpec.Builder(
        KEY_ALIAS,
        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
      )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(KEY_SIZE)
        .setUserAuthenticationRequired(false)
        .build(),
    )
    return keyGenerator.generateKey()
  }
}
