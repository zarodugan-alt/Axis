package app.cloudvault.android.data.transfer

import android.content.Context
import android.net.Uri
import app.cloudvault.android.core.common.AppDispatchers
import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.CloudItemDao
import app.cloudvault.android.core.database.dao.StorageSourceDao
import app.cloudvault.android.core.database.dao.TransferDao
import app.cloudvault.android.core.database.entity.CloudItemEntity
import app.cloudvault.android.core.database.entity.TransferEntity
import app.cloudvault.android.core.model.ItemAvailability
import app.cloudvault.android.core.model.MediaType
import app.cloudvault.android.core.model.Transfer
import app.cloudvault.android.core.model.TransferDirection
import app.cloudvault.android.core.model.TransferState
import app.cloudvault.android.data.cache.VaultCacheManager
import app.cloudvault.android.data.gateway.TdLibClientGateway
import app.cloudvault.android.data.gateway.TdLibException
import app.cloudvault.android.data.vault.LocalVault
import app.cloudvault.android.domain.TransferUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi
import java.io.File
import java.util.UUID

/**
 * Real upload/download pipeline.
 *
 * Upload: SAF URI -> app-private staging (+SHA-256) -> durable transfer row ->
 * TDLib `SendMessage(InputMessageDocument)` -> progress from `UpdateFile` ->
 * completion from `UpdateMessageSendSucceeded`, which also indexes the new item.
 *
 * Download: TDLib `DownloadFile` -> progress from `UpdateFile` -> copy local file
 * to a SAF destination when the user picked one -> item marked as cached.
 *
 * Every transfer row is created before any file I/O so transfers survive process
 * death and are reconciled without blind resends.
 */
