package app.cloudvault.android.core.model

/** Telegram-selected channel for delivery of a sign-in verification code. */
enum class AuthenticationCodeDeliveryMethod {
  TELEGRAM_MESSAGE,
  SMS,
  SMS_WORD,
  SMS_PHRASE,
  PHONE_CALL,
  FLASH_CALL,
  MISSED_CALL,
  FRAGMENT,
  FIREBASE,
  UNKNOWN,
}
