package app.cloudvault.android.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
  tableName = "item_tag",
  primaryKeys = ["itemId", "tagId"],
  foreignKeys = [
    ForeignKey(
      entity = CloudItemEntity::class,
      parentColumns = ["localItemId"],
      childColumns = ["itemId"],
      onDelete = ForeignKey.CASCADE
    ),
    ForeignKey(
      entity = TagEntity::class,
      parentColumns = ["localTagId"],
      childColumns = ["tagId"],
      onDelete = ForeignKey.CASCADE
    )
  ]
)
data class ItemTagEntity(
  @ColumnInfo(name = "itemId") val itemId: String,
  @ColumnInfo(name = "tagId") val tagId: String,
  @ColumnInfo(name = "addedAt") val addedAt: Long,
)
