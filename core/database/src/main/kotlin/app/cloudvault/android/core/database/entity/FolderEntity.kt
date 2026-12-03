package app.cloudvault.android.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "folder",
  primaryKeys = ["localFolderId"],
  foreignKeys = [
    ForeignKey(
      entity = FolderEntity::class,
      parentColumns = ["localFolderId"],
      childColumns = ["parentFolderId"],
      onDelete = ForeignKey.CASCADE
    )
  ],
  indices = [
    Index(value = ["parentFolderId"]),
    Index(value = ["workspaceId", "normalizedName"]),
  ]
)
data class FolderEntity(
  @ColumnInfo(name = "localFolderId") val localFolderId: String,
  @ColumnInfo(name = "workspaceId") val workspaceId: String,
  @ColumnInfo(name = "parentFolderId") val parentFolderId: String?,
  @ColumnInfo(name = "name") val name: String,
  @ColumnInfo(name = "normalizedName") val normalizedName: String,
  @ColumnInfo(name = "color") val color: String?,
  @ColumnInfo(name = "icon") val icon: String?,
  @ColumnInfo(name = "sortOrder") val sortOrder: Int,
  @ColumnInfo(name = "isSystem") val isSystem: Boolean,
  @ColumnInfo(name = "defaultUploadSourceId") val defaultUploadSourceId: String?,
  @ColumnInfo(name = "createdAt") val createdAt: Long,
  @ColumnInfo(name = "updatedAt") val updatedAt: Long,
)
