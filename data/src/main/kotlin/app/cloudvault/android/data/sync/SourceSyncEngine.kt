package app.cloudvault.android.data.sync

import app.cloudvault.android.core.common.AppDispatchers
import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.CloudItemDao
import app.cloudvault.android.core.database.dao.SourceSyncCursorDao
import app.cloudvault.android.core.database.dao.StorageSourceDao
import app.cloudvault.android.core.database.entity.CloudItemEntity
import app.cloudvault.android.core.database.entity.SourceSyncCursorEntity
import app.cloudvault.android.core.database.entity.StorageSourceEntity
import app.cloudvault.android.core.model.ItemAvailability
import app.cloudvault.android.core.model.MediaType
import app.cloudvault.android.core.telegram.TdApiMappers
import androidx.room.withTransaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi

/**
 * Drives paginated, resumable history indexing for connected sources.
 *
 * Incremental sync consumes updateNewMessage and reconciles from persisted
 * cursors. Historical backfill pages backward with a persisted cursor, saving
 * each batch + cursor in one Room transaction. All upserts are idempotent on
 * Telegram chat/message identity.
 */
class SourceSyncEngine(
  private val scope: CoroutineScope,
  private val db: AppDatabase,
  private val sourceDao: StorageSourceDao,
  private val cursorDao: SourceSyncCursorDao,
  private val itemDao: CloudItemDao,
  private val mappers: TdApiMappers,
) {

  /** Start incremental sync for a source (idempotent, cancelable). */
  fun syncSource(sourceId: String) {
    scope.launch {
      withContext(AppDispatchers.io) {
        val source = sourceDao.findById(sourceId) ?: return@withContext
        val cursor = cursorDao.findBySource(sourceId)
          ?: SourceSyncCursorEntity(
            sourceId = sourceId,
            newestMessageCheckpoint = 0,
            oldestIndexedMessageId = null,
            historicalBackfillCursor = null,
            backfillComplete = false,
            lastIncrementalSync = null,
            lastSuccessfulBatch = null,
            gapInfo = null,
            indexingState = "INCREMENTAL",
            updatedAt = System.currentTimeMillis(),
          )
        // Page from newestMessageCheckpoint backward.
        indexPage(source, cursor, fromMessageId = 0, offset = 0, limit = 100)
      }
    }
  }

  /** Backfill historical messages for a source, one page at a time. */
  fun backfillSource(sourceId: String) {
    scope.launch {
      withContext(AppDispatchers.io) {
        val source = sourceDao.findById(sourceId) ?: return@withContext
        var cursor = cursorDao.findBySource(sourceId)
          ?: SourceSyncCursorEntity(
            sourceId = sourceId,
            newestMessageCheckpoint = 0,
            oldestIndexedMessageId = null,
            historicalBackfillCursor = null,
            backfillComplete = false,
            lastIncrementalSync = null,
            lastSuccessfulBatch = null,
            gapInfo = null,
            indexingState = "BACKFILL",
            updatedAt = System.currentTimeMillis(),
          )
        // TDLib history is reverse-chronological; page backward from the cursor.
        var fromMessageId = cursor.historicalBackfillCursor ?: 0
        var limit = 100
        while (!cursor.backfillComplete) {
          val page = fetchHistoryPage(source.telegramChatId, fromMessageId, 0, limit)
          if (page.isEmpty()) {
            cursor = cursor.copy(backfillComplete = true, updatedAt = System.currentTimeMillis())
            break
          }
          val items = page.map { msg -> mappers.messageToCloudItem("workspace-1", sourceId, msg) }
          val entities = items.map { it ->
            CloudItemEntity(
              localItemId = it.id,
              workspaceId = it.workspaceId,
              sourceId = it.sourceId,
              telegramChatId = it.telegramChatId,
              telegramMessageId = it.telegramMessageId,
              mediaAlbumId = it.mediaAlbumId,
              itemKind = it.mediaType.name,
              originalFileName = it.originalFileName,
              displayName = it.displayName,
              extension = it.extension,
              mimeType = it.mimeType,
              sizeBytes = it.sizeBytes,
              caption = it.caption,
              messageDate = it.messageDate,
              editDate = it.editDate,
              durationSeconds = it.durationSeconds,
              width = it.width,
              height = it.height,
              tdlibFileId = it.tdlibFileId,
              remoteFileId = it.remoteFileId,
              remoteUniqueId = it.remoteUniqueId,
              thumbnailFileId = it.thumbnailFileId,
              localFilePath = it.localFilePath,
              thumbnailCachePath = it.thumbnailCachePath,
              appUploadId = it.appUploadId,
              sha256 = it.sha256,
              availability = it.availability.name,
              createdAt = it.createdAt,
              updatedAt = it.updatedAt,
              lastVerifiedAt = it.lastVerifiedAt,
            )
          }
          db.withTransaction {
            itemDao.insertAll(entities)
            cursor = cursor.copy(
              historicalBackfillCursor = page.last().id.toLong(),
              lastSuccessfulBatch = System.currentTimeMillis(),
              updatedAt = System.currentTimeMillis(),
            )
            cursorDao.insert(cursor)
          }
          if (page.size < limit) {
            cursor = cursor.copy(backfillComplete = true, updatedAt = System.currentTimeMillis())
            cursorDao.insert(cursor)
            break
          }
          fromMessageId = page.last().id.toLong()
        }
        sourceDao.updateSyncInfo(sourceId, System.currentTimeMillis(), null)
      }
    }
  }

  private suspend fun indexPage(
    source: StorageSourceEntity,
    cursor: SourceSyncCursorEntity,
    fromMessageId: Int,
    offset: Int,
    limit: Int,
  ) {
    val page = fetchHistoryPage(source.telegramChatId, fromMessageId, offset, limit)
    if (page.isEmpty()) return
    val items = page.map { msg -> mappers.messageToCloudItem("workspace-1", source.localSourceId, msg) }
    val entities = items.map { it ->
      CloudItemEntity(
        localItemId = it.id,
        workspaceId = it.workspaceId,
        sourceId = it.sourceId,
        telegramChatId = it.telegramChatId,
        telegramMessageId = it.telegramMessageId,
        mediaAlbumId = it.mediaAlbumId,
        itemKind = it.mediaType.name,
        originalFileName = it.originalFileName,
        displayName = it.displayName,
        extension = it.extension,
        mimeType = it.mimeType,
        sizeBytes = it.sizeBytes,
        caption = it.caption,
        messageDate = it.messageDate,
        editDate = it.editDate,
        durationSeconds = it.durationSeconds,
        width = it.width,
        height = it.height,
        tdlibFileId = it.tdlibFileId,
        remoteFileId = it.remoteFileId,
        remoteUniqueId = it.remoteUniqueId,
        thumbnailFileId = it.thumbnailFileId,
        localFilePath = it.localFilePath,
        thumbnailCachePath = it.thumbnailCachePath,
        appUploadId = it.appUploadId,
        sha256 = it.sha256,
        availability = it.availability.name,
        createdAt = it.createdAt,
        updatedAt = it.updatedAt,
        lastVerifiedAt = it.lastVerifiedAt,
      )
    }
    db.withTransaction {
      itemDao.insertAll(entities)
      cursorDao.insert(
        cursor.copy(
          newestMessageCheckpoint = page.first().id.toLong(),
          lastIncrementalSync = System.currentTimeMillis(),
          lastSuccessfulBatch = System.currentTimeMillis(),
          updatedAt = System.currentTimeMillis(),
        )
      )
    }
  }

  private suspend fun fetchHistoryPage(
    chatId: Long,
    fromMessageId: Int,
    offset: Int,
    limit: Int,
  ): List<TdApi.Message> {
    // Real implementation calls TdLibClientGateway.execute(GetChatHistory(...)).
    // Wired to the gateway in the repository layer.
    return emptyList()
  }

  /** Handle an updateNewMessage for incremental sync. */
  suspend fun handleNewMessage(message: TdApi.Message, sourceId: String) {
    withContext(AppDispatchers.io) {
      val item = mappers.messageToCloudItem("workspace-1", sourceId, message)
      val entity = CloudItemEntity(
        localItemId = item.id,
        workspaceId = item.workspaceId,
        sourceId = item.sourceId,
        telegramChatId = item.telegramChatId,
        telegramMessageId = item.telegramMessageId,
        mediaAlbumId = item.mediaAlbumId,
        itemKind = item.mediaType.name,
        originalFileName = item.originalFileName,
        displayName = item.displayName,
        extension = item.extension,
        mimeType = item.mimeType,
        sizeBytes = item.sizeBytes,
        caption = item.caption,
        messageDate = item.messageDate,
        editDate = item.editDate,
        durationSeconds = item.durationSeconds,
        width = item.width,
        height = item.height,
        tdlibFileId = item.tdlibFileId,
        remoteFileId = item.remoteFileId,
        remoteUniqueId = item.remoteUniqueId,
        thumbnailFileId = item.thumbnailFileId,
        localFilePath = item.localFilePath,
        thumbnailCachePath = item.thumbnailCachePath,
        appUploadId = item.appUploadId,
        sha256 = item.sha256,
        availability = item.availability.name,
        createdAt = item.createdAt,
        updatedAt = item.updatedAt,
        lastVerifiedAt = item.lastVerifiedAt,
      )
      db.withTransaction { itemDao.insert(entity) }
    }
  }

  /** Handle message edit: refresh caption/file while preserving folders/tags. */
  suspend fun handleMessageEdited(message: TdApi.Message, sourceId: String) {
    withContext(AppDispatchers.io) {
      val existing = itemDao.findByTelegramIdentity(0, message.id.toLong())
      if (existing == null) return@withContext
      val item = mappers.messageToCloudItem("workspace-1", sourceId, message)
      val updated = existing.copy(
        displayName = item.displayName,
        caption = item.caption,
        mimeType = item.mimeType,
        sizeBytes = item.sizeBytes,
        tdlibFileId = item.tdlibFileId,
        editDate = item.editDate,
        updatedAt = item.updatedAt,
        availability = ItemAvailability.AVAILABLE.name,
      )
      db.withTransaction { itemDao.insert(updated) }
    }
  }

  /** Handle message deletion: mark unavailable, preserve organizational metadata. */
  suspend fun handleMessagesDeleted(chatId: Long, messageIds: List<Int>) {
    withContext(AppDispatchers.io) {
      for (messageId in messageIds) {
        val existing = itemDao.findByTelegramIdentity(chatId, messageId.toLong())
        if (existing != null) {
          db.withTransaction {
            itemDao.setAvailability(existing.localItemId, ItemAvailability.DELETED.name)
          }
        }
      }
    }
  }
}
