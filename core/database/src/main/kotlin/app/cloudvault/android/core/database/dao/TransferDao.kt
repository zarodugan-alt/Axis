package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.TransferEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransferDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(transfer: TransferEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(transfers: List<TransferEntity>)

  @Query("SELECT * FROM transfer WHERE localTransferId = :id")
  suspend fun findById(id: String): TransferEntity?

  @Query("SELECT * FROM transfer WHERE workspaceId = :workspaceId ORDER BY updatedAt DESC")
  suspend fun findByWorkspace(workspaceId: String): List<TransferEntity>

  @Query("SELECT * FROM transfer WHERE workspaceId = :workspaceId ORDER BY updatedAt DESC")
  fun observeByWorkspace(workspaceId: String): Flow<List<TransferEntity>>

  @Query("SELECT * FROM transfer WHERE state IN ('QUEUED','STAGING','UPLOADING','DOWNLOADING','RECONCILING')")
  suspend fun findActiveTransfers(): List<TransferEntity>

  @Query("SELECT * FROM transfer WHERE tdlibFileId = :fileId AND state IN ('QUEUED','UPLOADING','DOWNLOADING') LIMIT 1")
  suspend fun findActiveByTdlibFileId(fileId: Long): TransferEntity?

  @Query("SELECT * FROM transfer WHERE direction = 'UPLOAD' AND destinationChatId = :chatId AND sha256 = :sha256 AND state IN ('STAGING','QUEUED','WAITING_FOR_NETWORK','UPLOADING','FINALIZING','PAUSED','STOPPING','RECONCILING') LIMIT 1")
  suspend fun findActiveUploadByContentHash(chatId: Long, sha256: String): TransferEntity?

  @Query("SELECT * FROM transfer WHERE direction = 'UPLOAD' AND destinationChatId = :chatId AND sha256 = :sha256 AND state = 'FAILED' AND error LIKE 'Upload status is unknown%' LIMIT 1")
  suspend fun findUncertainUploadByContentHash(chatId: Long, sha256: String): TransferEntity?

  @Query("UPDATE transfer SET state = :state, transferredBytes = :bytes, updatedAt = :now WHERE localTransferId = :id")
  suspend fun updateProgress(id: String, state: String, bytes: Long, now: Long)

  @Query("UPDATE transfer SET state = :state, error = :error, updatedAt = :now WHERE localTransferId = :id")
  suspend fun failTransfer(id: String, state: String, error: String?, now: Long)

  @Query("DELETE FROM transfer WHERE localTransferId = :id")
  suspend fun deleteById(id: String)
}
