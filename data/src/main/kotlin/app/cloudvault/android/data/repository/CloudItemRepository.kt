package app.cloudvault.android.data.repository

import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.CloudItemDao
import app.cloudvault.android.core.database.dao.FolderItemDao
import app.cloudvault.android.core.database.dao.ItemTagDao
import app.cloudvault.android.core.database.dao.TagDao
import app.cloudvault.android.core.database.entity.CloudItemEntity
import app.cloudvault.android.core.database.entity.FolderItemEntity
import app.cloudvault.android.core.database.entity.ItemTagEntity
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.ItemAvailability
import app.cloudvault.android.core.model.MediaType
import app.cloudvault.android.domain.CloudItemUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Repository for indexed cloud items. Upserts are idempotent based on Telegram
 * chat/message identity; edits refresh captions/files while preserving folder
 * and tag membership.
 */
class CloudItemRepository(
  private val cloudItemDao: CloudItemDao,
  private val folderItemDao: FolderItemDao,
  @Suppress("unused") private val tagDao: TagDao,
  private val itemTagDao: ItemTagDao,
  @Suppress("unused") private val db: AppDatabase,
) : CloudItemUseCase {

  override fun sourceItems(sourceId: String): Flow<List<CloudItem>> = flow {
    emit(cloudItemDao.findBySource(sourceId).map(::toDomain))
  }

  override fun folderItems(folderId: String): Flow<List<CloudItem>> = flow {
    val memberships = folderItemDao.findByFolder(folderId)
    val items = memberships.mapNotNull { m -> cloudItemDao.findById(m.itemId)?.let(::toDomain) }
    emit(items)
  }

  override fun search(query: String, mediaType: MediaType?): Flow<List<CloudItem>> = flow {
    val results = cloudItemDao.search(query, mediaType?.name, 50, 0)
    emit(results.map(::toDomain))
  }

  override fun item(itemId: String): Flow<CloudItem?> = flow {
    emit(cloudItemDao.findById(itemId)?.let(::toDomain))
  }

  override suspend fun setAvailability(itemId: String, availability: ItemAvailability) {
    cloudItemDao.setAvailability(itemId, availability.name)
  }

  override suspend fun setFolderMembership(itemId: String, folderId: String, add: Boolean) {
    if (add) {
      folderItemDao.addToFolder(
        FolderItemEntity(
          folderId = folderId,
          itemId = itemId,
          addedAt = System.currentTimeMillis(),
        ),
      )
    } else {
      folderItemDao.remove(folderId, itemId)
    }
  }

  override suspend fun setTag(itemId: String, tagId: String, add: Boolean) {
    if (add) {
      itemTagDao.insert(
        ItemTagEntity(
          itemId = itemId,
          tagId = tagId,
          addedAt = System.currentTimeMillis(),
        ),
      )
    } else {
      itemTagDao.remove(itemId, tagId)
    }
  }

  private fun toDomain(entity: CloudItemEntity): CloudItem = CloudItem(
    id = entity.localItemId,
    workspaceId = entity.workspaceId,
    sourceId = entity.sourceId,
    telegramChatId = entity.telegramChatId,
    telegramMessageId = entity.telegramMessageId,
    mediaAlbumId = entity.mediaAlbumId,
    mediaType = runCatching { MediaType.valueOf(entity.itemKind) }.getOrDefault(MediaType.OTHER),
    originalFileName = entity.originalFileName,
    displayName = entity.displayName,
    extension = entity.extension ?: "",
    mimeType = entity.mimeType ?: "application/octet-stream",
    sizeBytes = entity.sizeBytes,
    caption = entity.caption,
    messageDate = entity.messageDate,
    editDate = entity.editDate,
    durationSeconds = entity.durationSeconds,
    width = entity.width,
    height = entity.height,
    tdlibFileId = entity.tdlibFileId,
    remoteFileId = entity.remoteFileId,
    remoteUniqueId = entity.remoteUniqueId,
    thumbnailFileId = entity.thumbnailFileId,
    localFilePath = entity.localFilePath,
    thumbnailCachePath = entity.thumbnailCachePath,
    appUploadId = entity.appUploadId,
    sha256 = entity.sha256,
    availability = runCatching { ItemAvailability.valueOf(entity.availability) }
      .getOrDefault(ItemAvailability.AVAILABLE),
    createdAt = entity.createdAt,
    updatedAt = entity.updatedAt,
    lastVerifiedAt = entity.lastVerifiedAt,
  )
}
