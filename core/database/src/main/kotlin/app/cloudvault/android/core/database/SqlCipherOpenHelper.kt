package app.cloudvault.android.core.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import net.sqlcipher.database.SQLiteDatabaseHook

/**
 * SQLCipher hook for encrypting the CloudVault Room database. The passphrase
 * is a separate random value wrapped in Android Keystore — never the user's
 * API hash or Telegram password.
 */
class SqlCipherOpenHelper(private val passphrase: String) : SQLiteDatabaseHook {

  override fun preKey(database: SQLiteDatabase) {
    // No-op; key is provided via SQLiteDatabase.openOrCreateDatabase.
  }
}

/**
 * Builds a SQLCipher-encrypted database connection string for Room.
 * Room + SQLCipher integration requires passing the passphrase through the
 * driver factory at build time.
 */
fun sqlCipherDriverFactory(passphrase: String): androidx.sqlite.db.SupportSQLiteOpenHelper.Factory {
  return object : androidx.sqlite.db.SupportSQLiteOpenHelper.Factory {
    override fun create(
      configuration: androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration
    ): androidx.sqlite.db.SupportSQLiteOpenHelper {
      return net.sqlcipher.database.SQLiteOpenHelperHelper.create(
        configuration.context,
        configuration.name,
        configuration.callback,
        passphrase,
      )
    }
  }
}
