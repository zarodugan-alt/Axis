package app.cloudvault.android.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fts_cloud_item", primaryKeys = ["itemId"])
data class FtsCloudItemEntity(
  val itemId: String,
  val title: String,
  val description: String?,
)
