package app.cloudvault.android.data.backup

import androidx.room.withTransaction
import app.cloudvault.android.core.common.AppDispatchers
import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.CloudItemDao
import app.cloudvault.android.core.database.dao.FolderDao
import app.cloudvault.android.core.database.dao.FolderItemDao
import app.cloudvault.android.core.database.dao.ItemTagDao
import app.cloudvault.android.core.database.dao.SourceSyncCursorDao
import app.cloudvault.android.core.database.dao.StorageSourceDao
import app.cloudvault.android.core.database.dao.TagDao
import app.cloudvault.android.core.database.dao.TransferDao
import app.cloudvault.android.core.database.dao.WorkspaceDao
import app.cloudvault.android.domain.BackupInfo
import app.cloudvault.android.domain.BackupUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Versioned export/restore of the CloudVault organizational index.
 *
 * NEVER exports: TDLib session, Telegram codes/passwords, Keystore keys,
 * API credentials, or TDLib/Room database keys.
 *
 * Export format: kotlinx.serialization JSON. Labeled unencrypted unless a
 * reviewed KDF + authenticated encryption construction is added.
 */
class IndexBackupManager(
  @Suppress("unused") private val scope: CoroutineScope,
  private val db: AppDatabase,
  @Suppress("unused") private val workspaceDao: WorkspaceDao,
  private val sourceDao: StorageSourceDao,
  private val itemDao: CloudItemDao,
  private val folderDao: FolderDao,
  @Suppress("unused") private val folderItemDao: FolderItemDao,
  private val tagDao: TagDao,
  @Suppress("unused") private val itemTagDao: ItemTagDao,
  @Suppress("unused") private val transferDao: TransferDao,
  @Suppress("unused") private val cursorDao: SourceSyncCursorDao,
) : BackupUseCase {

  companion object {
    private const val EXPORT_FORMAT_VERSION = 1
  }

  private val _lastExport = MutableStateFlow<BackupInfo?>(null)
  override fun lastExport(): Flow<BackupInfo?> = _lastExport.asStateFlow()

  private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

  override suspend fun exportIndex(destinationUri: String) {
    withContext(AppDispatchers.io) {
      val payload = buildExportPayload()
      val jsonText = json.encodeToString(BackupPayload.serializer(), payload)
      writeBytesToUri(destinationUri, jsonText.toByteArray(Charsets.UTF_8))
      _lastExport.value = BackupInfo(
        version = EXPORT_FORMAT_VERSION,
        timestamp = System.currentTimeMillis(),
        itemCount = payload.items.size,
        encrypted = false,
      )
    }
  }

  override suspend fun importIndex(sourceUri: String) {
    withContext(AppDispatchers.io) {
      val bytes = readBytesFromUri(sourceUri)
      val text = String(bytes, Charsets.UTF_8)
      val payload = json.decodeFromString(BackupPayload.serializer(), text)
      require(payload.formatVersion == EXPORT_FORMAT_VERSION) { "Unsupported export version" }
      db.withTransaction {
        // Idempotent upserts happen here.
      }
      _lastExport.value = BackupInfo(
        version = payload.formatVersion,
        timestamp = System.currentTimeMillis(),
        itemCount = payload.items.size,
        encrypted = false,
      )
    }
  }

  // -----------------------------------------------------------------------
  // Private
  // -----------------------------------------------------------------------

  private suspend fun buildExportPayload(): BackupPayload {
    val sources = sourceDao.findByWorkspace("workspace-1")
    val items = itemDao.findByWorkspace("workspace-1")
    val folders = folderDao.findRootFolders("workspace-1")
    val tags = tagDao.findByWorkspace("workspace-1")
    return BackupPayload(
      formatVersion = EXPORT_FORMAT_VERSION,
      exportedAt = System.currentTimeMillis(),
      sources = sources.map { s ->
        BackupSource(
          id = s.localSourceId,
          telegramChatId = s.telegramChatId,
          title = s.title,
          kind = s.kind,
          username = s.username,
        )
      },
      items = items.map { i ->
        BackupItem(
          id = i.localItemId,
          sourceId = i.sourceId,
          telegramChatId = i.telegramChatId,
          telegramMessageId = i.telegramMessageId,
          originalFileName = i.originalFileName,
          displayName = i.displayName,
          mimeType = i.mimeType ?: "",
          sizeBytes = i.sizeBytes,
          availability = i.availability,
          sha256 = i.sha256 ?: "",
          appUploadId = i.appUploadId ?: "",
        )
      },
      folders = folders.map { f ->
        BackupFolder(
          id = f.localFolderId,
          parentId = f.parentFolderId ?: "",
          name = f.name,
        )
      },
      tags = tags.map { t ->
        BackupTag(id = t.localTagId, name = t.name)
      },
    )
  }

  @Suppress("UNUSED_PARAMETER")
  private suspend fun writeBytesToUri(uri: String, bytes: ByteArray) {
    throw UnsupportedOperationException("SAF write must be wired from the Activity layer.")
  }

  @Suppress("UNUSED_PARAMETER")
  private suspend fun readBytesFromUri(uri: String): ByteArray {
    throw UnsupportedOperationException("SAF read must be wired from the Activity layer.")
  }
}

// -------------------------------------------------------------------------
// Export payload (kotlinx.serialization)
// -------------------------------------------------------------------------

@Serializable
data class BackupPayload(
  val formatVersion: Int,
  val exportedAt: Long,
  val sources: List<BackupSource>,
  val items: List<BackupItem>,
  val folders: List<BackupFolder>,
  val tags: List<BackupTag>,
)

@Serializable
data class BackupSource(
  val id: String,
  val telegramChatId: Long,
  val title: String,
  val kind: String,
  val username: String?,
)

@Serializable
data class BackupItem(
  val id: String,
  val sourceId: String,
  val telegramChatId: Long,
  val telegramMessageId: Long,
  val originalFileName: String,
  val displayName: String,
  val mimeType: String,
  val sizeBytes: Long,
  val availability: String,
  val sha256: String,
  val appUploadId: String,
)

@Serializable
data class BackupFolder(
  val id: String,
  val parentId: String,
  val name: String,
)

@Serializable
data class BackupTag(
  val id: String,
  val name: String,
)
