package app.cloudvault.android.core.model

/**
 * Runtime Telegram API credentials supplied by the user (BYOK).
 *
 * These are NEVER stored in plaintext. The [encrypted] form is what is
 * persisted to app-private storage via [app.cloudvault.android.core.settings.TelegramCredentialsStore].
 *
 * @property apiId positive Telegram API ID obtained from https://my.telegram.org
 * @property apiHash non-empty Telegram API hash
 */
data class ApiCredentials(
  val apiId: Long,
  val apiHash: String,
) {
  companion object {
    /** Minimum valid API ID value accepted by TDLib. */
    const val MIN_API_ID = 1L
    /** Maximum valid API ID value (signed 32-bit range used by TDLib). */
    const val MAX_API_ID = 2_147_483_647L
    /** Minimum useful API hash length; catches obvious partial clipboard pastes. */
    const val MIN_API_HASH_LENGTH = 16
  }

  /** Returns true when both fields pass basic local format validation. */
  fun isWellFormed(): Boolean =
    apiId in MIN_API_ID..MAX_API_ID && apiHash.trim().length >= MIN_API_HASH_LENGTH

  /** Masked representation safe for UI/logging. Never exposes the raw hash. */
  fun maskedHash(): String {
    val hash = apiHash.trim()
    return if (hash.length <= 4) "****" else "****${hash.substring(hash.length - 4)}"
  }
}

/**
 * Result of local API-credential validation.
 */
sealed class CredentialValidationResult {
  object Valid : CredentialValidationResult()
  data class Invalid(val reason: String) : CredentialValidationResult()
}

/**
 * A stored, encrypted credential profile. Only the profile ID and metadata are
 * non-secret; the ciphertext is held by [TelegramCredentialsStore].
 */
data class CredentialProfile(
  val id: String,
  val createdAt: Long,
  val lastUsedAt: Long?,
)
