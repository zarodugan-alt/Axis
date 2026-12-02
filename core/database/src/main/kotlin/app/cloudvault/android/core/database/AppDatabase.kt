package app.cloudvault.android.core.database

import android.content.Context
import app.cloudvault.android.core.database.entity.*
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import javax.inject.Inject
import javax.inject.Singleton

/**
 * CloudVault organizational database. Encrypted with SQLCipher via the
 * driver factory in [app.cloudvault.android.core.database.SqlCipherOpenHelper].
 *
 * Schema version 1 is the initial release. Future versions MUST provide
 * non-destructive [Migration] objects here; destructive migration is not the
 * normal upgrade mechanism.
 */
@Database(
  entities = [
    WorkspaceEntity::class,
    StorageSourceEntity::class,
    SourceSyncCursorEntity::class,
    CloudItemEntity::class,
    FtsCloudItemEntity::class,
    FolderEntity::class,
    FolderItemEntity::class,
    TagEntity::class,
    ItemTagEntity::class,
    TransferEntity::class,
  ],
  version = 1,
  exportSchema = false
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
    @Volatile private var instance: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase =
      instance ?: synchronized(this) {
        instance ?: buildDatabase(context).also { instance = it }
      }

    private fun buildDatabase(context: Context): AppDatabase {
      return Room.databaseBuilder(context, AppDatabase::class.java, "cloudvault.db")
        .addTypeConverters(TypeConverters())
        .addMigrations() // no migrations yet; schema v1 is initial
        .build()
    }
  }
}

// Placeholder for future non-destructive migrations. Add here when schema
// version is bumped; never use destructive migration as the normal mechanism.
val FUTURE_MIGRATIONS: List<androidx.room.migration.Migration> = emptyList()
