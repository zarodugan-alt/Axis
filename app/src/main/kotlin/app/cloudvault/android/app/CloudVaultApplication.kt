package app.cloudvault.android.app

import android.app.Application
import app.cloudvault.android.core.settings.TelegramCredentialsStore
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class CloudVaultApplication : Application() {
  override fun onCreate() {
    super.onCreate()
    TelegramCredentialsStore.init(this)
  }
}
