package app.cloudvault.android.core.model

data class Transfer(
  val transferId: String,
  val sourceId: String?,
  val itemId: String?,
  val fileName: String,
  val mimeType: String?,
  val sizeBytes: Long,
  val transferredBytes: Long,
  val state: TransferState,
  val stagingPath: String?,
  val destinationChatId: Long?,
  val destinationUri: String?,
  val createdAt: Long,
  val updatedAt: Long,
)
