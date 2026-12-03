package app.cloudvault.android.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
  tableName = "source_sync_cursor",
  primaryKeys = ["sourceId"],
  foreignKeys = [
    ForeignKey(
      entity = StorageSourceEntity::class,
      parentColumns = ["localSourceId"],
      childColumns = ["sourceId"],
      onDelete = ForeignKey.CASCADE
    )
  ]
)
data class SourceSyncCursorEntity(
  @ColumnInfo(name = "sourceId") val sourceId: String,
  @ColumnInfo(name = "newestMessageCheckpoint") val newestMessageCheckpoint: Long,
  @ColumnInfo(name = "oldestIndexedMessageId") val oldestIndexedMessageId: Long?,
  @ColumnInfo(name = "historicalBackfillCursor") val historicalBackfillCursor: Long?,
  @ColumnInfo(name = "backfillComplete") val backfillComplete: Boolean,
  @ColumnInfo(name = "lastIncrementalSync") val lastIncrementalSync: Long?,
  @ColumnInfo(name = "lastSuccessfulBatch") val lastSuccessfulBatch: Long?,
  @ColumnInfo(name = "gapInfo") val gapInfo: String?,
  @ColumnInfo(name = "indexingState") val indexingState: String,
  @ColumnInfo(name = "updatedAt") val updatedAt: Long,
)
