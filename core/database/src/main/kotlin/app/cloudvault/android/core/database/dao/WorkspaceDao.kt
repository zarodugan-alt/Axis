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

  @Query("SELECT * FROM workspace WHERE localWorkspaceId = :id")
  suspend fun findById(id: String): WorkspaceEntity?

  @Query("SELECT * FROM workspace LIMIT 1")
  suspend fun currentWorkspace(): WorkspaceEntity?

  @Query("DELETE FROM workspace")
  suspend fun deleteAll()
}
