package app.cloudvault.android.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "tag",
  primaryKeys = ["localTagId"],
  indices = [Index(value = ["workspaceId", "normalizedName"], unique = true)]
)
data class TagEntity(
  @ColumnInfo(name = "localTagId") val localTagId: String,
  @ColumnInfo(name = "workspaceId") val workspaceId: String,
  @ColumnInfo(name = "name") val name: String,
  @ColumnInfo(name = "normalizedName") val normalizedName: String,
  @ColumnInfo(name = "color") val color: String?,
  @ColumnInfo(name = "createdAt") val createdAt: Long,
)
