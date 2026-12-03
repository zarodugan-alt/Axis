package app.cloudvault.android.core.settings

import android.content.Context
import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.CredentialValidationResult
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.putString
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

/**
 * Persists Telegram API credentials in encrypted form.
 *
 * Non-secret DataStore preferences hold only:
 * - the active credential profile ID
 * - UI state (non-sensitive)
 *
 * Ciphertext (credentials + IV) is encrypted via [CredentialEncryption]
 * (Android Keystore, non-exportable AES, AES/GCM, fresh IV per write).
 */
class TelegramCredentialsStore private constructor(
  private val context: Context,
  private val encryption: CredentialEncryption = CredentialEncryption,
) {

  private val dataStore = preferencesDataStore(context, "cloudvault_credentials")

  companion object {
    @Volatile private var instance: TelegramCredentialsStore? = null

    fun init(context: Context): TelegramCredentialsStore {
      return instance ?: synchronized(this) {
        instance ?: TelegramCredentialsStore(context.applicationContext).also { instance = it }
      }
    }

    fun getInstance(): TelegramCredentialsStore =
      instance ?: error("TelegramCredentialsStore not initialized. Call init(context) first.")

    private const val KEY_CREDENTIAL_CIPHERTEXT = "credential_ciphertext"
    private const val KEY_CREDENTIAL_PROFILE_ID = "credential_profile_id"
    private const val KEY_LAST_USED_AT = "credential_last_used_at"
  }

  /** Saves credentials, encrypting them before writing to DataStore. */
  suspend fun saveCredentials(credentials: ApiCredentials, profileId: String) {
    val cipherText = encryption.encrypt(context, "${credentials.apiId}|${credentials.apiHash}")
    dataStore.edit { preferences ->
      preferences[KEY_CREDENTIAL_CIPHERTEXT] = cipherText
      preferences[KEY_CREDENTIAL_PROFILE_ID] = profileId
      preferences[KEY_LAST_USED_AT] = System.currentTimeMillis()
    }
  }

  /** Returns decrypted credentials, or null if none are stored. */
  suspend fun loadCredentials(): ApiCredentials? {
    val cipherText = dataStore.data.map { it[KEY_CREDENTIAL_CIPHERTEXT] }.firstOrNull()
      ?: return null
    val decrypted = encryption.decrypt(context, cipherText)
    val parts = decrypted.split("|", limit = 2)
    return if (parts.size == 2) {
      ApiCredentials(apiId = parts[0].toLong(), apiHash = parts[1])
    } else {
      null
    }
  }

  /** Clears all stored credentials (logout / erase local data). */
  suspend fun clearCredentials() {
    dataStore.edit { preferences ->
      preferences[KEY_CREDENTIAL_CIPHERTEXT] = null
      preferences[KEY_CREDENTIAL_PROFILE_ID] = null
      preferences[KEY_LAST_USED_AT] = null
    }
  }

  /** Local format validation only — no network call. */
  fun validate(credentials: ApiCredentials): CredentialValidationResult {
    if (credentials.apiId < ApiCredentials.MIN_API_ID ||
        credentials.apiId > ApiCredentials.MAX_API_ID) {
      return CredentialValidationResult.Invalid(
        "API ID must be a positive integer within TDLib's accepted range."
      )
    }
    if (credentials.apiHash.isBlank()) {
      return CredentialValidationResult.Invalid("API hash must not be empty.")
    }
    return CredentialValidationResult.Valid
  }
}
