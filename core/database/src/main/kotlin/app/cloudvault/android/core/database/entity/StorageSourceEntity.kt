package app.cloudvault.android.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "storage_source",
  primaryKeys = ["localSourceId"],
  foreignKeys = [
    ForeignKey(
      entity = WorkspaceEntity::class,
      parentColumns = ["localWorkspaceId"],
      childColumns = ["workspaceId"],
      onDelete = ForeignKey.CASCADE
    )
  ],
  indices = [
    Index(value = ["workspaceId", "telegramChatId"], unique = true),
    Index(value = ["workspaceId"]),
  ]
)
data class StorageSourceEntity(
  @ColumnInfo(name = "localSourceId") val localSourceId: String,
  @ColumnInfo(name = "workspaceId") val workspaceId: String,
  @ColumnInfo(name = "telegramChatId") val telegramChatId: Long,
  @ColumnInfo(name = "title") val title: String,
  @ColumnInfo(name = "normalizedTitle") val normalizedTitle: String,
  @ColumnInfo(name = "kind") val kind: String, // "OWNED_STORAGE" or "EXTERNAL_SOURCE"
  @ColumnInfo(name = "username") val username: String?,
  @ColumnInfo(name = "description") val description: String?,
  @ColumnInfo(name = "photoFileId") val photoFileId: Long?,
  @ColumnInfo(name = "isConnected") val isConnected: Boolean,
  @ColumnInfo(name = "isWritable") val isWritable: Boolean,
  @ColumnInfo(name = "hasProtectedContent") val hasProtectedContent: Boolean,
  @ColumnInfo(name = "syncMode") val syncMode: String,
  @ColumnInfo(name = "lastSuccessfulSync") val lastSuccessfulSync: Long?,
  @ColumnInfo(name = "lastError") val lastError: String?,
  @ColumnInfo(name = "createdAt") val createdAt: Long,
  @ColumnInfo(name = "updatedAt") val updatedAt: Long,
)
