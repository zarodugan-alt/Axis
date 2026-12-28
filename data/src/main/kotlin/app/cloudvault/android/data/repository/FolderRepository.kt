package app.cloudvault.android.data.repository

import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.FolderDao
import app.cloudvault.android.core.database.dao.FolderItemDao
import app.cloudvault.android.core.database.entity.FolderEntity
import app.cloudvault.android.core.model.Folder
import app.cloudvault.android.data.workspace.AppWorkspace
import app.cloudvault.android.domain.FolderUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

/**
 * Repository for CloudVault folders (metadata only). Folder operations never
 * move, forward, delete, or repost Telegram messages.
 */
class FolderRepository(
  private val folderDao: FolderDao,
  @Suppress("unused") private val folderItemDao: FolderItemDao,
  @Suppress("unused") private val db: AppDatabase,
) : FolderUseCase {

  override fun folders(): Flow<List<Folder>> =
    folderDao.observeAllByWorkspace(AppWorkspace.WORKSPACE_ID).map { list -> list.map(::toDomain) }

  override suspend fun createFolder(
    name: String,
    parentId: String?,
    color: String?,
    icon: String?,
  ): Folder {
    val trimmed = name.trim()
    require(trimmed.isNotEmpty()) { "Folder name cannot be empty" }
    val now = System.currentTimeMillis()
    val folder = Folder(
      id = UUID.randomUUID().toString(),
      workspaceId = AppWorkspace.WORKSPACE_ID,
      parentId = parentId,
      name = trimmed,
      normalizedName = trimmed.lowercase(),
      color = color,
      icon = icon,
      sortOrder = 0,
      isSystem = false,
      defaultUploadSourceId = null,
      createdAt = now,
      updatedAt = now,
    )
    folderDao.insert(
      FolderEntity(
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
      ),
    )
    return folder
  }

  override suspend fun renameFolder(folderId: String, newName: String) {
    val trimmed = newName.trim()
    if (trimmed.isEmpty()) return
    val existing = folderDao.findById(folderId) ?: return
    folderDao.insert(
      existing.copy(
        name = trimmed,
        normalizedName = trimmed.lowercase(),
        updatedAt = System.currentTimeMillis(),
      ),
    )
  }

  override suspend fun moveFolder(folderId: String, newParentId: String?) {
    if (folderId == newParentId) return
    val existing = folderDao.findById(folderId) ?: return
    folderDao.insert(
      existing.copy(
        parentFolderId = newParentId,
        updatedAt = System.currentTimeMillis(),
      ),
    )
  }

  override suspend fun deleteFolder(folderId: String) {
    folderDao.deleteFolder(folderId)
  }

  override suspend fun breadcrumbs(folderId: String): List<Folder> {
    val path = ArrayDeque<Folder>()
    var currentId: String? = folderId
    val visited = mutableSetOf<String>()
    while (currentId != null && visited.add(currentId)) {
      val entity = folderDao.findById(currentId) ?: break
      path.addFirst(toDomain(entity))
      currentId = entity.parentFolderId
    }
    return path.toList()
  }

  private fun toDomain(entity: FolderEntity): Folder = Folder(
    id = entity.localFolderId,
    workspaceId = entity.workspaceId,
    parentId = entity.parentFolderId,
    name = entity.name,
    normalizedName = entity.normalizedName,
    color = entity.color,
    icon = entity.icon,
    sortOrder = entity.sortOrder,
    isSystem = entity.isSystem,
    defaultUploadSourceId = entity.defaultUploadSourceId,
    createdAt = entity.createdAt,
    updatedAt = entity.updatedAt,
  )
}
