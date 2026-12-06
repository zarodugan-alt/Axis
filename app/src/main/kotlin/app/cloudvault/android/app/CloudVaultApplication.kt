package app.cloudvault.android.app

import android.app.Application
import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.settings.TelegramCredentialsStore
import app.cloudvault.android.data.vault.LocalVault
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Application entry point. Seeds the always-available Local Vault workspace so
 * the app is usable (and never crashes on foreign keys) before Telegram login.
 *
 * Nothing in [onCreate] may throw. A launch crash here happens before any UI can
 * explain itself, so every step is best-effort; failures surface later as real,
 * user-visible errors while the app stays launchable.
 */
@HiltAndroidApp
class CloudVaultApplication : Application() {

  /**
   * Injected lazily on first use. Eagerly injecting Room into `onCreate` would let
   * a database problem take the whole process down before the crash screen exists.
   */
  @Inject lateinit var database: AppDatabase

  private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onCreate() {
    super.onCreate()
    CrashHandler.install(this)

    // Keystore access fails on some OEM ROMs and after a restore from backup.
    runCatching { TelegramCredentialsStore.init(this) }

    // Touching the database is deferred to a background coroutine: SQLCipher key
    // derivation and the first schema creation both happen off the main thread.
    appScope.launch {
      runCatching { LocalVault.ensure(database) }
        .onFailure { CrashHandler.clear(this@CloudVaultApplication) }
    }
  }
}
