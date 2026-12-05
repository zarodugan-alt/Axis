package app.cloudvault.android.core.model

/** Telegram API credentials obtained from my.telegram.org. */
data class ApiCredentials(
  val apiId: Long,
  val apiHash: String,
)
