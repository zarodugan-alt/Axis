package app.cloudvault.android.core.common.di

import app.cloudvault.android.core.common.AppDispatchers
import app.cloudvault.android.core.common.Clock
import app.cloudvault.android.core.common.SystemClock
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

  @Provides
  @Singleton
  fun provideAppDispatchers(): AppDispatchers = AppDispatchers

  @Provides
  @Singleton
  fun provideClock(): Clock = SystemClock()
}
