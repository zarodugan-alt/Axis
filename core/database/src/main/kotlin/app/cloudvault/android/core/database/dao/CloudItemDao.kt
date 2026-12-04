package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.CloudItemEntity
import app.cloudvault.android.core.database.entity.FtsCloudItemEntity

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

  @Query("SELECT * FROM cloud_item WHERE workspaceId = :workspaceId")
  suspend fun findByWorkspace(workspaceId: String): List<CloudItemEntity>

  @Query("SELECT * FROM cloud_item WHERE telegramChatId = :chatId AND telegramMessageId = :messageId")
  suspend fun findByTelegramIdentity(chatId: Long, messageId: Long): CloudItemEntity?

  @Query("SELECT * FROM cloud_item WHERE sourceId = :sourceId ORDER BY messageDate DESC")
  suspend fun findBySource(sourceId: String): List<CloudItemEntity>

  @Query("DELETE FROM cloud_item WHERE localItemId = :id")
  suspend fun deleteById(id: String)

  @Query("UPDATE cloud_item SET availability = :availability WHERE localItemId = :id")
  suspend fun setAvailability(id: String, availability: String)

  @Query("UPDATE cloud_item SET tdlibFileId = :fileId WHERE localItemId = :id")
  suspend fun updateFileId(id: String, fileId: Long?)

  @Query(
    """
    SELECT * FROM cloud_item
    WHERE (
      originalFileName LIKE '%' || :query || '%'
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
}
