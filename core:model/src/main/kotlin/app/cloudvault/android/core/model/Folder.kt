package app.cloudvault.android.core.model

data class Folder(
  val folderId: String,
  val parentId: String?,
  val name: String,
  val color: String?,
  val icon: String?,
  val createdAt: Long,
)
