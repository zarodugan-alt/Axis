package app.cloudvault.android.core.model

/**
 * A Telegram channel used as a storage source. CloudVault distinguishes two
 * kinds of sources; they are never conflated.
 */
sealed class SourceKind {
  /** Private channel created by or designated for CloudVault. Writable. */
  object OwnedStorage : SourceKind()
  /** External public/private channel available to the account. Read-only. */
  object ExternalSource : SourceKind()
}

/**
 * App-owned model for a connected storage source. Converted from TDLib chat
 * objects in [app.cloudvault.android.core.telegram].
 */
data class StorageSource(
  val id: String, // local UUID
  val workspaceId: String,
  val telegramChatId: Long,
  val title: String,
  val normalizedTitle: String,
  val kind: SourceKind,
  val username: String?,
  val description: String?,
  val photoFileId: Long?,
  val isConnected: Boolean,
  val isWritable: Boolean,
  val hasProtectedContent: Boolean,
  val syncMode: SyncMode,
  val lastSuccessfulSync: Long?,
  val lastError: String?, // sanitized only
  val createdAt: Long,
  val updatedAt: Long,
) {
  fun isOwned(): Boolean = kind is SourceKind.OwnedStorage
  fun isExternal(): Boolean = kind is SourceKind.ExternalSource
}

/**
 * How a source is synchronized.
 */
enum class SyncMode {
  /** Index new messages only (incremental). */
  INCREMENTAL_ONLY,
  /** Index new messages and backfill available history. */
  FULL_HISTORY,
  /** Paused; no sync. */
  PAUSED,
}

/**
 * App-owned media classification. Converted from TDLib message content types.
 */
enum class MediaType {
  PHOTO, VIDEO, DOCUMENT, AUDIO, ARCHIVE, ANIMATION, VOICE, VIDEO_NOTE, OTHER, UNSUPPORTED
}

/**
 * Availability of a cloud item's underlying file.
 */
enum class ItemAvailability {
  AVAILABLE, PENDING, MISSING, DELETED, UNSUPPORTED
}

/**
 * A single indexed file/message. Converted from TDLib message objects.
 * Telegram chat/message identity is retained for refresh/resync.
 */
data class CloudItem(
  val id: String, // local UUID
  val workspaceId: String,
  val sourceId: String,
  val telegramChatId: Long,
  val telegramMessageId: Long,
  val mediaAlbumId: String?,
  val mediaType: MediaType,
  val originalFileName: String,
  val displayName: String,
  val extension: String,
    val mimeType: String,
  val sizeBytes: Long,
  val caption: String?,
  val messageDate: Long,
  val editDate: Long?,
  val durationSeconds: Long?,
  val width: Int?,
  val height: Int?,
  val tdlibFileId: Long?, // refreshable runtime identifier, not a primary key
  val remoteFileId: String?,
  val remoteUniqueId: String?,
  val thumbnailFileId: Long?,
  val localFilePath: String?, // downloaded copy path, nullable
  val thumbnailCachePath: String?,
  val appUploadId: String?, // cv1:<uuid> marker for owned-channel uploads
  val sha256: String?,
  val availability: ItemAvailability,
  val createdAt: Long,
  val updatedAt: Long,
  val lastVerifiedAt: Long?,
)
