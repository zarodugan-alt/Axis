package app.cloudvault.android.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
  tableName = "cloud_item",
  primaryKeys = ["localItemId"],
  foreignKeys = [
    ForeignKey(
      entity = StorageSourceEntity::class,
      parentColumns = ["localSourceId"],
      childColumns = ["sourceId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [
    Index(value = ["telegramChatId", "telegramMessageId"], unique = true),
    Index(value = ["sourceId"]),
    Index(value = ["itemKind"]),
    Index(value = ["availability"]),
    Index(value = ["appUploadId"]),
    Index(value = ["telegramChatId", "sha256"]),
  ],
)
data class CloudItemEntity(
  @ColumnInfo(name = "localItemId") val localItemId: String,
  @ColumnInfo(name = "workspaceId") val workspaceId: String,
  @ColumnInfo(name = "sourceId") val sourceId: String,
  @ColumnInfo(name = "telegramChatId") val telegramChatId: Long,
  @ColumnInfo(name = "telegramMessageId") val telegramMessageId: Long,
  @ColumnInfo(name = "mediaAlbumId") val mediaAlbumId: String?,
  @ColumnInfo(name = "itemKind") val itemKind: String,
  @ColumnInfo(name = "originalFileName") val originalFileName: String,
  @ColumnInfo(name = "displayName") val displayName: String,
  @ColumnInfo(name = "extension") val extension: String?,
  @ColumnInfo(name = "mimeType") val mimeType: String?,
  @ColumnInfo(name = "sizeBytes") val sizeBytes: Long,
  @ColumnInfo(name = "caption") val caption: String?,
  @ColumnInfo(name = "messageDate") val messageDate: Long,
  @ColumnInfo(name = "editDate") val editDate: Long?,
  @ColumnInfo(name = "durationSeconds") val durationSeconds: Long?,
  @ColumnInfo(name = "width") val width: Int?,
  @ColumnInfo(name = "height") val height: Int?,
  @ColumnInfo(name = "tdlibFileId") val tdlibFileId: Long?,
  @ColumnInfo(name = "remoteFileId") val remoteFileId: String?,
  @ColumnInfo(name = "remoteUniqueId") val remoteUniqueId: String?,
  @ColumnInfo(name = "thumbnailFileId") val thumbnailFileId: Long?,
  @ColumnInfo(name = "localFilePath") val localFilePath: String?,
  @ColumnInfo(name = "thumbnailCachePath") val thumbnailCachePath: String?,
  @ColumnInfo(name = "appUploadId") val appUploadId: String?,
  @ColumnInfo(name = "sha256") val sha256: String?,
  @ColumnInfo(name = "availability") val availability: String,
  @ColumnInfo(name = "createdAt") val createdAt: Long,
  @ColumnInfo(name = "updatedAt") val updatedAt: Long,
  @ColumnInfo(name = "lastVerifiedAt") val lastVerifiedAt: Long?,
)
