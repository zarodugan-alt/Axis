package app.cloudvault.android.core.model

/**
 * Direction of a transfer.
 */
enum class TransferDirection { UPLOAD, DOWNLOAD }

/**
 * Durable transfer state. Transitions are validated by
 * [app.cloudvault.android.domain.TransferCoordinator].
 */
enum class TransferState {
  QUEUED, STAGING, WAITING_FOR_NETWORK, UPLOADING, DOWNLOADING, FINALIZING,
  PAUSED, STOPPING, COMPLETED, FAILED, CANCELLED, RECONCILING,
}

/**
 * A durable transfer record. Created before any file I/O so that uploads and
 * downloads survive process death and can be reconciled on restart.
 */
data class Transfer(
  val id: String, // local UUID
  val workspaceId: String,
  val sourceId: String?,
  val itemId: String?,
  val direction: TransferDirection,
  val state: TransferState,
  val stagingPath: String?, // app-private staged file path
  val sourceUri: String?, // SAF content URI for selection/export
  val destinationUri: String?, // SAF destination URI for export
  val originalFileName: String,
  val mimeType: String,
  val sizeBytes: Long,
  val sha256: String?,
  val transferredBytes: Long,
  val destinationChatId: Long?,
  val outgoingMessageId: Int?, // TDLib temporary outgoing message ID
  val finalMessageId: Long?, // TDLib final message ID after send success
  val tdlibFileId: Long?,
  val appUploadId: String?,
  val attempts: Int,
    val retryAfter: Long?,
  val error: String?, // sanitized only
  val createdAt: Long,
  val updatedAt: Long,
)
