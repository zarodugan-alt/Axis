package app.cloudvault.android.core.model

/**
 * A CloudVault folder. Folders are CloudVault metadata only — they are NOT
 * Telegram chat folders and do not correspond to Telegram entities.
 */
data class Folder(
  val id: String, // local UUID
  val workspaceId: String,
  val parentId: String?, // nullable = root
  val name: String,
  val normalizedName: String,
  val color: String?,
  val icon: String?,
  val sortOrder: Int,
  val isSystem: Boolean,
  val defaultUploadSourceId: String?,
  val createdAt: Long,
  val updatedAt: Long,
)

/**
 * Membership between a folder and a cloud item (many-to-many).
 */
data class FolderItem(
  val folderId: String,
  val itemId: String,
  val addedAt: Long,
)
