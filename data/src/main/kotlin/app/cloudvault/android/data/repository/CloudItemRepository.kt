package app.cloudvault.android.data.repository

import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.CloudItemDao
import app.cloudvault.android.core.database.dao.FolderItemDao
import app.cloudvault.android.core.database.dao.ItemTagDao
import app.cloudvault.android.core.database.dao.TagDao
import app.cloudvault.android.core.database.entity.CloudItemEntity
import app.cloudvault.android.core.database.entity.FolderItemEntity
import app.cloudvault.android.core.database.entity.ItemTagEntity
import app.cloudvault.android.core.database.entity.TagEntity
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.ItemAvailability
import app.cloudvault.android.core.model.MediaType
import app.cloudvault.android.core.model.Tag
import app.cloudvault.android.data.workspace.AppWorkspace
import app.cloudvault.android.domain.CloudItemUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

/**
 * Repository for indexed cloud items, folders, and tags. Streams reactive Room
 * Flows so every screen updates immediately on sync, upload, download, or tag edits.
 */
class CloudItemRepository(
  private val cloudItemDao: CloudItemDao,
  private val folderItemDao: FolderItemDao,
  private val tagDao: TagDao,
  private val itemTagDao: ItemTagDao,
  @Suppress("unused") private val db: AppDatabase,
) : CloudItemUseCase {

  override fun allItems(): Flow<List<CloudItem>> =
    cloudItemDao.observeByWorkspace(AppWorkspace.WORKSPACE_ID).map { list ->
      list.filterNot(::isLegacyLocalItem).map(::toDomain)
    }

  override fun sourceItems(sourceId: String): Flow<List<CloudItem>> =
    cloudItemDao.observeBySource(sourceId).map { list -> list.filterNot(::isLegacyLocalItem).map(::toDomain) }

  override fun folderItems(folderId: String): Flow<List<CloudItem>> =
    cloudItemDao.observeByFolder(folderId).map { list -> list.filterNot(::isLegacyLocalItem).map(::toDomain) }

  override fun tagItems(tagId: String): Flow<List<CloudItem>> =
    cloudItemDao.observeByTag(tagId).map { list -> list.filterNot(::isLegacyLocalItem).map(::toDomain) }

  override fun search(query: String, mediaType: MediaType?): Flow<List<CloudItem>> =
    cloudItemDao.observeSearch(query.trim(), mediaType?.name, 200)
      .map { list -> list.filterNot(::isLegacyLocalItem).map(::toDomain) }

  override fun item(itemId: String): Flow<CloudItem?> =
    cloudItemDao.observeById(itemId).map { entity -> entity?.takeUnless(::isLegacyLocalItem)?.let(::toDomain) }

  private fun isLegacyLocalItem(entity: CloudItemEntity): Boolean =
    entity.sourceId == AppWorkspace.LEGACY_LOCAL_SOURCE_ID || entity.telegramChatId == 0L

  override fun itemFolderIds(itemId: String): Flow<Set<String>> =
    folderItemDao.observeByItem(itemId).map { list -> list.map { it.folderId }.toSet() }

  override fun itemTags(itemId: String): Flow<List<Tag>> =
    combine(
      itemTagDao.observeTagsForItem(itemId),
      tagDao.observeByWorkspace(AppWorkspace.WORKSPACE_ID),
    ) { itemTags, allTags ->
      val tagIds = itemTags.map { it.tagId }.toSet()
      allTags.filter { it.localTagId in tagIds }.map(::toTagDomain)
    }

  override fun allTags(): Flow<List<Tag>> =
    tagDao.observeByWorkspace(AppWorkspace.WORKSPACE_ID).map { list -> list.map(::toTagDomain) }

  override suspend fun createAndAssignTag(itemId: String, name: String, color: String?): Tag {
    val trimmed = name.trim().removePrefix("#")
    require(trimmed.isNotEmpty()) { "Tag name must not be empty" }
    val normalized = trimmed.lowercase()
    val existing = tagDao.findByWorkspace(AppWorkspace.WORKSPACE_ID).firstOrNull { it.normalizedName == normalized }
    val tagEntity = existing ?: TagEntity(
      localTagId = UUID.randomUUID().toString(),
      workspaceId = AppWorkspace.WORKSPACE_ID,
      name = trimmed,
      normalizedName = normalized,
      color = color,
      createdAt = System.currentTimeMillis(),
    ).also { tagDao.insert(it) }

    itemTagDao.insert(
      ItemTagEntity(
        itemId = itemId,
        tagId = tagEntity.localTagId,
        addedAt = System.currentTimeMillis(),
      ),
    )
    return toTagDomain(tagEntity)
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

  private fun toTagDomain(entity: TagEntity): Tag = Tag(
    id = entity.localTagId,
    workspaceId = entity.workspaceId,
    name = entity.name,
    normalizedName = entity.normalizedName,
    color = entity.color,
    createdAt = entity.createdAt,
  )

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
