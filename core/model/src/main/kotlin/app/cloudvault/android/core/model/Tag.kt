package app.cloudvault.android.core.model

data class Tag(
  val id: String, // local UUID
  val workspaceId: String,
  val name: String,
  val normalizedName: String,
  val color: String?,
  val createdAt: Long,
)

data class ItemTag(
  val itemId: String,
  val tagId: String,
  val addedAt: Long,
)
