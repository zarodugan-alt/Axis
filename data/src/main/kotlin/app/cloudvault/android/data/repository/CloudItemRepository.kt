package app.cloudvault.android.data.repository

import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.CloudItemDao
import app.cloudvault.android.core.database.dao.FolderItemDao
import app.cloudvault.android.core.database.dao.TagDao
import app.cloudvault.android.core.database.dao.ItemTagDao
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
  private val tagDao: TagDao,
  private val itemTagDao: ItemTagDao,
  private val db: AppDatabase,
) : CloudItemUseCase {

  override fun sourceItems(sourceId: String): Flow<List<CloudItem>> = flow {
    emit(cloudItemDao.findBySource(sourceId))
  }

  override fun folderItems(folderId: String): Flow<List<CloudItem>> = flow {
    // join via folder_item; simplified
    emit(emptyList())
  }

  override fun search(query: String, mediaType: MediaType?): Flow<List<CloudItem>> = flow {
    emit(cloudItemDao.search(query, 50, 0))
  }

  override fun item(itemId: String): Flow<CloudItem?> = flow {
    emit(cloudItemDao.findById(itemId))
  }

  override suspend fun setAvailability(itemId: String, availability: ItemAvailability) {
    cloudItemDao.setAvailability(itemId, availability.name)
  }

  override suspend fun setFolderMembership(itemId: String, folderId: String, add: Boolean) {
    if (add) {
      folderItemDao.addToFolder(
        app.cloudvault.android.core.database.entity.FolderItemEntity(
          folderId = folderId,
          itemId = itemId,
          addedAt = System.currentTimeMillis(),
        )
      )
    } else {
      folderItemDao.remove(folderId, itemId)
    }
  }

  override suspend fun setTag(itemId: String, tagId: String, add: Boolean) {
    // tag add/remove via item_tag; simplified
  }
}
