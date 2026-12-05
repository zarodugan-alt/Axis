package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.TransferEntity

@Dao
interface TransferDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(transfer: TransferEntity)

  @Query("SELECT * FROM transfer WHERE workspaceId = 'workspace-1'")
  suspend fun findByWorkspace(workspaceId: String): List<TransferEntity>

  @Query("DELETE FROM transfer WHERE transferId = :transferId")
  suspend fun delete(transferId: String)
}
