package app.cloudvault.android.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import app.cloudvault.android.core.database.dao.CloudItemDao
import app.cloudvault.android.core.database.dao.FolderDao
import app.cloudvault.android.core.database.dao.FolderItemDao
import app.cloudvault.android.core.database.dao.ItemTagDao
import app.cloudvault.android.core.database.dao.SourceSyncCursorDao
import app.cloudvault.android.core.database.dao.StorageSourceDao
import app.cloudvault.android.core.database.dao.TagDao
import app.cloudvault.android.core.database.dao.TransferDao
import app.cloudvault.android.core.database.dao.WorkspaceDao
import app.cloudvault.android.core.database.entity.CloudItemEntity
import app.cloudvault.android.core.database.entity.FolderEntity
import app.cloudvault.android.core.database.entity.FolderItemEntity
import app.cloudvault.android.core.database.entity.FtsCloudItemEntity
import app.cloudvault.android.core.database.entity.ItemTagEntity
import app.cloudvault.android.core.database.entity.SourceSyncCursorEntity
import app.cloudvault.android.core.database.entity.StorageSourceEntity
import app.cloudvault.android.core.database.entity.TagEntity
import app.cloudvault.android.core.database.entity.TransferEntity
import app.cloudvault.android.core.database.entity.WorkspaceEntity

@Database(
  entities = [
    WorkspaceEntity::class,
    StorageSourceEntity::class,
    CloudItemEntity::class,
    FolderEntity::class,
    FolderItemEntity::class,
    TagEntity::class,
    ItemTagEntity::class,
    TransferEntity::class,
    SourceSyncCursorEntity::class,
    FtsCloudItemEntity::class,
  ],
  version = 1,
)
abstract class AppDatabase : RoomDatabase() {

  abstract fun workspaceDao(): WorkspaceDao
  abstract fun storageSourceDao(): StorageSourceDao
  abstract fun cloudItemDao(): CloudItemDao
  abstract fun folderDao(): FolderDao
  abstract fun folderItemDao(): FolderItemDao
  abstract fun tagDao(): TagDao
  abstract fun itemTagDao(): ItemTagDao
  abstract fun transferDao(): TransferDao
  abstract fun sourceSyncCursorDao(): SourceSyncCursorDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "cloudvault_database"
        ).build().also { INSTANCE = it }
      }
    }
  }
}
