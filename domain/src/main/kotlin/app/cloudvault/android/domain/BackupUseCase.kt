package app.cloudvault.android.domain

import kotlinx.coroutines.flow.Flow

/**
 * Use case: versioned index export/restore (organizational metadata only,
 * never Telegram sessions or credentials).
 */
interface BackupUseCase {

  /** Export the organizational index to a SAF-selected URI. */
  suspend fun exportIndex(destinationUri: String)

  /** Import/restore the organizational index from a SAF-selected URI. */
  suspend fun importIndex(sourceUri: String)

  /** Last export metadata. */
  fun lastExport(): Flow<BackupInfo?>
}

data class BackupInfo(
  val version: Int,
  val timestamp: Long,
  val itemCount: Int,
  val encrypted: Boolean = false,
)
