package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.TagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(tag: TagEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(tags: List<TagEntity>)

  @Query("SELECT * FROM tag WHERE localTagId = :id")
  suspend fun findById(id: String): TagEntity?

  @Query("SELECT * FROM tag WHERE workspaceId = :workspaceId ORDER BY name")
  suspend fun findByWorkspace(workspaceId: String): List<TagEntity>

  @Query("SELECT * FROM tag WHERE workspaceId = :workspaceId ORDER BY name")
  fun observeByWorkspace(workspaceId: String): Flow<List<TagEntity>>

  @Query("DELETE FROM tag WHERE localTagId = :id")
  suspend fun deleteById(id: String)
}
