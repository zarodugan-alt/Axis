package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.TagEntity

@Dao
interface TagDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(tag: TagEntity)

  @Query("SELECT * FROM tag WHERE workspaceId = 'workspace-1'")
  suspend fun findByWorkspace(workspaceId: String): List<TagEntity>

  @Query("DELETE FROM tag WHERE tagId = :tagId")
  suspend fun delete(tagId: String)
}
