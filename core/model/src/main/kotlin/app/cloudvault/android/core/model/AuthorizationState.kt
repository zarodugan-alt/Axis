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

  /** Waiting for a login code through the channel selected by Telegram. */
  data class WaitingForCode(
    val phoneNumber: String,
    /** Current channel selected by Telegram (Telegram message, SMS, call, etc.). */
    val deliveryMethod: AuthenticationCodeDeliveryMethod = AuthenticationCodeDeliveryMethod.UNKNOWN,
    /** Channel Telegram may use for a resend after the timeout, or null if unavailable. */
    val nextDeliveryMethod: AuthenticationCodeDeliveryMethod? = null,
    /** Remaining seconds before a resend is permitted. */
    val timeout: Long? = null,
    /** Length for numeric code types; word/phrase codes have no fixed numeric length. */
    val codeLength: Int? = null,
    /** Optional hint prefix for SMS word or phrase codes. */
    val codeHint: String? = null,
  ) : AuthorizationState()

  /** A Telegram account already signed in elsewhere can approve this QR login. */
  data class WaitingForOtherDeviceConfirmation(val link: String) : AuthorizationState()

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
