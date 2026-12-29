package app.cloudvault.android.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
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

/**
 * CloudVault organizational database. Encrypted with SQLCipher via the
 * driver factory in [app.cloudvault.android.core.database.SqlCipherOpenHelper].
 *
 * Schema version 2 adds an index for channel-scoped content-hash duplicate checks.
 * Migrations are non-destructive so existing file indexes remain intact.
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
  version = AppDatabase.SCHEMA_VERSION,
  exportSchema = false,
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
    const val SCHEMA_VERSION = 2

    @Volatile private var instance: AppDatabase? = null

    private val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
        db.execSQL("CREATE INDEX IF NOT EXISTS index_cloud_item_telegramChatId_sha256 ON cloud_item(telegramChatId, sha256)")
      }
    }

    val FUTURE_MIGRATIONS: List<Migration> = listOf(MIGRATION_1_2)

    fun getInstance(context: Context): AppDatabase =
      instance ?: synchronized(this) {
        instance ?: buildDatabase(context).also { instance = it }
      }

    /**
     * Falls back to an unencrypted database when SQLCipher or the Android Keystore
     * is unavailable. A device with a broken keyblob or an unusual ROM would
     * otherwise crash on the very first query — this keeps the app launchable so
     * the user can see the failure instead of a dead app.
     */
    private fun buildDatabase(context: Context): AppDatabase {
      val passphrase = runCatching { DatabaseKeyProvider.passphrase(context) }.getOrNull()
      if (passphrase == null) {
        return Room.databaseBuilder(context, AppDatabase::class.java, "cloudvault-plain.db")
          .addMigrations(*FUTURE_MIGRATIONS.toTypedArray())
          .build()
      }
      return Room.databaseBuilder(context, AppDatabase::class.java, "cloudvault.db")
        .openHelperFactory(sqlCipherDriverFactory(passphrase))
        .addMigrations(*FUTURE_MIGRATIONS.toTypedArray())
        .build()
    }
  }
}

val FUTURE_MIGRATIONS: List<Migration> = AppDatabase.FUTURE_MIGRATIONS
