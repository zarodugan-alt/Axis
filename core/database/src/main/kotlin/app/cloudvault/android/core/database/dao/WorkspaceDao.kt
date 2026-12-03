package app.cloudvault.android.core.database.dao

import app.cloudvault.android.core.database.entity.WorkspaceEntity
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.OnConflictStrategy

@Dao
interface WorkspaceDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(workspace: WorkspaceEntity)

  @Query("SELECT * FROM workspace WHERE localWorkspaceId = :id")
  suspend fun findById(id: String): WorkspaceEntity?

  @Query("SELECT * FROM workspace LIMIT 1")
  suspend fun currentWorkspace(): WorkspaceEntity?
}
