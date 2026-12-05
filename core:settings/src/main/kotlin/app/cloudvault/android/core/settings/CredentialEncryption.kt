package app.cloudvault.android.core.settings

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object CredentialEncryption {

  private const val KEY_ALIAS = "cloudvault_credential_key"
  private const val TRANSFORMATION = "AES/GCM/NoPadding"
  private const val IV_SIZE = 12

  fun encrypt(context: Context, plaintext: ByteArray): EncryptedData {
    val keyStore = KeyStore.getInstance("AndroidKeyStore")
    keyStore.load(null)

    var secretKey = keyStore.getKey(KEY_ALIAS) as? SecretKey
    if (secretKey == null) {
      val generator = KeyGenerator.getInstance(
        KeyProperties.KEY_ALGORITHM_AES,
        "AndroidKeyStore"
      )
      generator.init(KeyGenParameterSpec.Builder(
        KEY_ALIAS,
        KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
      )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setRandomizedEncryptionRequired(true)
        .build()
      )
      secretKey = generator.generateKey()
    }

    val iv = ByteArray(IV_SIZE)
    java.security.SecureRandom().nextBytes(iv)

    val cipher = Cipher.getInstance(TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
    val ciphertext = cipher.doFinal(plaintext)

    return EncryptedData(ciphertext, iv)
  }

  fun decrypt(context: Context, encrypted: EncryptedData): ByteArray {
    val keyStore = KeyStore.getInstance("AndroidKeyStore")
    keyStore.load(null)
    val secretKey = keyStore.getKey(KEY_ALIAS) as? SecretKey
      ?: throw IllegalStateException("Encryption key not found")

    val cipher = Cipher.getInstance(TRANSFORMATION)
    cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, encrypted.iv))
    return cipher.doFinal(encrypted.ciphertext)
  }

  data class EncryptedData(
    val ciphertext: ByteArray,
    val iv: ByteArray,
  )
}
