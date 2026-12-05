package app.cloudvault.android.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "item_tag",
  primaryKeys = ["itemId", "tagId"],
  foreignKeys = [
    ForeignKey(entity = CloudItemEntity::class, parentColumns = ["itemId"], childColumns = ["itemId"]),
    ForeignKey(entity = TagEntity::class, parentColumns = ["tagId"], childColumns = ["tagId"]),
  ],
  indices = [Index("tagId"), Index("itemId")]
)
data class ItemTagEntity(
  val itemId: String,
  val tagId: String,
)
