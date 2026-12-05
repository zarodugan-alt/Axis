package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.StorageSourceEntity

@Dao
interface StorageSourceDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(source: StorageSourceEntity)

  @Query("SELECT * FROM storage_source WHERE workspaceId = 'workspace-1'")
  suspend fun findByWorkspace(workspaceId: String): List<StorageSourceEntity>

  @Query("DELETE FROM storage_source WHERE sourceId = :sourceId")
  suspend fun deleteBySourceId(sourceId: String)
}
