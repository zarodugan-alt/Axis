package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.SourceSyncCursorEntity

@Dao
interface SourceSyncCursorDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(cursor: SourceSyncCursorEntity)

  @Query("SELECT * FROM source_sync_cursor WHERE sourceId = :sourceId LIMIT 1")
  suspend fun findBySource(sourceId: String): SourceSyncCursorEntity?

  @Query("DELETE FROM source_sync_cursor WHERE sourceId = :sourceId")
  suspend fun delete(sourceId: String)
}