class TransferCoordinator(
  @Suppress("unused") private val context: Context,
  private val scope: CoroutineScope,
  private val db: AppDatabase,
  private val transferDao: TransferDao,
  private val itemDao: CloudItemDao,
  private val sourceDao: StorageSourceDao,
  private val staging: FileStagingStore,
  private val cache: VaultCacheManager,
  private val gateway: TdLibClientGateway = TdLibClientGateway.getInstance(),
) : TransferUseCase {

  private val fileTransfers = HashMap<Long, String>() // tdlib fileId -> transferId
  private val pendingByMessageId = HashMap<Long, String>() // outgoing messageId -> transferId

  init {
    scope.launch(AppDispatchers.io) {
      gateway.updates.collect { update -> handleUpdate(update) }
    }
    scope.launch(AppDispatchers.io) {
      runCatching { LocalVault.ensure(db) }
      staging.pruneStaging()
    }
  }

  override fun transfers(): Flow<List<Transfer>> =
    transferDao.observeByWorkspace(LocalVault.WORKSPACE_ID)
      .map { list -> list.map(::toDomain) }

  // -------------------------------------------------------------------------
  // Upload
  // -------------------------------------------------------------------------

  override suspend fun uploadFromUri(
    sourceId: String,
    sourceUri: String,
    caption: String?,
  ): String = withContext(AppDispatchers.io) {
    LocalVault.ensure(db)
    val source = sourceDao.findById(sourceId)
      ?: throw IllegalStateException("Unknown destination channel")
    val staged = staging.stageFromUri(Uri.parse(sourceUri))
      ?: throw IllegalStateException("Could not read the selected file")

    val now = System.currentTimeMillis()
    val transferId = UUID.randomUUID().toString()
    transferDao.insert(
      TransferEntity(
        localTransferId = transferId,
        workspaceId = LocalVault.WORKSPACE_ID,
        sourceId = source.localSourceId,
        itemId = null,
        direction = TransferDirection.UPLOAD.name,
        state = TransferState.STAGING.name,
        stagingPath = staged.path,
        sourceUri = sourceUri,
        destinationUri = null,
        originalFileName = staged.displayName,
        mimeType = staged.mimeType,
        sizeBytes = staged.sizeBytes,
        sha256 = staged.sha256,
        transferredBytes = 0,
        destinationChatId = source.telegramChatId,
        outgoingMessageId = null,
        finalMessageId = null,
        tdlibFileId = null,
        appUploadId = null,
        attempts = 0,
        retryAfter = null,
        error = null,
        createdAt = now,
        updatedAt = now,
      ),
    )
    startUpload(transferId, caption)
    transferId
  }

  private suspend fun startUpload(transferId: String, caption: String?) {
    val transfer = transferDao.findById(transferId) ?: return
    val source = transfer.sourceId?.let { sourceDao.findById(it) }
    val stagedPath = transfer.stagingPath
    if (source == null || stagedPath == null || !File(stagedPath).exists()) {
      transferDao.failTransfer(
        transferId,
        TransferState.FAILED.name,
        "Staged file is no longer available",
        System.currentTimeMillis(),
      )
      return
    }

    // Local vault: no Telegram round-trip, index the file directly.
    if (source.telegramChatId == LocalVault.CHAT_ID) {
      val itemId = indexUploadedItem(transfer, source.localSourceId, LocalVault.CHAT_ID, 0L, stagedPath)
      transferDao.insert(
        transfer.copy(
          state = TransferState.COMPLETED.name,
          itemId = itemId,
          transferredBytes = transfer.sizeBytes,
          updatedAt = System.currentTimeMillis(),
        ),
      )
      return
    }

    transferDao.updateProgress(transferId, TransferState.UPLOADING.name, 0, System.currentTimeMillis())
    runCatching {
      val message = gateway.execute(
        TdApi.SendMessage(
          source.telegramChatId,
          null,
          null,
          null,
          null,
          TdApi.InputMessageDocument(
            TdApi.InputDocument(TdApi.InputFileLocal(stagedPath), null, false),
            TdApi.FormattedText(caption.orEmpty(), emptyArray()),
          ),
        ),
      )
      message.content?.let { content ->
        val fileId = documentFileId(content)
        if (fileId != null) {
          synchronized(fileTransfers) {
            fileTransfers[fileId.toLong()] = transferId
            pendingByMessageId[message.id] = transferId
          }
          transferDao.insert(
            (transferDao.findById(transferId) ?: transfer).copy(
              tdlibFileId = fileId.toLong(),
              outgoingMessageId = message.id.toInt(),
              updatedAt = System.currentTimeMillis(),
            ),
          )
        } else {
          onUploadMessageSucceeded(message, transferId)
        }
      }
    }.onFailure { err ->
      transferDao.failTransfer(
        transferId,
        TransferState.FAILED.name,
        sanitize(err),
        System.currentTimeMillis(),
      )
    }
  }

  private suspend fun onUploadMessageSucceeded(message: TdApi.Message, transferId: String) {
    val transfer = transferDao.findById(transferId) ?: return
    val source = transfer.sourceId?.let { sourceDao.findById(it) } ?: return
    val itemId = indexUploadedItem(transfer, source.localSourceId, message.chatId, message.id, transfer.stagingPath)
    transferDao.insert(
      transfer.copy(
        state = TransferState.COMPLETED.name,
        itemId = itemId,
        finalMessageId = message.id,
        transferredBytes = transfer.sizeBytes,
        updatedAt = System.currentTimeMillis(),
      ),
    )
  }

  private suspend fun indexUploadedItem(
    transfer: TransferEntity,
    sourceId: String,
    chatId: Long,
    messageId: Long,
    storedPath: String?,
  ): String {
    val existing = if (messageId > 0L) itemDao.findByTelegramIdentity(chatId, messageId) else null
    val itemId = existing?.localItemId ?: UUID.randomUUID().toString()
    val name = transfer.originalFileName.ifBlank { "upload" }
    val ext = name.substringAfterLast('.', "").lowercase()
    val mediaType = classify(ext, transfer.mimeType)
    val now = System.currentTimeMillis()
    itemDao.insert(
      CloudItemEntity(
        localItemId = itemId,
        workspaceId = transfer.workspaceId,
        sourceId = sourceId,
        telegramChatId = chatId,
        telegramMessageId = messageId,
        mediaAlbumId = null,
        itemKind = mediaType.name,
        originalFileName = name,
        displayName = name,
        extension = ext.ifBlank { null },
        mimeType = transfer.mimeType,
        sizeBytes = transfer.sizeBytes,
        caption = null,
        messageDate = now,
        editDate = null,
        durationSeconds = null,
        width = null,
        height = null,
        tdlibFileId = transfer.tdlibFileId,
        remoteFileId = null,
        remoteUniqueId = null,
        thumbnailFileId = null,
        localFilePath = storedPath,
        thumbnailCachePath = null,
        appUploadId = transfer.appUploadId,
        sha256 = transfer.sha256,
        availability = ItemAvailability.AVAILABLE.name,
        createdAt = now,
        updatedAt = now,
        lastVerifiedAt = now,
      ),
    )
    return itemId
  }

  // -------------------------------------------------------------------------
  // Download
  // -------------------------------------------------------------------------

  override suspend fun createDownload(itemId: String, destinationUri: String): String =
    withContext(AppDispatchers.io) {
      val item = itemDao.findById(itemId) ?: throw IllegalStateException("Item not found")
      val now = System.currentTimeMillis()
      val transferId = UUID.randomUUID().toString()
      transferDao.insert(
        TransferEntity(
          localTransferId = transferId,
          workspaceId = item.workspaceId,
          sourceId = item.sourceId,
          itemId = item.localItemId,
          direction = TransferDirection.DOWNLOAD.name,
          state = TransferState.QUEUED.name,
          stagingPath = null,
          sourceUri = null,
          destinationUri = destinationUri.takeIf { it.isNotBlank() },
          originalFileName = item.originalFileName,
          mimeType = item.mimeType ?: "application/octet-stream",
          sizeBytes = item.sizeBytes,
          sha256 = item.sha256,
          transferredBytes = 0,
          destinationChatId = item.telegramChatId,
          outgoingMessageId = null,
          finalMessageId = item.telegramMessageId,
          tdlibFileId = item.tdlibFileId,
          appUploadId = item.appUploadId,
          attempts = 0,
          retryAfter = null,
          error = null,
          createdAt = now,
          updatedAt = now,
        ),
      )
      startDownload(transferId, item)
      transferId
    }

  override suspend fun ensurePlayable(itemId: String): String? = withContext(AppDispatchers.io) {
    // Never record a user-visible transfer: playback caching is a cache fill, not
    // an export. It is evictable and does not appear in the Transfers screen.
    val item = itemDao.findById(itemId) ?: return@withContext null
    val local = item.localFilePath
    if (local != null && File(local).exists()) return@withContext local
    cache.prepareForPlayback(refreshItemReference(item))
  }

  private suspend fun startDownload(transferId: String, item: CloudItemEntity) {
    val localPath = item.localFilePath
    if (localPath != null && File(localPath).exists()) {
      finalizeDownload(transferId, localPath, item.sizeBytes.coerceAtLeast(File(localPath).length()))
      return
    }
    if (item.telegramChatId == LocalVault.CHAT_ID || item.tdlibFileId == null) {
      transferDao.failTransfer(
        transferId,
        TransferState.FAILED.name,
        "This item has no downloadable copy yet",
        System.currentTimeMillis(),
      )
      return
    }
    transferDao.updateProgress(transferId, TransferState.DOWNLOADING.name, 0, System.currentTimeMillis())
    runCatching {
      // File references embedded in an old message can expire. Refresh the item
      // from Telegram first so the download uses a live reference, then fall back
      // to the cached id if the refresh fails (e.g. still offline).
      val fresh = refreshItemReference(item)
      val fileId = fresh.tdlibFileId ?: return@runCatching
      synchronized(fileTransfers) { fileTransfers[fileId] = transferId }
      val path = cache.prepareForPlayback(fresh)
      if (path != null) {
        finalizeDownload(transferId, path, fresh.sizeBytes.coerceAtLeast(File(path).length()))
      } else {
        transferDao.failTransfer(
          transferId,
          TransferState.FAILED.name,
          "Telegram did not return the file. Try again later.",
          System.currentTimeMillis(),
        )
      }
    }.onFailure { err ->
      transferDao.failTransfer(transferId, TransferState.FAILED.name, sanitize(err), System.currentTimeMillis())
    }
  }

  /**
   * Re-fetches [item] from Telegram to obtain a non-expired file reference.
   * Returns the stored item unchanged when the message is already gone or the
   * call fails, so a stale reference still has a chance to work.
   */
  private suspend fun refreshItemReference(item: CloudItemEntity): CloudItemEntity {
    if (item.telegramMessageId <= 0L) return item
    return runCatching {
      val message = gateway.execute(TdApi.GetMessage(item.telegramChatId, item.telegramMessageId))
      if (message == null) return@runCatching item
      val content = message.content ?: return@runCatching item
      val fileId = documentFileId(content)?.toLong() ?: return@runCatching item
      if (fileId == item.tdlibFileId) return@runCatching item
      itemDao.updateFileId(item.localItemId, fileId)
      item.copy(tdlibFileId = fileId)
    }.getOrDefault(item)
  }

  private suspend fun finalizeDownload(transferId: String, localPath: String, size: Long) {
    val transfer = transferDao.findById(transferId) ?: return
    val destination = transfer.destinationUri
    if (!destination.isNullOrBlank()) {
      staging.writeToUri(localPath, destination)
    }
    transfer.itemId?.let { itemId ->
      itemDao.updateLocalPath(itemId, localPath, System.currentTimeMillis())
    }
    transferDao.insert(
      transfer.copy(
        state = TransferState.COMPLETED.name,
        transferredBytes = size,
        updatedAt = System.currentTimeMillis(),
      ),
    )
  }

  // -------------------------------------------------------------------------
  // Progress / lifecycle
  // -------------------------------------------------------------------------

  private suspend fun handleUpdate(update: TdApi.Object) {
    when (update) {
      is TdApi.UpdateFile -> {
        val transferId = synchronized(fileTransfers) { fileTransfers[update.file.id.toLong()] } ?: return
        val transfer = transferDao.findById(transferId) ?: return
        val downloaded = update.file.local.downloadedSize.coerceAtLeast(0)
        val state = when (transfer.direction) {
          TransferDirection.DOWNLOAD.name -> TransferState.DOWNLOADING.name
          else -> TransferState.UPLOADING.name
        }
        transferDao.updateProgress(transferId, state, downloaded, System.currentTimeMillis())
      }
      is TdApi.UpdateMessageSendSucceeded -> {
        val resolvedId = synchronized(fileTransfers) {
          fileTransfers.entries.firstOrNull { entry ->
            pendingByMessageId[update.oldMessageId] == entry.value
          }?.value
        } ?: return
        val transfer = transferDao.findById(resolvedId) ?: return
        if (transfer.direction != TransferDirection.UPLOAD.name) return
        if (transfer.destinationChatId != update.message.chatId) return
        onUploadMessageSucceeded(update.message, resolvedId)
      }
      is TdApi.UpdateMessageSendFailed -> {
        val transferId = synchronized(fileTransfers) {
          fileTransfers.entries.firstOrNull { entry ->
            pendingByMessageId[update.oldMessageId] == entry.value
          }?.value
        } ?: return
        transferDao.failTransfer(
          transferId,
          TransferState.FAILED.name,
          update.error?.message?.take(140) ?: "Upload failed",
          System.currentTimeMillis(),
        )
      }
      else -> Unit
    }
  }

  override suspend fun createUpload(
    sourceId: String,
    fileName: String,
    mimeType: String,
    sizeBytes: Long,
    stagingPath: String,
    destinationChatId: Long,
  ): String = withContext(AppDispatchers.io) {
    val now = System.currentTimeMillis()
    val id = UUID.randomUUID().toString()
    transferDao.insert(
      TransferEntity(
        localTransferId = id,
        workspaceId = LocalVault.WORKSPACE_ID,
        sourceId = sourceId,
        itemId = null,
        direction = TransferDirection.UPLOAD.name,
        state = TransferState.QUEUED.name,
        stagingPath = stagingPath,
        sourceUri = null,
        destinationUri = null,
        originalFileName = fileName,
        mimeType = mimeType,
        sizeBytes = sizeBytes,
        sha256 = null,
        transferredBytes = 0,
        destinationChatId = destinationChatId,
        outgoingMessageId = null,
        finalMessageId = null,
        tdlibFileId = null,
        appUploadId = null,
        attempts = 0,
        retryAfter = null,
        error = null,
        createdAt = now,
        updatedAt = now,
      ),
    )
    id
  }

  override suspend fun updateProgress(
    transferId: String,
    state: TransferState,
    transferredBytes: Long,
  ) {
    withContext(AppDispatchers.io) {
      transferDao.updateProgress(transferId, state.name, transferredBytes, System.currentTimeMillis())
    }
  }

  override suspend fun cancel(transferId: String) {
    withContext(AppDispatchers.io) {
      val transfer = transferDao.findById(transferId) ?: return@withContext
      val fileId = transfer.tdlibFileId?.toInt()
      runCatching {
        if (fileId != null) {
          if (transfer.direction == TransferDirection.UPLOAD.name) {
            gateway.execute(TdApi.CancelPreliminaryUploadFile(fileId))
          } else {
            gateway.execute(TdApi.CancelDownloadFile(fileId, false))
          }
        }
      }
      transferDao.failTransfer(
        transferId,
        TransferState.CANCELLED.name,
        "Cancelled",
        System.currentTimeMillis(),
      )
      if (transfer.state == TransferState.STAGING.name) {
        staging.deleteStaged(transfer.stagingPath)
      }
    }
  }

  override suspend fun retry(transferId: String) {
    withContext(AppDispatchers.io) {
      val transfer = transferDao.findById(transferId) ?: return@withContext
      if (transfer.state != TransferState.FAILED.name &&
        transfer.state != TransferState.CANCELLED.name
      ) {
        return@withContext
      }
      val retried = transfer.copy(
        state = TransferState.QUEUED.name,
        attempts = transfer.attempts + 1,
        error = null,
        transferredBytes = 0,
        updatedAt = System.currentTimeMillis(),
      )
      transferDao.insert(retried)
      when (transfer.direction) {
        TransferDirection.UPLOAD.name -> startUpload(transferId, null)
        else -> {
          val item = transfer.itemId?.let { itemDao.findById(it) }
          if (item != null) startDownload(transferId, item)
        }
      }
    }
  }

  override suspend fun reconcilePending() {
    withContext(AppDispatchers.io) {
      LocalVault.ensure(db)
      transferDao.findActiveTransfers().forEach { transfer ->
        when (transfer.state) {
          TransferState.STAGING.name, TransferState.QUEUED.name -> {
            if (transfer.direction == TransferDirection.UPLOAD.name) {
              startUpload(transfer.localTransferId, null)
            } else {
              transfer.itemId?.let { itemId ->
                itemDao.findById(itemId)?.let { startDownload(transfer.localTransferId, it) }
              }
            }
          }
          TransferState.UPLOADING.name -> {
            // A send may already have been accepted; only resend when staging
            // still exists and no final message was recorded.
            if (transfer.finalMessageId == null && transfer.stagingPath != null) {
              startUpload(transfer.localTransferId, null)
            }
          }
          TransferState.DOWNLOADING.name -> {
            transfer.itemId?.let { itemId ->
              itemDao.findById(itemId)?.let { startDownload(transfer.localTransferId, it) }
            }
          }
          TransferState.RECONCILING.name -> transferDao.failTransfer(
            transfer.localTransferId,
            TransferState.FAILED.name,
            "Transfer could not be resumed",
            System.currentTimeMillis(),
          )
          else -> Unit
        }
      }
    }
  }

  suspend fun failTransfer(transferId: String, error: String) {
    withContext(AppDispatchers.io) {
      transferDao.failTransfer(
        transferId,
        TransferState.FAILED.name,
        error,
        System.currentTimeMillis(),
      )
    }
  }

  private fun documentFileId(content: TdApi.MessageContent): Int? = when (content) {
    is TdApi.MessageDocument -> content.document?.document?.id
    is TdApi.MessagePhoto -> content.photo?.sizes?.maxByOrNull { it.width.toLong() * it.height.toLong() }?.photo?.id
    is TdApi.MessageVideo -> content.video?.video?.id
    is TdApi.MessageAudio -> content.audio?.audio?.id
    is TdApi.MessageAnimation -> content.animation?.animation?.id
    is TdApi.MessageVoiceNote -> content.voiceNote?.voice?.id
    is TdApi.MessageVideoNote -> content.videoNote?.video?.id
    else -> null
  }

  private fun classify(extension: String, mime: String): MediaType = when {
    mime.startsWith("image/") -> MediaType.PHOTO
    mime.startsWith("video/") -> MediaType.VIDEO
    mime.startsWith("audio/") -> MediaType.AUDIO
    extension in setOf("zip", "rar", "7z", "tar", "gz", "bz2", "xz") -> MediaType.ARCHIVE
    else -> MediaType.DOCUMENT
  }

  private fun sanitize(err: Throwable): String = when (err) {
    is TdLibException -> err.message.take(140)
    else -> err.message?.take(140) ?: "Transfer failed"
  }

  companion object {
    fun toDomain(entity: TransferEntity): Transfer = Transfer(
      id = entity.localTransferId,
      workspaceId = entity.workspaceId,
      sourceId = entity.sourceId,
      itemId = entity.itemId,
      direction = runCatching { TransferDirection.valueOf(entity.direction) }
        .getOrDefault(TransferDirection.DOWNLOAD),
      state = runCatching { TransferState.valueOf(entity.state) }
        .getOrDefault(TransferState.QUEUED),
      stagingPath = entity.stagingPath,
      sourceUri = entity.sourceUri,
      destinationUri = entity.destinationUri,
      originalFileName = entity.originalFileName,
      mimeType = entity.mimeType,
      sizeBytes = entity.sizeBytes,
      sha256 = entity.sha256,
      transferredBytes = entity.transferredBytes,
      destinationChatId = entity.destinationChatId,
      outgoingMessageId = entity.outgoingMessageId,
      finalMessageId = entity.finalMessageId,
      tdlibFileId = entity.tdlibFileId,
      appUploadId = entity.appUploadId,
      attempts = entity.attempts,
      retryAfter = entity.retryAfter,
      error = entity.error,
      createdAt = entity.createdAt,
      updatedAt = entity.updatedAt,
    )
  }
}
