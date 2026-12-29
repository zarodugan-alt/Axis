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
import app.cloudvault.android.core.database.entity.CloudItemEntity
import app.cloudvault.android.core.database.entity.FolderEntity
import app.cloudvault.android.core.database.entity.FolderItemEntity
import app.cloudvault.android.core.database.entity.ItemTagEntity
import app.cloudvault.android.core.database.entity.StorageSourceEntity
import app.cloudvault.android.core.database.entity.TagEntity
import app.cloudvault.android.core.database.entity.WorkspaceEntity
import app.cloudvault.android.data.transfer.FileStagingStore
import app.cloudvault.android.data.workspace.AppWorkspace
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
 */
class IndexBackupManager(
  @Suppress("unused") private val scope: CoroutineScope,
  private val db: AppDatabase,
  private val workspaceDao: WorkspaceDao,
  private val sourceDao: StorageSourceDao,
  private val itemDao: CloudItemDao,
  private val folderDao: FolderDao,
  private val folderItemDao: FolderItemDao,
  private val tagDao: TagDao,
  private val itemTagDao: ItemTagDao,
  @Suppress("unused") private val transferDao: TransferDao,
  @Suppress("unused") private val cursorDao: SourceSyncCursorDao,
  private val fileStore: FileStagingStore,
) : BackupUseCase {

  companion object {
    private const val EXPORT_FORMAT_VERSION = 1
  }

  private val _lastExport = MutableStateFlow<BackupInfo?>(null)
  override fun lastExport(): Flow<BackupInfo?> = _lastExport.asStateFlow()

  private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

  override suspend fun exportIndex(destinationUri: String) {
    withContext(AppDispatchers.io) {
      AppWorkspace.ensure(db)
      val payload = buildExportPayload()
      val jsonText = json.encodeToString(BackupPayload.serializer(), payload)
      fileStore.writeBytesToUri(destinationUri, jsonText.toByteArray(Charsets.UTF_8))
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
      AppWorkspace.ensure(db)
      val bytes = fileStore.readBytesFromUri(sourceUri)
      val text = String(bytes, Charsets.UTF_8)
      val payload = json.decodeFromString(BackupPayload.serializer(), text)
      require(payload.formatVersion == EXPORT_FORMAT_VERSION) { "Unsupported export version" }

      db.withTransaction {
        val now = System.currentTimeMillis()
        workspaceDao.insert(
          workspaceDao.findById(AppWorkspace.WORKSPACE_ID) ?: WorkspaceEntity(
            localWorkspaceId = AppWorkspace.WORKSPACE_ID,
            telegramUserId = 0L,
            credentialProfileId = "default",
            displayName = "Telegram Files",
            createdAt = now,
            updatedAt = now,
          ),
        )

        // Sources: restore only those that do not exist yet (never overwrite live).
        payload.sources.forEach { source ->
          if (sourceDao.findById(source.id) == null) {
            sourceDao.insert(
              StorageSourceEntity(
                localSourceId = source.id,
                workspaceId = AppWorkspace.WORKSPACE_ID,
                telegramChatId = source.telegramChatId,
                title = source.title,
                normalizedTitle = source.title.lowercase(),
                kind = source.kind,
                username = source.username,
                description = null,
                photoFileId = null,
                isConnected = false,
                isWritable = false,
                hasProtectedContent = false,
                syncMode = "INCREMENTAL_ONLY",
                lastSuccessfulSync = null,
                lastError = null,
                createdAt = now,
                updatedAt = now,
              ),
            )
          }
        }

        // Folders: parents first so the self-referencing FK always resolves.
        payload.folders
          .sortedBy { if (it.parentId.isBlank()) 0 else 1 }
          .forEach { folder ->
            if (folderDao.findById(folder.id) == null) {
              folderDao.insert(
                FolderEntity(
                  localFolderId = folder.id,
                  workspaceId = AppWorkspace.WORKSPACE_ID,
                  parentFolderId = folder.parentId.takeIf { it.isNotBlank() },
                  name = folder.name,
                  normalizedName = folder.name.lowercase(),
                  color = null,
                  icon = null,
                  sortOrder = 0,
                  isSystem = false,
                  defaultUploadSourceId = null,
                  createdAt = now,
                  updatedAt = now,
                ),
              )
            }
          }

        payload.tags.forEach { tag ->
          if (tagDao.findById(tag.id) == null) {
            tagDao.insert(
              TagEntity(
                localTagId = tag.id,
                workspaceId = AppWorkspace.WORKSPACE_ID,
                name = tag.name,
                normalizedName = tag.name.lowercase(),
                color = null,
                createdAt = now,
              ),
            )
          }
        }

        payload.items.forEach { item ->
          if (itemDao.findById(item.id) != null) return@forEach
          val sourceExists = sourceDao.findById(item.sourceId) != null
          if (!sourceExists) {
            sourceDao.insert(
              StorageSourceEntity(
                localSourceId = item.sourceId,
                workspaceId = AppWorkspace.WORKSPACE_ID,
                telegramChatId = item.telegramChatId,
                title = "Restored Channel",
                normalizedTitle = "restored channel",
                kind = "EXTERNAL_SOURCE",
                username = null,
                description = null,
                photoFileId = null,
                isConnected = false,
                isWritable = false,
                hasProtectedContent = false,
                syncMode = "INCREMENTAL_ONLY",
                lastSuccessfulSync = null,
                lastError = null,
                createdAt = now,
                updatedAt = now,
              ),
            )
          }
          itemDao.insert(
            CloudItemEntity(
              localItemId = item.id,
              workspaceId = AppWorkspace.WORKSPACE_ID,
              sourceId = item.sourceId,
              telegramChatId = item.telegramChatId,
              telegramMessageId = item.telegramMessageId,
              mediaAlbumId = null,
              itemKind = item.itemKind.ifBlank { "DOCUMENT" },
              originalFileName = item.originalFileName,
              displayName = item.displayName,
              extension = item.originalFileName.substringAfterLast('.', "").ifBlank { null },
              mimeType = item.mimeType.ifBlank { "application/octet-stream" },
              sizeBytes = item.sizeBytes,
              caption = null,
              messageDate = item.messageDate,
              editDate = null,
              durationSeconds = null,
              width = null,
              height = null,
              tdlibFileId = null,
              remoteFileId = null,
              remoteUniqueId = null,
              thumbnailFileId = null,
              localFilePath = null,
              thumbnailCachePath = null,
              appUploadId = item.appUploadId.takeIf { it.isNotBlank() },
              sha256 = item.sha256.takeIf { it.isNotBlank() },
              availability = item.availability.ifBlank { "AVAILABLE" },
              createdAt = now,
              updatedAt = now,
              lastVerifiedAt = null,
            ),
          )
        }

        payload.folderItems.forEach { membership ->
          val folderExists = folderDao.findById(membership.folderId) != null
          val itemExists = itemDao.findById(membership.itemId) != null
          if (folderExists && itemExists) {
            folderItemDao.addToFolder(
              FolderItemEntity(
                folderId = membership.folderId,
                itemId = membership.itemId,
                addedAt = now,
              ),
            )
          }
        }

        payload.itemTags.forEach { membership ->
          val tagExists = tagDao.findById(membership.tagId) != null
          val itemExists = itemDao.findById(membership.itemId) != null
          if (tagExists && itemExists) {
            itemTagDao.insert(
              ItemTagEntity(
                itemId = membership.itemId,
                tagId = membership.tagId,
                addedAt = now,
              ),
            )
          }
        }
      }

      _lastExport.value = BackupInfo(
        version = payload.formatVersion,
        timestamp = System.currentTimeMillis(),
        itemCount = payload.items.size,
        encrypted = false,
      )
    }
  }

  private suspend fun buildExportPayload(): BackupPayload {
    val sources = sourceDao.findByWorkspace(AppWorkspace.WORKSPACE_ID)
    val items = itemDao.findByWorkspace(AppWorkspace.WORKSPACE_ID)
    val folders = folderDao.findAllByWorkspace(AppWorkspace.WORKSPACE_ID)
    val tags = tagDao.findByWorkspace(AppWorkspace.WORKSPACE_ID)
    val folderItems = folderItemDao.findAll().filter { membership ->
      folders.any { it.localFolderId == membership.folderId }
    }
    val itemTags = itemTagDao.findAll().filter { membership ->
      tags.any { it.localTagId == membership.tagId }
    }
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
          itemKind = i.itemKind,
          originalFileName = i.originalFileName,
          displayName = i.displayName,
          mimeType = i.mimeType ?: "",
          sizeBytes = i.sizeBytes,
          messageDate = i.messageDate,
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
      tags = tags.map { t -> BackupTag(id = t.localTagId, name = t.name) },
      folderItems = folderItems.map { m ->
        BackupFolderItem(folderId = m.folderId, itemId = m.itemId)
      },
      itemTags = itemTags.map { m -> BackupItemTag(itemId = m.itemId, tagId = m.tagId) },
    )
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
  val folderItems: List<BackupFolderItem> = emptyList(),
  val itemTags: List<BackupItemTag> = emptyList(),
)

@Serializable
data class BackupSource(
  val id: String,
  val telegramChatId: Long,
  val title: String,
  val kind: String,
  val username: String? = null,
)

@Serializable
data class BackupItem(
  val id: String,
  val sourceId: String,
  val telegramChatId: Long,
  val telegramMessageId: Long,
  val itemKind: String = "DOCUMENT",
  val originalFileName: String,
  val displayName: String,
  val mimeType: String = "",
  val sizeBytes: Long,
  val messageDate: Long = 0L,
  val availability: String = "AVAILABLE",
  val sha256: String = "",
  val appUploadId: String = "",
)

@Serializable
data class BackupFolder(
  val id: String,
  val parentId: String = "",
  val name: String,
)

@Serializable
data class BackupTag(
  val id: String,
  val name: String,
)

@Serializable
data class BackupFolderItem(
  val folderId: String,
  val itemId: String,
)

@Serializable
data class BackupItemTag(
  val itemId: String,
  val tagId: String,
)
