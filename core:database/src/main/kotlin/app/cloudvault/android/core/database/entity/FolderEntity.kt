package app.cloudvault.android.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "folder",
  primaryKeys = ["folderId"],
  foreignKeys = [ForeignKey(entity = WorkspaceEntity::class, parentColumns = ["workspaceId"], childColumns = ["workspaceId"])],
  indices = [Index("workspaceId"), Index("parentId")]
)
data class FolderEntity(
  val folderId: String,
  val workspaceId: String,
  val parentId: String?,
  val name: String,
  val color: String?,
  val icon: String?,
  val createdAt: Long,
)
