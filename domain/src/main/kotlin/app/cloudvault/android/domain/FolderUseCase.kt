package app.cloudvault.android.domain

import app.cloudvault.android.core.model.Folder
import kotlinx.coroutines.flow.Flow

/**
 * Use case: CloudVault-only nested folders (metadata only, no Telegram
 * message mutation).
 */
interface FolderUseCase {

  /** All folders in the workspace (tree). */
  fun folders(): Flow<List<Folder>>

  /** Create a folder (optionally nested under a parent). */
  suspend fun createFolder(
    name: String,
    parentId: String?,
    color: String?,
    icon: String?,
  ): Folder

  /** Rename a folder (validates sibling name uniqueness). */
  suspend fun renameFolder(folderId: String, newName: String)

  /** Move a folder to a new parent (validates no cycles). */
  suspend fun moveFolder(folderId: String, newParentId: String?)

  /** Delete a folder (does not delete items or messages). */
  suspend fun deleteFolder(folderId: String)

  /** Breadcrumb path for a folder. */
  suspend fun breadcrumbs(folderId: String): List<Folder>
}
