package app.cloudvault.android.core.database.di

import android.content.Context
import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.CloudItemDao
import app.cloudvault.android.core.database.dao.FolderDao
import app.cloudvault.android.core.database.dao.FolderItemDao
import app.cloudvault.android.core.database.dao.ItemTagDao
import app.cloudvault.android.core.database.dao.SourceSyncCursorDao
import app.cloudvault.android.core.database.dao.StorageSourceDao
import app.cloudvault.android.core.database.dao.TagDao
import app.cloudvault.android.core.database.dao.TransferDao
import app.cloudvault.android.core.database.dao.WorkspaceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

  @Provides
  @Singleton
  fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
    AppDatabase.getInstance(context)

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
