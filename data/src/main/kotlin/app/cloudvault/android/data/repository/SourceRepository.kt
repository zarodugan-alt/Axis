package app.cloudvault.android.data.repository

import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.SourceSyncCursorDao
import app.cloudvault.android.core.database.dao.StorageSourceDao
import app.cloudvault.android.core.database.dao.WorkspaceDao
import app.cloudvault.android.core.database.entity.StorageSourceEntity
import app.cloudvault.android.core.model.SourceKind
import app.cloudvault.android.core.model.StorageSource
import app.cloudvault.android.core.model.SyncMode
import app.cloudvault.android.data.gateway.TdLibClientGateway
import app.cloudvault.android.data.source.ChannelIdentifierParser
import app.cloudvault.android.data.sync.SourceSyncEngine
import app.cloudvault.android.data.workspace.AppWorkspace
import app.cloudvault.android.domain.SourceIdentifier
import app.cloudvault.android.domain.SourceUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.drinkless.tdlib.TdApi
import java.util.UUID

/**
 * Real implementation of [SourceUseCase]. Persists sources to Room, streams
 * reactive updates via Room Flows, and drives TDLib chat resolution/creation
 * and [SourceSyncEngine] indexing.
 */
class SourceRepository(
  private val sourceDao: StorageSourceDao,
  @Suppress("unused") private val syncCursorDao: SourceSyncCursorDao,
  private val workspaceDao: WorkspaceDao,
  private val syncEngine: SourceSyncEngine,
  @Suppress("unused") private val db: AppDatabase,
) : SourceUseCase {

  override fun sources(): Flow<List<StorageSource>> =
    sourceDao.observeByWorkspace(AppWorkspace.WORKSPACE_ID)
      .map { list -> list.filterNot { it.localSourceId == AppWorkspace.LEGACY_LOCAL_SOURCE_ID }.map(::toDomain) }

  override fun source(sourceId: String): Flow<StorageSource?> =
    sourceDao.observeById(sourceId).map { entity ->
      entity?.takeUnless { it.localSourceId == AppWorkspace.LEGACY_LOCAL_SOURCE_ID }?.let(::toDomain)
    }

  private suspend fun ensureWorkspaceExists() {
    AppWorkspace.ensure(workspaceDao)
  }

  override suspend fun createStorageSource(title: String, description: String?): StorageSource {
    ensureWorkspaceExists()
    val trimmedTitle = title.trim()
    require(trimmedTitle.isNotEmpty()) { "Channel title cannot be empty" }

    val chat = TdLibClientGateway
      .getInstance()
      .execute(
        TdApi.CreateNewSupergroupChat(
          trimmedTitle,
          false,
          true,
          description?.trim().orEmpty(),
          null,
          0,
          false,
        ),
      )
    val now = System.currentTimeMillis()
    val chatTitle = chat.title?.takeIf { it.isNotBlank() } ?: trimmedTitle
    val existing = sourceDao.findByChat(AppWorkspace.WORKSPACE_ID, chat.id)
    val source = StorageSource(
      id = existing?.localSourceId ?: UUID.randomUUID().toString(),
      workspaceId = AppWorkspace.WORKSPACE_ID,
      telegramChatId = chat.id,
      title = chatTitle,
      normalizedTitle = chatTitle.lowercase(),
      kind = SourceKind.OwnedStorage,
      username = null,
      description = description?.trim()?.takeIf { it.isNotBlank() },
      photoFileId = chat.photo?.big?.id?.toLong(),
      isConnected = true,
      isWritable = true,
      hasProtectedContent = chat.hasProtectedContent,
      syncMode = SyncMode.FULL_HISTORY,
      lastSuccessfulSync = now,
      lastError = null,
      createdAt = existing?.createdAt ?: now,
      updatedAt = now,
    )
    sourceDao.insert(toEntity(source))
    return source
  }

  override suspend fun connectSource(identifier: String): StorageSource {
    ensureWorkspaceExists()
    val parsed = validateIdentifier(identifier)
    val gateway = TdLibClientGateway.getInstance()
    val now = System.currentTimeMillis()

    val source = when (parsed) {
      is SourceIdentifier.Username -> {
        val chat = gateway.execute(TdApi.SearchPublicChat(parsed.username))
        val existing = sourceDao.findByChat(AppWorkspace.WORKSPACE_ID, chat.id)
        val chatTitle = chat.title?.takeIf { it.isNotBlank() } ?: parsed.username
        val canSendDocs = chat.permissions?.canSendDocuments == true
        StorageSource(
          id = existing?.localSourceId ?: UUID.randomUUID().toString(),
          workspaceId = AppWorkspace.WORKSPACE_ID,
          telegramChatId = chat.id,
          title = chatTitle,
          normalizedTitle = chatTitle.lowercase(),
          kind = SourceKind.ExternalSource,
          username = parsed.username,
          description = existing?.description,
          photoFileId = chat.photo?.big?.id?.toLong(),
          isConnected = true,
          isWritable = canSendDocs,
          hasProtectedContent = chat.hasProtectedContent,
          syncMode = SyncMode.FULL_HISTORY,
          lastSuccessfulSync = null,
          lastError = null,
          createdAt = existing?.createdAt ?: now,
          updatedAt = now,
        )
      }
      is SourceIdentifier.InviteLink -> {
        val info = gateway.execute(TdApi.CheckChatInviteLink(parsed.link))
        val chatId = if (info.chatId != 0L) {
          info.chatId
        } else {
          val joinResult = gateway.execute(TdApi.JoinChatByInviteLink(parsed.link))
          if (joinResult is TdApi.ChatJoinResultSuccess) {
            joinResult.chatId
          } else {
            throw IllegalStateException("Channel join requires administrator approval")
          }
        }
        val chat = gateway.execute(TdApi.GetChat(chatId))
        val existing = sourceDao.findByChat(AppWorkspace.WORKSPACE_ID, chat.id)
        val chatTitle = chat.title?.takeIf { it.isNotBlank() } ?: info.title ?: "Connected Channel"
        StorageSource(
          id = existing?.localSourceId ?: UUID.randomUUID().toString(),
          workspaceId = AppWorkspace.WORKSPACE_ID,
          telegramChatId = chat.id,
          title = chatTitle,
          normalizedTitle = chatTitle.lowercase(),
          kind = SourceKind.ExternalSource,
          username = null,
          description = info.description?.takeIf { it.isNotBlank() } ?: existing?.description,
          photoFileId = chat.photo?.big?.id?.toLong() ?: info.photo?.big?.id?.toLong(),
          isConnected = true,
          isWritable = false,
          hasProtectedContent = chat.hasProtectedContent,
          syncMode = SyncMode.FULL_HISTORY,
          lastSuccessfulSync = null,
          lastError = null,
          createdAt = existing?.createdAt ?: now,
          updatedAt = now,
        )
      }
      SourceIdentifier.Invalid -> throw IllegalArgumentException("Invalid channel username or invite link")
    }
    sourceDao.insert(toEntity(source))
    syncEngine.backfillSource(source.id)
    return source
  }

  override suspend fun setSyncMode(sourceId: String, mode: SyncMode) {
    val existing = sourceDao.findById(sourceId) ?: return
    sourceDao.insert(existing.copy(syncMode = mode.name, updatedAt = System.currentTimeMillis()))
    if (mode == SyncMode.FULL_HISTORY) {
      syncEngine.backfillSource(sourceId)
    } else if (mode == SyncMode.INCREMENTAL_ONLY) {
      syncEngine.syncSource(sourceId)
    }
  }

  override suspend fun indexSource(sourceId: String) {
    val existing = sourceDao.findById(sourceId) ?: return
    if (existing.syncMode == SyncMode.FULL_HISTORY.name) {
      syncEngine.backfillSource(sourceId)
    } else {
      syncEngine.syncSource(sourceId)
    }
  }

  override suspend fun backfillSource(sourceId: String) {
    syncEngine.backfillSource(sourceId)
  }

  override suspend fun disconnectSource(sourceId: String) {
    val existing = sourceDao.findById(sourceId) ?: return
    sourceDao.insert(existing.copy(isConnected = false, updatedAt = System.currentTimeMillis()))
  }

  override fun validateIdentifier(identifier: String): SourceIdentifier =
    ChannelIdentifierParser.parse(identifier)

  private fun toDomain(entity: StorageSourceEntity): StorageSource = StorageSource(
    id = entity.localSourceId,
    workspaceId = entity.workspaceId,
    telegramChatId = entity.telegramChatId,
    title = entity.title,
    normalizedTitle = entity.normalizedTitle,
    kind = if (entity.kind == "OWNED_STORAGE") SourceKind.OwnedStorage else SourceKind.ExternalSource,
    username = entity.username,
    description = entity.description,
    photoFileId = entity.photoFileId,
    isConnected = entity.isConnected,
    isWritable = entity.isWritable,
    hasProtectedContent = entity.hasProtectedContent,
    syncMode = runCatching { SyncMode.valueOf(entity.syncMode) }.getOrDefault(SyncMode.INCREMENTAL_ONLY),
    lastSuccessfulSync = entity.lastSuccessfulSync,
    lastError = entity.lastError,
    createdAt = entity.createdAt,
    updatedAt = entity.updatedAt,
  )

  private fun toEntity(source: StorageSource): StorageSourceEntity = StorageSourceEntity(
    localSourceId = source.id,
    workspaceId = source.workspaceId,
    telegramChatId = source.telegramChatId,
    title = source.title,
    normalizedTitle = source.normalizedTitle,
    kind = when (source.kind) {
      is SourceKind.OwnedStorage -> "OWNED_STORAGE"
      is SourceKind.ExternalSource -> "EXTERNAL_SOURCE"
    },
    username = source.username,
    description = source.description,
    photoFileId = source.photoFileId,
    isConnected = source.isConnected,
    isWritable = source.isWritable,
    hasProtectedContent = source.hasProtectedContent,
    syncMode = source.syncMode.name,
    lastSuccessfulSync = source.lastSuccessfulSync,
    lastError = source.lastError,
    createdAt = source.createdAt,
    updatedAt = source.updatedAt,
  )
}
