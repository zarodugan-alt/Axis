package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.FolderEntity

@Dao
interface FolderDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(folder: FolderEntity)

  @Query("SELECT * FROM folder WHERE workspaceId = 'workspace-1'")
  suspend fun findRootFolders(workspaceId: String): List<FolderEntity>

  @Query("DELETE FROM folder WHERE folderId = :folderId")
  suspend fun delete(folderId: String)
}
