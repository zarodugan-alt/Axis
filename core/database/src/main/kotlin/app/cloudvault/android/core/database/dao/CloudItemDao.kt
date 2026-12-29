package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.CloudItemEntity
import app.cloudvault.android.core.database.entity.FtsCloudItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CloudItemDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(item: CloudItemEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<CloudItemEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertFts(fts: FtsCloudItemEntity)

  @Query("SELECT * FROM cloud_item WHERE localItemId = :id")
  suspend fun findById(id: String): CloudItemEntity?

  @Query("SELECT * FROM cloud_item WHERE localItemId = :id")
  fun observeById(id: String): Flow<CloudItemEntity?>

  @Query("SELECT * FROM cloud_item WHERE workspaceId = :workspaceId ORDER BY messageDate DESC")
  suspend fun findByWorkspace(workspaceId: String): List<CloudItemEntity>

  @Query("SELECT * FROM cloud_item WHERE workspaceId = :workspaceId ORDER BY messageDate DESC")
  fun observeByWorkspace(workspaceId: String): Flow<List<CloudItemEntity>>

  @Query("SELECT * FROM cloud_item WHERE telegramChatId = :chatId AND telegramMessageId = :messageId")
  suspend fun findByTelegramIdentity(chatId: Long, messageId: Long): CloudItemEntity?

  @Query("SELECT * FROM cloud_item WHERE telegramChatId = :chatId AND sha256 = :sha256 LIMIT 1")
  suspend fun findByContentHashInChat(chatId: Long, sha256: String): CloudItemEntity?

  @Query("DELETE FROM cloud_item WHERE telegramChatId = :chatId AND telegramMessageId = :messageId")
  suspend fun deleteByTelegramIdentity(chatId: Long, messageId: Long)

  @Query("SELECT * FROM cloud_item WHERE sourceId = :sourceId ORDER BY messageDate DESC")
  suspend fun findBySource(sourceId: String): List<CloudItemEntity>

  @Query("SELECT * FROM cloud_item WHERE sourceId = :sourceId ORDER BY messageDate DESC")
  fun observeBySource(sourceId: String): Flow<List<CloudItemEntity>>

  @Query(
    """
    SELECT ci.* FROM cloud_item ci
    INNER JOIN folder_item fi ON fi.itemId = ci.localItemId
    WHERE fi.folderId = :folderId
    ORDER BY ci.messageDate DESC
    """,
  )
  fun observeByFolder(folderId: String): Flow<List<CloudItemEntity>>

  @Query(
    """
    SELECT ci.* FROM cloud_item ci
    INNER JOIN item_tag it ON it.itemId = ci.localItemId
    WHERE it.tagId = :tagId
    ORDER BY ci.messageDate DESC
    """,
  )
  fun observeByTag(tagId: String): Flow<List<CloudItemEntity>>

  @Query("DELETE FROM cloud_item WHERE localItemId = :id")
  suspend fun deleteById(id: String)

  @Query("UPDATE cloud_item SET availability = :availability WHERE localItemId = :id")
  suspend fun setAvailability(id: String, availability: String)

  @Query("UPDATE cloud_item SET tdlibFileId = :fileId WHERE localItemId = :id")
  suspend fun updateFileId(id: String, fileId: Long?)

  @Query("UPDATE cloud_item SET localFilePath = :localPath, updatedAt = :now WHERE localItemId = :id")
  suspend fun updateLocalPath(id: String, localPath: String?, now: Long)

  @Query("UPDATE cloud_item SET thumbnailCachePath = :thumbnailPath, updatedAt = :now WHERE localItemId = :id")
  suspend fun updateThumbnailCachePath(id: String, thumbnailPath: String?, now: Long)

  /**
   * Drops the local-copy pointer for every item backed by [path]. Used by cache
   * eviction, which deletes bytes that are always re-downloadable.
   */
  @Query("UPDATE cloud_item SET localFilePath = NULL, updatedAt = :now WHERE localFilePath = :path")
  suspend fun clearLocalPath(path: String, now: Long = System.currentTimeMillis())

  @Query(
    """
    SELECT * FROM cloud_item
    WHERE (
      :query = ''
      OR originalFileName LIKE '%' || :query || '%'
      OR displayName LIKE '%' || :query || '%'
      OR caption LIKE '%' || :query || '%'
    )
    AND (:itemKind IS NULL OR itemKind = :itemKind)
    ORDER BY messageDate DESC
    LIMIT :limit OFFSET :offset
    """,
  )
  suspend fun search(
    query: String,
    itemKind: String?,
    limit: Int,
    offset: Int,
  ): List<CloudItemEntity>

  @Query(
    """
    SELECT * FROM cloud_item
    WHERE (
      :query = ''
      OR originalFileName LIKE '%' || :query || '%'
      OR displayName LIKE '%' || :query || '%'
      OR caption LIKE '%' || :query || '%'
    )
    AND (:itemKind IS NULL OR itemKind = :itemKind)
    ORDER BY messageDate DESC
    LIMIT :limit
    """,
  )
  fun observeSearch(
    query: String,
    itemKind: String?,
    limit: Int,
  ): Flow<List<CloudItemEntity>>
}
