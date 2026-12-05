package app.cloudvault.android.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "cloud_item",
  primaryKeys = ["itemId"],
  foreignKeys = [ForeignKey(entity = StorageSourceEntity::class, parentColumns = ["sourceId"], childColumns = ["sourceId"])],
  indices = [Index("sourceId"), Index("workspaceId")]
)
data class CloudItemEntity(
  val itemId: String,
  val sourceId: String,
  val workspaceId: String,
  val title: String,
  val description: String?,
  val mediaType: String,
  val fileName: String?,
  val mimeType: String?,
  val sizeBytes: Long,
  val availability: String,
  val timestamp: Long,
)
