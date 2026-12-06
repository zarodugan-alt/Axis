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
 * Startup work is deliberately defensive: nothing here may throw. A device whose
 * Keystore is unavailable (some OEM ROMs after a backup restore, or a device with
 * a corrupted keyblob) must still be able to launch the app and see a clear error,
 * not a launch crash.
 */
@HiltAndroidApp
class CloudVaultApplication : Application() {

  @Inject lateinit var database: AppDatabase

  private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onCreate() {
    super.onCreate()
    // Keystore init can fail on some OEM ROMs; the UI surfaces a real error later.
    runCatching { TelegramCredentialsStore.init(this) }
    appScope.launch { runCatching { LocalVault.ensure(database) } }
  }
}
