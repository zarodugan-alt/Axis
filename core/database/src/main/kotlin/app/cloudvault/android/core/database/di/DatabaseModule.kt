package app.cloudvault.android.core.database.di

import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.CloudItemDao
import app.cloudvault.android.core.database.FolderDao
import app.cloudvault.android.core.database.FolderItemDao
import app.cloudvault.android.core.database.ItemTagDao
import app.cloudvault.android.core.database.SourceSyncCursorDao
import app.cloudvault.android.core.database.StorageSourceDao
import app.cloudvault.android.core.database.TagDao
import app.cloudvault.android.core.database.TransferDao
import app.cloudvault.android.core.database.WorkspaceDao
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

  @Provides
  @Singleton
  fun provideDatabase(context: Context): AppDatabase =
    AppDatabase.getInstance(context.applicationContext)

  @Provides
  @Singleton
  fun workspaceDao(db: AppDatabase): WorkspaceDao = db.workspaceDao()
  @Provides
  @Singleton
  fun storageSourceDao(db: AppDatabase): StorageSourceDao = db.storageSourceDao()
  @Provides
  @Singleton
  fun cloudItemDao(db: AppDatabase): CloudItemDao = db.cloudItemDao()
  @Provides
  @Singleton
  fun folderDao(db: AppDatabase): FolderDao = db.folderDao()
  @Provides
  @Singleton
  fun folderItemDao(db: AppDatabase): FolderItemDao = db.folderItemDao()
  @Provides
  @Singleton
  fun tagDao(db: AppDatabase): TagDao = db.tagDao()
  @Provides
  @Singleton
  fun itemTagDao(db: AppDatabase): ItemTagDao = db.itemTagDao()
  @Provides
  @Singleton
  fun transferDao(db: AppDatabase): TransferDao = db.transferDao()
  @Provides
  @Singleton
  fun sourceSyncCursorDao(db: AppDatabase): SourceSyncCursorDao = db.sourceSyncCursorDao()
}
