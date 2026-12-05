package app.cloudvault.android.domain

import app.cloudvault.android.core.model.StorageSource
import app.cloudvault.android.core.model.SyncMode
import kotlinx.coroutines.flow.Flow

/**
 * Use case: managing storage sources (private storage channels + connected
 * external channels).
 */
interface SourceUseCase {

  /** All connected sources for the active workspace. */
  fun sources(): Flow<List<StorageSource>>

  /** Observe a single source by ID. */
  fun source(sourceId: String): Flow<StorageSource?>

  /** Create a new private storage channel. */
  suspend fun createStorageSource(title: String, description: String?): StorageSource

  /** Connect an existing channel by username, t.me link, or invite link. */
  suspend fun connectSource(identifier: String): StorageSource

  /** Set the sync mode for a source. */
  suspend fun setSyncMode(sourceId: String, mode: SyncMode)

  /** Request indexing of a source (incremental or full history). */
  suspend fun indexSource(sourceId: String)

  /** Request full historical backfill for a source. */
  suspend fun backfillSource(sourceId: String)

  /** Disconnect a source (does not delete the Telegram channel). */
  suspend fun disconnectSource(sourceId: String)

  /** Validate and normalize a channel identifier. */
  fun validateIdentifier(identifier: String): SourceIdentifier
}

/**
 * Parsed channel identifier.
 */
sealed class SourceIdentifier {
  object Invalid : SourceIdentifier()
  data class Username(val username: String) : SourceIdentifier()
  data class InviteLink(val link: String) : SourceIdentifier()
}
