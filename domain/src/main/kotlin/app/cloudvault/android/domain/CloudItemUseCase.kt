package app.cloudvault.android.domain

import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.ItemAvailability
import app.cloudvault.android.core.model.MediaType
import app.cloudvault.android.core.model.Tag
import kotlinx.coroutines.flow.Flow

/**
 * Use case: browsing, searching, and organizing indexed cloud items.
 */
interface CloudItemUseCase {

  /** Stream of all indexed items in the active workspace. */
  fun allItems(): Flow<List<CloudItem>>

  /** Stream of items in a source. */
  fun sourceItems(sourceId: String): Flow<List<CloudItem>>

  /** Stream of items in a folder. */
  fun folderItems(folderId: String): Flow<List<CloudItem>>

  /** Stream of items tagged with [tagId]. */
  fun tagItems(tagId: String): Flow<List<CloudItem>>

  /** Search items across sources. */
  fun search(query: String, mediaType: MediaType?): Flow<List<CloudItem>>

  /** Get a single item. */
  fun item(itemId: String): Flow<CloudItem?>

  /** Observe folder IDs that contain this item. */
  fun itemFolderIds(itemId: String): Flow<Set<String>>

  /** Observe tags applied to this item. */
  fun itemTags(itemId: String): Flow<List<Tag>>

  /** Observe all workspace tags. */
  fun allTags(): Flow<List<Tag>>

  /** Create or fetch a tag by name and apply it to an item. */
  suspend fun createAndAssignTag(itemId: String, name: String, color: String? = null): Tag

  /** Mark an item available/missing/deleted. */
  suspend fun setAvailability(itemId: String, availability: ItemAvailability)

  /** Add/remove an item from a folder (does not touch Telegram messages). */
  suspend fun setFolderMembership(itemId: String, folderId: String, add: Boolean)

  /** Add/remove a tag on an item. */
  suspend fun setTag(itemId: String, tagId: String, add: Boolean)
}
