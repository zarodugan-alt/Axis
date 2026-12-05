package app.cloudvault.android.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workspace", primaryKeys = ["workspaceId"])
data class WorkspaceEntity(
  val workspaceId: String,
  val name: String,
  val createdAt: Long,
)
