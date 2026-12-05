package app.cloudvault.android.core.database

import android.content.Context
import android.util.Base64
import app.cloudvault.android.core.settings.TelegramCredentialsStore
import kotlinx.coroutines.runBlocking

/**
 * Supplies the SQLCipher passphrase for the local index.
 *
 * The passphrase is a 32-byte random value generated once and wrapped by
 * Android Keystore (AES-256-GCM) through [TelegramCredentialsStore]. It is never
 * derived from (and never equal to) the user's Telegram credentials.
 */
object DatabaseKeyProvider {

  @Volatile private var cached: String? = null

  fun passphrase(context: Context): String {
    cached?.let { return it }
    return synchronized(this) {
      cached ?: runBlocking {
        val store = TelegramCredentialsStore.init(context)
        val keyBytes = store.getOrCreateTdLibDatabaseKey()
        Base64.encodeToString(keyBytes, Base64.NO_WRAP).also { cached = it }
      }
    }
  }
}
