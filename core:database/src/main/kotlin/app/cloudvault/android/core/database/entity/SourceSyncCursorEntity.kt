package app.cloudvault.android.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "source_sync_cursor",
  primaryKeys = ["sourceId"],
  foreignKeys = [ForeignKey(entity = StorageSourceEntity::class, parentColumns = ["sourceId"], childColumns = ["sourceId"])],
  indices = [Index("sourceId")]
)
data class SourceSyncCursorEntity(
  val sourceId: String,
  val lastSyncedMessageId: Long,
  val lastSyncedAt: Long,
)
