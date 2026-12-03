package app.cloudvault.android.core.model

/**
 * App-owned authorization state machine. TDLib authorization states are mapped
 * to this model in [app.cloudvault.android.core.telegram.TelegramAuthorizationCoordinator].
 * Composables and ViewModels observe this model, never TdApi types directly.
 */
sealed class AuthorizationState {
  /** No API credentials have been entered yet. */
  object MissingApiCredentials : AuthorizationState()

  /** TDLib client is being created / initialized. */
  object Initializing : AuthorizationState()

  /** Waiting for the user's phone number. */
  data class WaitingForPhoneNumber(val phoneNumber: String? = null) : AuthorizationState()

  /** Waiting for the SMS/voice code. */
  data class WaitingForCode(
    val phoneNumber: String,
    val timeout: Long? = null,
  ) : AuthorizationState()

  /** Another device must confirm the login. */
  object WaitingForOtherDeviceConfirmation : AuthorizationState()

  /** Waiting for the user to register (first name, last name). */
  data class WaitingForRegistration(val termsOfService: String? = null) : AuthorizationState()

  /** Waiting for the two-factor authentication password. */
  data class WaitingForPassword(val hint: String? = null) : AuthorizationState()

  /** Waiting for the user to set a login email address. */
  data class WaitingForEmailAddress(val recoveryEmail: String? = null) : AuthorizationState()

  /** Waiting for the email confirmation code. */
  data class WaitingForEmailCode(val emailAddress: String) : AuthorizationState()

  /** Authorized and ready. Holds the Telegram user identity. */
  data class Ready(val telegramUser: TelegramUser) : AuthorizationState()

  /** Client is logging out. */
  object LoggingOut : AuthorizationState()

  /** Client is being closed. */
  object Closing : AuthorizationState()

  /** Client is closed. */
  object Closed : AuthorizationState()

  /** A recoverable TDLib error (e.g. network, flood wait). */
  data class RecoverableError(val message: String, val retryAfterMs: Long? = null) : AuthorizationState()

  /** A fatal local-data error requiring user action (e.g. erase local data). */
  data class FatalLocalDataError(val message: String) : AuthorizationState()
}

/**
 * App-owned representation of the logged-in Telegram user.
 */
data class TelegramUser(
  val id: Long,
  val firstName: String?,
  val lastName: String?,
  val phoneNumber: String?,
  val username: String?,
  val languageCode: String?,
)
