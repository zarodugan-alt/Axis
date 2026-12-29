package app.cloudvault.android.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "transfer",
  primaryKeys = ["localTransferId"],
  foreignKeys = [
    ForeignKey(
      entity = StorageSourceEntity::class,
      parentColumns = ["localSourceId"],
      childColumns = ["sourceId"],
      onDelete = ForeignKey.SET_NULL
    ),
    ForeignKey(
      entity = CloudItemEntity::class,
      parentColumns = ["localItemId"],
      childColumns = ["itemId"],
      onDelete = ForeignKey.SET_NULL
    )
  ],
  indices = [
    Index(value = ["direction"]),
    Index(value = ["state"]),
    Index(value = ["itemId"]),
    Index(value = ["retryAfter"]),
  ]
)
data class TransferEntity(
  @ColumnInfo(name = "localTransferId") val localTransferId: String,
  @ColumnInfo(name = "workspaceId") val workspaceId: String,
  @ColumnInfo(name = "sourceId") val sourceId: String?,
  @ColumnInfo(name = "itemId") val itemId: String?,
  @ColumnInfo(name = "direction") val direction: String,
  @ColumnInfo(name = "state") val state: String,
  @ColumnInfo(name = "stagingPath") val stagingPath: String?,
  @ColumnInfo(name = "sourceUri") val sourceUri: String?,
  @ColumnInfo(name = "destinationUri") val destinationUri: String?,
  @ColumnInfo(name = "originalFileName") val originalFileName: String,
  @ColumnInfo(name = "mimeType") val mimeType: String,
  @ColumnInfo(name = "sizeBytes") val sizeBytes: Long,
  @ColumnInfo(name = "sha256") val sha256: String?,
  @ColumnInfo(name = "transferredBytes") val transferredBytes: Long,
  @ColumnInfo(name = "destinationChatId") val destinationChatId: Long?,
  @ColumnInfo(name = "outgoingMessageId") val outgoingMessageId: Int?,
  @ColumnInfo(name = "finalMessageId") val finalMessageId: Long?,
  @ColumnInfo(name = "tdlibFileId") val tdlibFileId: Long?,
  @ColumnInfo(name = "appUploadId") val appUploadId: String?,
  @ColumnInfo(name = "attempts") val attempts: Int,
  @ColumnInfo(name = "retryAfter") val retryAfter: Long?,
  @ColumnInfo(name = "error") val error: String?,
  @ColumnInfo(name = "createdAt") val createdAt: Long,
  @ColumnInfo(name = "updatedAt") val updatedAt: Long,
)
