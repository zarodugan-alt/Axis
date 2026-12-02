package app.cloudvault.android.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
  tableName = "folder_item",
  primaryKeys = ["folderId", "itemId"],
  foreignKeys = [
    ForeignKey(
      entity = FolderEntity::class,
      parentColumns = ["localFolderId"],
      childColumns = ["folderId"],
      onDelete = ForeignKey.CASCADE
    ),
    ForeignKey(
      entity = CloudItemEntity::class,
      parentColumns = ["localItemId"],
      childColumns = ["itemId"],
      onDelete = ForeignKey.CASCADE
    )
  ]
)
data class FolderItemEntity(
  @ColumnInfo(name = "folderId") val folderId: String,
  @ColumnInfo(name = "itemId") val itemId: String,
  @ColumnInfo(name = "addedAt") val addedAt: Long,
)
