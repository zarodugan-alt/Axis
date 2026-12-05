package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.WorkspaceEntity

@Dao
interface WorkspaceDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(workspace: WorkspaceEntity)

  @Query("SELECT * FROM workspace WHERE workspaceId = 'workspace-1' LIMIT 1")
  suspend fun findActiveWorkspace(): WorkspaceEntity?

  @Query("DELETE FROM workspace WHERE workspaceId = 'workspace-1'")
  suspend fun deleteActiveWorkspace()
}
