package app.cloudvault.android.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4

@Entity(tableName = "cloud_item_fts")
@Fts4
data class FtsCloudItemEntity(
  @ColumnInfo(name = "localItemId") val localItemId: String,
  @ColumnInfo(name = "originalFileName") val originalFileName: String?,
  @ColumnInfo(name = "displayName") val displayName: String?,
  @ColumnInfo(name = "caption") val caption: String?,
  @ColumnInfo(name = "sourceTitle") val sourceTitle: String?,
  @ColumnInfo(name = "tags") val tags: String?,
)
