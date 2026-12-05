package app.cloudvault.android.core.settings.di

import android.content.Context
import app.cloudvault.android.core.settings.TelegramCredentialsStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Provides the Keystore-backed credential/preferences store. */
@Module
@InstallIn(SingletonComponent::class)
object SettingsModule {

  @Provides
  @Singleton
  fun provideTelegramCredentialsStore(
    @ApplicationContext context: Context,
  ): TelegramCredentialsStore = TelegramCredentialsStore.init(context)
}
