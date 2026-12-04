package app.cloudvault.android.data.repository

import app.cloudvault.android.core.database.dao.TransferDao
import app.cloudvault.android.core.database.entity.TransferEntity
import app.cloudvault.android.core.model.Transfer
import app.cloudvault.android.core.model.TransferDirection
import app.cloudvault.android.core.model.TransferState
import app.cloudvault.android.domain.TransferUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID

/**
 * Repository for durable transfer records (uploads/downloads). Records are
 * created before any file I/O so uploads/downloads survive process death and
 * can be reconciled on restart.
 */
class TransferRepository(private val transferDao: TransferDao) : TransferUseCase {

  override fun transfers(): Flow<List<Transfer>> = flow {
    emit(transferDao.findByWorkspace("workspace-1").map(::toDomain))
  }

  override suspend fun createUpload(
    sourceId: String,
    fileName: String,
    mimeType: String,
    sizeBytes: Long,
    stagingPath: String,
    destinationChatId: Long,
  ): String {
    val id = UUID.randomUUID().toString()
    val now = System.currentTimeMillis()
    val entity = TransferEntity(
      localTransferId = id,
      workspaceId = "workspace-1",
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
    )
    transferDao.insert(entity)
    return id
  }

  override suspend fun createDownload(itemId: String, destinationUri: String): String {
    val id = UUID.randomUUID().toString()
    val now = System.currentTimeMillis()
    val entity = TransferEntity(
      localTransferId = id,
      workspaceId = "workspace-1",
      sourceId = null,
      itemId = itemId,
      direction = TransferDirection.DOWNLOAD.name,
      state = TransferState.QUEUED.name,
      stagingPath = null,
      sourceUri = null,
      destinationUri = destinationUri,
      originalFileName = "",
      mimeType = "",
      sizeBytes = 0,
      sha256 = null,
      transferredBytes = 0,
      destinationChatId = null,
      outgoingMessageId = null,
      finalMessageId = null,
      tdlibFileId = null,
      appUploadId = null,
      attempts = 0,
      retryAfter = null,
      error = null,
      createdAt = now,
      updatedAt = now,
    )
    transferDao.insert(entity)
    return id
  }

  override suspend fun updateProgress(
    transferId: String,
    state: TransferState,
    transferredBytes: Long,
  ) {
    transferDao.updateProgress(transferId, state.name, transferredBytes, System.currentTimeMillis())
  }

  override suspend fun cancel(transferId: String) {
    val existing = transferDao.findById(transferId) ?: return
    transferDao.updateProgress(
      transferId,
      TransferState.CANCELLED.name,
      existing.transferredBytes,
      System.currentTimeMillis(),
    )
  }

  override suspend fun retry(transferId: String) {
    val existing = transferDao.findById(transferId) ?: return
    transferDao.updateProgress(
      transferId,
      TransferState.QUEUED.name,
      existing.transferredBytes,
      System.currentTimeMillis(),
    )
  }

  override suspend fun reconcilePending() {
    // Inspect persisted outgoing messages; reconcile without blindly resending.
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
