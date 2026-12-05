package app.cloudvault.android.core.settings

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object TelegramCredentialsStore {

  private const val KEY_ALIAS = "cloudvault_telegram_credentials"
  private const val TRANSFORMATION = "AES/GCM/NoPadding"
  private const val IV_SIZE = 12

  fun storeCredentials(
    context: Context,
    apiId: Long,
    apiHash: String,
    sessionKey: String?,
  ) {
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

    val payload = "$apiId:$apiHash:${sessionKey ?: ""}".toByteArray()
    val iv = ByteArray(IV_SIZE)
    java.security.SecureRandom().nextBytes(iv)

    val cipher = Cipher.getInstance(TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
    val ciphertext = cipher.doFinal(payload)

    // Store via DataStore or SharedPreferences encrypted
    val encrypted = CredentialEncryption.EncryptedData(ciphertext, iv)
    // Persistence left to caller via DataStore
  }

  data class StoredCredentials(
    val apiId: Long,
    val apiHash: String,
    val sessionKey: String?,
  )
}
