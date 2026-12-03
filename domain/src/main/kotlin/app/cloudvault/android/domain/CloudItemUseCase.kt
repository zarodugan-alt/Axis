package app.cloudvault.android.domain

import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.ItemAvailability
import app.cloudvault.android.core.model.MediaType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.PagingSource

/**
 * Use case: browsing, searching, and organizing indexed cloud items.
 */
interface CloudItemUseCase {

  /** Paged stream of items in a source. */
  fun sourceItems(sourceId: String): Flow<List<CloudItem>>

  /** Paged stream of items in a folder. */
  fun folderItems(folderId: String): Flow<List<CloudItem>>

  /** Search items across sources (FTS). */
  fun search(query: String, mediaType: MediaType?): Flow<List<CloudItem>>

  /** Get a single item. */
  fun item(itemId: String): Flow<CloudItem?>

  /** Mark an item available/missing/deleted. */
  suspend fun setAvailability(itemId: String, availability: ItemAvailability)

  /** Add/remove an item from a folder (does not touch Telegram messages). */
  suspend fun setFolderMembership(itemId: String, folderId: String, add: Boolean)

  /** Add/remove a tag on an item. */
  suspend fun setTag(itemId: String, tagId: String, add: Boolean)
}
