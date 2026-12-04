package app.cloudvault.android.core.database

import androidx.sqlite.db.SupportSQLiteOpenHelper
import net.zetetic.database.sqlcipher.SQLiteConnection
import net.zetetic.database.sqlcipher.SQLiteDatabaseHook
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

/**
 * SQLCipher hook for encrypting the CloudVault Room database. The passphrase
 * is a separate random value wrapped in Android Keystore — never the user's
 * API hash or Telegram password.
 */
class SqlCipherOpenHelper(
  @Suppress("unused") private val passphrase: String,
) : SQLiteDatabaseHook {

  override fun preKey(connection: SQLiteConnection) {
    // No-op; key is provided via SupportOpenHelperFactory.
  }

  override fun postKey(connection: SQLiteConnection) {
    // No-op; default SQLCipher 4 settings apply.
  }
}

/**
 * Builds a SQLCipher-encrypted [SupportSQLiteOpenHelper.Factory] for Room.
 */
fun sqlCipherDriverFactory(passphrase: String): SupportSQLiteOpenHelper.Factory {
  return SupportOpenHelperFactory(
    passphrase.toByteArray(Charsets.UTF_8),
    SqlCipherOpenHelper(passphrase),
    true,
  )
}
