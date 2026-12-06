package app.cloudvault.android.domain

import app.cloudvault.android.core.model.Transfer
import app.cloudvault.android.core.model.TransferState
import kotlinx.coroutines.flow.Flow

/**
 * Use case: uploads, downloads, and reconciliations (durable transfer records).
 */
interface TransferUseCase {

  /** All transfers for the workspace. */
  fun transfers(): Flow<List<Transfer>>

  /** Stage a SAF content URI and upload it as an uncompressed Telegram document to [sourceId]. */
  suspend fun uploadFromUri(
    sourceId: String,
    sourceUri: String,
    caption: String? = null,
  ): String

  /** Create an upload transfer record before any file I/O. */
  suspend fun createUpload(
    sourceId: String,
    fileName: String,
    mimeType: String,
    sizeBytes: Long,
    stagingPath: String,
    destinationChatId: Long,
  ): String // transferId

  /** Create and start a download transfer record (optional SAF destinationUri). */
  suspend fun createDownload(
    itemId: String,
    destinationUri: String = "",
  ): String // transferId

  /** Update transfer progress. */
  suspend fun updateProgress(
    transferId: String,
    state: TransferState,
    transferredBytes: Long,
  )

  /** Cancel a transfer. */
  suspend fun cancel(transferId: String)

  /** Retry a failed transfer. */
  suspend fun retry(transferId: String)

  /** Reconcile pending transfers after process death. */
  suspend fun reconcilePending()

  /**
   * Ensures [itemId] is playable on this device and returns its local path.
   *
   * Streams to disk on first play using the bounded media cache; subsequent plays
   * are instant. Returns null when the item has no remote copy to fetch.
   */
  suspend fun ensurePlayable(itemId: String): String?
}
