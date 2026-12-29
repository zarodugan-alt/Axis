package app.cloudvault.android.core.database.dao

import app.cloudvault.android.core.database.entity.SourceSyncCursorEntity
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.OnConflictStrategy

@Dao
interface SourceSyncCursorDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(cursor: SourceSyncCursorEntity)

  @Query("SELECT * FROM source_sync_cursor WHERE sourceId = :sourceId")
  suspend fun findBySource(sourceId: String): SourceSyncCursorEntity?

  @Query("UPDATE source_sync_cursor SET newestMessageCheckpoint = :checkpoint, lastIncrementalSync = :syncTime, updatedAt = :now WHERE sourceId = :sourceId")
  suspend fun updateCheckpoint(
    sourceId: String,
    checkpoint: Long,
    syncTime: Long,
    now: Long,
  )

  @Query("UPDATE source_sync_cursor SET backfillComplete = :complete, historicalBackfillCursor = :cursor, updatedAt = :now WHERE sourceId = :sourceId")
  suspend fun updateBackfill(sourceId: String, complete: Boolean, cursor: Long?, now: Long)
}
