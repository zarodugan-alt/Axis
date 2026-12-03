package app.cloudvault.android.core.database.dao

import app.cloudvault.android.core.database.entity.TagEntity
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.OnConflictStrategy

@Dao
interface TagDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(tag: TagEntity)

  @Query("SELECT * FROM tag WHERE localTagId = :id")
  suspend fun findById(id: String): TagEntity?

  @Query("SELECT * FROM tag WHERE workspaceId = :workspaceId")
  suspend fun findByWorkspace(workspaceId: String): List<TagEntity>

  @Query("DELETE FROM tag WHERE localTagId = :id")
  suspend fun deleteById(id: String)
}
