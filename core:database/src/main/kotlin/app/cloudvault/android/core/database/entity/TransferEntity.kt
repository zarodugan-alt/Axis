package app.cloudvault.android.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "transfer",
  primaryKeys = ["transferId"],
  foreignKeys = [ForeignKey(entity = WorkspaceEntity::class, parentColumns = ["workspaceId"], childColumns = ["workspaceId"])],
  indices = [Index("workspaceId"), Index("sourceId"), Index("itemId")]
)
data class TransferEntity(
  val transferId: String,
  val workspaceId: String,
  val sourceId: String?,
  val itemId: String?,
  val fileName: String,
  val mimeType: String?,
  val sizeBytes: Long,
  val transferredBytes: Long,
  val state: String,
  val stagingPath: String?,
  val destinationChatId: Long?,
  val destinationUri: String?,
  val createdAt: Long,
  val updatedAt: Long,
)
