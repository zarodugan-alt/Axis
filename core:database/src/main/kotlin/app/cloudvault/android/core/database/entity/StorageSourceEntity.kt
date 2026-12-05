package app.cloudvault.android.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "storage_source",
  primaryKeys = ["sourceId"],
  foreignKeys = [ForeignKey(entity = WorkspaceEntity::class, parentColumns = ["workspaceId"], childColumns = ["workspaceId"])],
  indices = [Index("workspaceId")]
)
data class StorageSourceEntity(
  val sourceId: String,
  val workspaceId: String,
  val kind: String,
  val title: String,
  val description: String?,
  val chatId: Long?,
  val username: String?,
  val inviteLink: String?,
  val syncMode: String,
  val createdAt: Long,
)
