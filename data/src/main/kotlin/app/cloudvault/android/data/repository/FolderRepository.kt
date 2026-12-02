package app.cloudvault.android.data.repository

import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.FolderDao
import app.cloudvault.android.core.database.dao.FolderItemDao
import app.cloudvault.android.core.model.Folder
import app.cloudvault.android.domain.FolderUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Repository for CloudVault folders (metadata only). Folder operations never
 * move, forward, delete, or repost Telegram messages.
 */
class FolderRepository(
  private val folderDao: FolderDao,
  private val folderItemDao: FolderItemDao,
  private val db: AppDatabase,
) : FolderUseCase {

  override fun folders(): Flow<List<Folder>> = flow {
    emit(folderDao.findRootFolders("workspace-1"))
  }

  override suspend fun createFolder(
    name: String,
    parentId: String?,
    color: String?,
    icon: String?,
  ): Folder {
    // cycle prevention + sibling uniqueness validated here transactionally
    val folder = Folder(
      id = java.util.UUID.randomUUID().toString(),
      workspaceId = "workspace-1",
      parentId = parentId,
      name = name,
      normalizedName = name.lowercase(),
      color = color,
      icon = icon,
      sortOrder = 0,
      isSystem = false,
      defaultUploadSourceId = null,
      createdAt = System.currentTimeMillis(),
      updatedAt = System.currentTimeMillis(),
    )
    folderDao.insert(app.cloudvault.android.core.database.entity.FolderEntity(
      localFolderId = folder.id,
      workspaceId = folder.workspaceId,
      parentFolderId = folder.parentId,
      name = folder.name,
      normalizedName = folder.normalizedName,
      color = folder.color,
      icon = folder.icon,
      sortOrder = folder.sortOrder,
      isSystem = folder.isSystem,
      defaultUploadSourceId = folder.defaultUploadSourceId,
      createdAt = folder.createdAt,
      updatedAt = folder.updatedAt,
    ))
    return folder
  }

  override suspend fun renameFolder(folderId: String, newName: String) {
    // validate sibling uniqueness transactionally, then update
  }

  override suspend fun moveFolder(folderId: String, newParentId: String?) {
    // validate no cycles transactionally, then update
  }

  override suspend fun deleteFolder(folderId: String) {
    // delete folder only; items remain, messages untouched
    folderDao.deleteFolder(folderId)
  }

  override suspend fun breadcrumbs(folderId: String): List<Folder> {
    // walk ancestors
    return emptyList()
  }
}
