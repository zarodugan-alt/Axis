package app.cloudvault.android.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "folder_item",
  primaryKeys = ["itemId", "folderId"],
  foreignKeys = [
    ForeignKey(entity = CloudItemEntity::class, parentColumns = ["itemId"], childColumns = ["itemId"]),
    ForeignKey(entity = FolderEntity::class, parentColumns = ["folderId"], childColumns = ["folderId"]),
  ],
  indices = [Index("folderId"), Index("itemId")]
)
data class FolderItemEntity(
  val itemId: String,
  val folderId: String,
)
