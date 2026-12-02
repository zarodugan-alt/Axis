package app.cloudvault.android.data.repository

import app.cloudvault.android.core.common.AppDispatchers
import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.TransferDao
import app.cloudvault.android.core.model.Transfer
import app.cloudvault.android.core.model.TransferDirection
import app.cloudvault.android.core.model.TransferState
import app.cloudvault.android.domain.TransferUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Repository for durable transfer records (uploads/downloads). Records are
 * created before any file I/O so uploads/downloads survive process death and
 * can be reconciled on restart.
 */
class TransferRepository(private val transferDao: TransferDao) : TransferUseCase {

  override fun transfers(): Flow<List<Transfer>> = flow {
    emit(transferDao.findByWorkspace("workspace-1"))
  }

  override suspend fun createUpload(
    sourceId: String,
    fileName: String,
    mimeType: String,
    sizeBytes: Long,
    stagingPath: String,
    destinationChatId: Long,
  ): String {
    val id = java.util.UUID.randomUUID().toString()
    val now = System.currentTimeMillis()
    val entity = app.cloudvault.android.core.database.entity.TransferEntity(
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
    val id = java.util.UUID.randomUUID().toString()
    val now = System.currentTimeMillis()
    val entity = app.cloudvault.android.core.database.entity.TransferEntity(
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
    // Cancellation via TDLib cancelDownloadFile where applicable.
  }

  override suspend fun retry(transferId: String) {
    // Reschedule with backoff.
  }

  override suspend fun reconcilePending() {
    // Inspect persisted outgoing messages; reconcile without blindly resending.
  }
}
