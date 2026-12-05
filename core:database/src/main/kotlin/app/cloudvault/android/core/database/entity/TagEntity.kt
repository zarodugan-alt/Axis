package app.cloudvault.android.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "tag",
  primaryKeys = ["tagId"],
  foreignKeys = [ForeignKey(entity = WorkspaceEntity::class, parentColumns = ["workspaceId"], childColumns = ["workspaceId"])],
  indices = [Index("workspaceId")]
)
data class TagEntity(
  val tagId: String,
  val workspaceId: String,
  val name: String,
  val color: String?,
)
