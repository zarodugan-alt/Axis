package app.cloudvault.android.core.database.dao

import app.cloudvault.android.core.database.entity.StorageSourceEntity
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.OnConflictStrategy

@Dao
interface StorageSourceDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(source: StorageSourceEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(sources: List<StorageSourceEntity>)

  @Query("SELECT * FROM storage_source WHERE localSourceId = :id")
  suspend fun findById(id: String): StorageSourceEntity?

  @Query("SELECT * FROM storage_source WHERE workspaceId = :workspaceId")
  suspend fun findByWorkspace(workspaceId: String): List<StorageSourceEntity>

  @Query("SELECT * FROM storage_source WHERE workspaceId = :workspaceId AND telegramChatId = :chatId")
  suspend fun findByChat(workspaceId: String, chatId: Long): StorageSourceEntity?

  @Query("UPDATE storage_source SET isWritable = :writable WHERE localSourceId = :id")
  suspend fun setWritable(id: String, writable: Boolean)

  @Query("UPDATE storage_source SET lastSuccessfulSync = :syncTime, lastError = :error WHERE localSourceId = :id")
  suspend fun updateSyncInfo(id: String, syncTime: Long, error: String?)
}
