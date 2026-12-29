package app.cloudvault.android.data.sync

import androidx.room.withTransaction
import app.cloudvault.android.core.common.AppDispatchers
import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.CloudItemDao
import app.cloudvault.android.core.database.dao.SourceSyncCursorDao
import app.cloudvault.android.core.database.dao.StorageSourceDao
import app.cloudvault.android.core.database.entity.CloudItemEntity
import app.cloudvault.android.core.database.entity.SourceSyncCursorEntity
import app.cloudvault.android.core.database.entity.StorageSourceEntity
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.ItemAvailability
import app.cloudvault.android.core.telegram.TdApiMappers
import app.cloudvault.android.data.gateway.TdLibClientGateway
import app.cloudvault.android.data.workspace.AppWorkspace
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi
import java.util.UUID

/**
 * Drives paginated, resumable history indexing and live message updates for connected sources.
 */
class SourceSyncEngine(
  private val scope: CoroutineScope,
  private val db: AppDatabase,
  private val sourceDao: StorageSourceDao,
  private val cursorDao: SourceSyncCursorDao,
  private val itemDao: CloudItemDao,
  private val mappers: TdApiMappers,
  private val gateway: TdLibClientGateway = TdLibClientGateway.getInstance(),
) {

  init {
    scope.launch(AppDispatchers.io) {
      gateway.updates.collect { update ->
        when (update) {
          is TdApi.UpdateNewMessage -> {
            val msg = update.message ?: return@collect
            // A pending outgoing message uses a temporary ID. TransferCoordinator
            // indexes its final server ID on UpdateMessageSendSucceeded; indexing
            // this optimistic copy as well made each upload appear twice.
            if (msg.isOutgoing && msg.sendingState != null) return@collect
            val src = sourceDao.findByChat(AppWorkspace.WORKSPACE_ID, msg.chatId)
            if (src != null && src.isConnected) {
              handleNewMessage(msg, src.localSourceId)
            }
          }
          is TdApi.UpdateMessageEdited -> {
            val src = sourceDao.findByChat(AppWorkspace.WORKSPACE_ID, update.chatId)
            if (src != null && src.isConnected) {
              runCatching {
                val msg = gateway.execute(TdApi.GetMessage(update.chatId, update.messageId))
                handleMessageEdited(msg, src.localSourceId)
              }
            }
          }
          is TdApi.UpdateDeleteMessages -> {
            if (update.isPermanent) {
              val ids = update.messageIds?.toList().orEmpty()
              if (ids.isNotEmpty()) {
                handleMessagesDeleted(update.chatId, ids)
              }
            }
          }
        }
      }
    }
  }

  /** Start incremental sync for a source (idempotent, cancelable). */
  fun syncSource(sourceId: String) {
    scope.launch(AppDispatchers.io) {
      runCatching {
        val source = sourceDao.findById(sourceId) ?: return@launch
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
        indexPage(source, cursor, fromMessageId = 0L, offset = 0, limit = 100)
        sourceDao.updateSyncInfo(sourceId, System.currentTimeMillis(), null)
      }.onFailure { err ->
        sourceDao.updateSyncInfo(sourceId, System.currentTimeMillis(), err.message?.take(120))
      }
    }
  }

  /** Backfill historical messages for a source, one page at a time. */
  fun backfillSource(sourceId: String) {
    scope.launch(AppDispatchers.io) {
      runCatching {
        val source = sourceDao.findById(sourceId) ?: return@launch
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
        var fromMessageId = cursor.historicalBackfillCursor ?: 0L
        val limit = 100
        var pagesFetched = 0
        while (!cursor.backfillComplete && pagesFetched < 25) {
          pagesFetched++
          val page = fetchHistoryPage(source.telegramChatId, fromMessageId, 0, limit)
          if (page.isEmpty()) {
            cursor = cursor.copy(backfillComplete = true, updatedAt = System.currentTimeMillis())
            cursorDao.insert(cursor)
            break
          }
          val now = System.currentTimeMillis()
          val entities = mapMessagesPreservingLocalIds(page, source.workspaceId, sourceId, now)
          db.withTransaction {
            itemDao.insertAll(entities)
            cursor = cursor.copy(
              historicalBackfillCursor = page.last().id,
              oldestIndexedMessageId = page.last().id,
              lastSuccessfulBatch = now,
              updatedAt = now,
            )
            cursorDao.insert(cursor)
          }
          if (page.size < 10) {
            cursor = cursor.copy(backfillComplete = true, updatedAt = System.currentTimeMillis())
            cursorDao.insert(cursor)
            break
          }
          fromMessageId = page.last().id
        }
        sourceDao.updateSyncInfo(sourceId, System.currentTimeMillis(), null)
      }.onFailure { err ->
        sourceDao.updateSyncInfo(sourceId, System.currentTimeMillis(), err.message?.take(120))
      }
    }
  }

  private suspend fun indexPage(
    source: StorageSourceEntity,
    cursor: SourceSyncCursorEntity,
    fromMessageId: Long,
    offset: Int,
    limit: Int,
  ) {
    val page = fetchHistoryPage(source.telegramChatId, fromMessageId, offset, limit)
    if (page.isEmpty()) return
    val now = System.currentTimeMillis()
    val entities = mapMessagesPreservingLocalIds(page, source.workspaceId, source.localSourceId, now)
    db.withTransaction {
      itemDao.insertAll(entities)
      cursorDao.insert(
        cursor.copy(
          newestMessageCheckpoint = page.first().id,
          lastIncrementalSync = now,
          lastSuccessfulBatch = now,
          updatedAt = now,
        ),
      )
    }
  }

  private suspend fun mapMessagesPreservingLocalIds(
    messages: List<TdApi.Message>,
    workspaceId: String,
    sourceId: String,
    now: Long,
  ): List<CloudItemEntity> {
    val out = ArrayList<CloudItemEntity>(messages.size)
    for (msg in messages) {
      val existing = itemDao.findByTelegramIdentity(msg.chatId, msg.id)
      val localId = existing?.localItemId ?: UUID.randomUUID().toString()
      val mapped = mappers.toCloudItem(
        message = msg,
        localId = localId,
        workspaceId = workspaceId,
        sourceId = sourceId,
        now = now,
      ) ?: continue
      out.add(
        toEntity(mapped).copy(
          localFilePath = existing?.localFilePath,
          thumbnailCachePath = existing?.thumbnailCachePath ?: mapped.thumbnailCachePath,
          sha256 = existing?.sha256 ?: mapped.sha256,
          createdAt = existing?.createdAt ?: now,
        ),
      )
    }
    return out
  }

  private suspend fun fetchHistoryPage(
    chatId: Long,
    fromMessageId: Long,
    offset: Int,
    limit: Int,
  ): List<TdApi.Message> {
    return runCatching {
      gateway.execute(TdApi.OpenChat(chatId))
      val firstBatch = gateway.execute(TdApi.GetChatHistory(chatId, fromMessageId, offset, limit, false))
      val list = firstBatch.messages?.filterNotNull().orEmpty()
      if (list.size <= 1 && fromMessageId == 0L) {
        val anchor = list.firstOrNull()?.id ?: 0L
        val secondBatch = gateway.execute(TdApi.GetChatHistory(chatId, anchor, 0, limit, false))
        (list + secondBatch.messages?.filterNotNull().orEmpty()).distinctBy { it.id }
      } else {
        list
      }
    }.getOrDefault(emptyList())
  }

  /** Handle an updateNewMessage for incremental sync. */
  suspend fun handleNewMessage(message: TdApi.Message, sourceId: String) {
    if (message.isOutgoing && message.sendingState != null) return
    withContext(AppDispatchers.io) {
      val existing = itemDao.findByTelegramIdentity(message.chatId, message.id)
      val now = System.currentTimeMillis()
      val item = mappers.toCloudItem(
        message = message,
        localId = existing?.localItemId ?: UUID.randomUUID().toString(),
        workspaceId = existing?.workspaceId ?: AppWorkspace.WORKSPACE_ID,
        sourceId = sourceId,
        now = now,
      ) ?: return@withContext
      db.withTransaction {
        itemDao.insert(
          toEntity(item).copy(
            localFilePath = existing?.localFilePath,
            thumbnailCachePath = existing?.thumbnailCachePath ?: item.thumbnailCachePath,
            sha256 = existing?.sha256 ?: item.sha256,
            createdAt = existing?.createdAt ?: now,
          ),
        )
      }
    }
  }

  /** Handle message edit: refresh caption/file while preserving folders/tags. */
  suspend fun handleMessageEdited(message: TdApi.Message, sourceId: String) {
    withContext(AppDispatchers.io) {
      val existing = itemDao.findByTelegramIdentity(message.chatId, message.id) ?: return@withContext
      val now = System.currentTimeMillis()
      val item = mappers.toCloudItem(
        message = message,
        localId = existing.localItemId,
        workspaceId = existing.workspaceId,
        sourceId = sourceId,
        now = now,
      ) ?: return@withContext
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
  suspend fun handleMessagesDeleted(chatId: Long, messageIds: List<Long>) {
    withContext(AppDispatchers.io) {
      for (messageId in messageIds) {
        val existing = itemDao.findByTelegramIdentity(chatId, messageId)
        if (existing != null) {
          db.withTransaction {
            itemDao.setAvailability(existing.localItemId, ItemAvailability.DELETED.name)
          }
        }
      }
    }
  }

  private fun toEntity(item: CloudItem): CloudItemEntity = CloudItemEntity(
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
}
