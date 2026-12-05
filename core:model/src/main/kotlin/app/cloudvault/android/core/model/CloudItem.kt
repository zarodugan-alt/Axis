package app.cloudvault.android.core.model

data class CloudItem(
  val itemId: String,
  val sourceId: String,
  val title: String,
  val description: String?,
  val mediaType: MediaType,
  val fileName: String?,
  val mimeType: String?,
  val sizeBytes: Long,
  val availability: ItemAvailability,
  val timestamp: Long,
  val folderIds: Set<String> = emptySet(),
  val tagIds: Set<String> = emptySet(),
)
