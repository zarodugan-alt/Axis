package app.cloudvault.android.core.settings

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.cloudvault.android.core.model.ApiCredentials
import app.cloudvault.android.core.model.CredentialValidationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.security.SecureRandom

private val Context.credentialsDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "cloudvault_credentials",
)

/**
 * Persists Telegram API credentials, Keystore-encrypted TDLib/Room database keys,
 * and app lock preferences.
 */
class TelegramCredentialsStore private constructor(
  private val context: Context,
  private val encryption: CredentialEncryption = CredentialEncryption,
) {

  private val dataStore: DataStore<Preferences>
    get() = context.credentialsDataStore

  data class SecurityPreferences(
    val biometricEnabled: Boolean = false,
    val autoLockTimeoutSeconds: Long = 0L,
    val hasCredentials: Boolean = false,
    val lastUsedAt: Long? = null,
  )

  val securityPreferences: Flow<SecurityPreferences>
    get() = dataStore.data.map { prefs ->
      SecurityPreferences(
        biometricEnabled = prefs[KEY_BIOMETRIC_ENABLED] ?: false,
        autoLockTimeoutSeconds = prefs[KEY_AUTO_LOCK_TIMEOUT_SECONDS] ?: 0L,
        hasCredentials = !prefs[KEY_CREDENTIAL_CIPHERTEXT].isNullOrBlank(),
        lastUsedAt = prefs[KEY_LAST_USED_AT],
      )
    }

  val hasStoredCredentialsFlow: Flow<Boolean>
    get() = dataStore.data.map { !it[KEY_CREDENTIAL_CIPHERTEXT].isNullOrBlank() }

  val zipSlideshowIntervalSeconds: Flow<Long>
    get() = dataStore.data.map { prefs ->
      (prefs[KEY_ZIP_SLIDESHOW_INTERVAL_SECONDS] ?: DEFAULT_ZIP_SLIDESHOW_INTERVAL_SECONDS)
        .coerceIn(MIN_ZIP_SLIDESHOW_INTERVAL_SECONDS, MAX_ZIP_SLIDESHOW_INTERVAL_SECONDS)
    }

  companion object {
    @Volatile private var instance: TelegramCredentialsStore? = null

    fun init(context: Context): TelegramCredentialsStore {
      return instance ?: synchronized(this) {
        instance ?: TelegramCredentialsStore(context.applicationContext).also { instance = it }
      }
    }

    fun getInstance(): TelegramCredentialsStore =
      instance ?: error("TelegramCredentialsStore not initialized. Call init(context) first.")

    private val KEY_CREDENTIAL_CIPHERTEXT = stringPreferencesKey("credential_ciphertext")
    private val KEY_CREDENTIAL_PROFILE_ID = stringPreferencesKey("credential_profile_id")
    private val KEY_LAST_USED_AT = longPreferencesKey("credential_last_used_at")
    private val KEY_TDLIB_DB_KEY_CIPHERTEXT = stringPreferencesKey("tdlib_db_key_ciphertext")
    private val KEY_BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_app_lock_enabled")
    private val KEY_AUTO_LOCK_TIMEOUT_SECONDS = longPreferencesKey("auto_lock_timeout_seconds")
    private val KEY_ZIP_SLIDESHOW_INTERVAL_SECONDS = longPreferencesKey("zip_slideshow_interval_seconds")
    const val DEFAULT_ZIP_SLIDESHOW_INTERVAL_SECONDS = 4L
    const val MIN_ZIP_SLIDESHOW_INTERVAL_SECONDS = 2L
    const val MAX_ZIP_SLIDESHOW_INTERVAL_SECONDS = 10L

    /** Local format validation only — no network call or Context required. */
    fun validateCredentials(credentials: ApiCredentials): CredentialValidationResult {
      if (credentials.apiId < ApiCredentials.MIN_API_ID ||
        credentials.apiId > ApiCredentials.MAX_API_ID
      ) {
        return CredentialValidationResult.Invalid(
          "API ID must be a positive integer within TDLib's accepted range.",
        )
      }
      if (credentials.apiHash.trim().length < ApiCredentials.MIN_API_HASH_LENGTH) {
        return CredentialValidationResult.Invalid(
          "API hash looks incomplete. Copy the full hash from my.telegram.org for this API ID.",
        )
      }
      return CredentialValidationResult.Valid
    }
  }

  /** Saves credentials, encrypting them before writing to DataStore. */
  suspend fun saveCredentials(credentials: ApiCredentials, profileId: String = "default") {
    val cipherText = encryption.encrypt(context, "${credentials.apiId}|${credentials.apiHash.trim()}")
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
    return runCatching {
      val decrypted = encryption.decrypt(context, cipherText)
      val parts = decrypted.split("|", limit = 2)
      if (parts.size == 2) {
        val parsedId = parts[0].toLongOrNull() ?: return null
        ApiCredentials(apiId = parsedId, apiHash = parts[1])
      } else {
        null
      }
    }.getOrNull()
  }

  /** Returns or generates a non-exportable Keystore-wrapped 32-byte key for TDLib's database. */
  suspend fun getOrCreateTdLibDatabaseKey(): ByteArray {
    val existing = dataStore.data.map { it[KEY_TDLIB_DB_KEY_CIPHERTEXT] }.firstOrNull()
    if (!existing.isNullOrBlank()) {
      val decoded = runCatching {
        Base64.decode(encryption.decrypt(context, existing), Base64.NO_WRAP)
      }.getOrNull()
      if (decoded != null && decoded.isNotEmpty()) return decoded
    }
    val fresh = ByteArray(32).also { SecureRandom().nextBytes(it) }
    val encoded = Base64.encodeToString(fresh, Base64.NO_WRAP)
    val cipherText = encryption.encrypt(context, encoded)
    dataStore.edit { prefs ->
      prefs[KEY_TDLIB_DB_KEY_CIPHERTEXT] = cipherText
    }
    return fresh
  }

  suspend fun setBiometricEnabled(enabled: Boolean) {
    dataStore.edit { prefs ->
      prefs[KEY_BIOMETRIC_ENABLED] = enabled
    }
  }

  suspend fun setAutoLockTimeoutSeconds(seconds: Long) {
    dataStore.edit { prefs ->
      prefs[KEY_AUTO_LOCK_TIMEOUT_SECONDS] = seconds
    }
  }

  suspend fun setZipSlideshowIntervalSeconds(seconds: Long) {
    dataStore.edit { prefs ->
      prefs[KEY_ZIP_SLIDESHOW_INTERVAL_SECONDS] = seconds.coerceIn(
        MIN_ZIP_SLIDESHOW_INTERVAL_SECONDS,
        MAX_ZIP_SLIDESHOW_INTERVAL_SECONDS,
      )
    }
  }

  /** Clears all stored credentials (logout / erase local data). */
  suspend fun clearCredentials() {
    dataStore.edit { preferences ->
      preferences.remove(KEY_CREDENTIAL_CIPHERTEXT)
      preferences.remove(KEY_CREDENTIAL_PROFILE_ID)
      preferences.remove(KEY_LAST_USED_AT)
    }
  }

  /** Clears everything including TDLib DB encryption key and preferences. */
  suspend fun eraseAllPreferences() {
    dataStore.edit { it.clear() }
  }

  /** Local format validation only — no network call. */
  fun validate(credentials: ApiCredentials): CredentialValidationResult =
    validateCredentials(credentials)
}
