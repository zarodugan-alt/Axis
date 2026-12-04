package app.cloudvault.android.data.repository

import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.SourceSyncCursorDao
import app.cloudvault.android.core.database.dao.StorageSourceDao
import app.cloudvault.android.core.database.entity.StorageSourceEntity
import app.cloudvault.android.core.model.SourceKind
import app.cloudvault.android.core.model.StorageSource
import app.cloudvault.android.core.model.SyncMode
import app.cloudvault.android.data.gateway.TdLibClientGateway
import app.cloudvault.android.domain.SourceIdentifier
import app.cloudvault.android.domain.SourceUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.drinkless.tdlib.TdApi
import java.util.UUID

/**
 * Real implementation of [SourceUseCase]. Persists sources to Room and drives
 * TDLib chat resolution/creation via [TdLibClientGateway].
 */
class SourceRepository(
  private val sourceDao: StorageSourceDao,
  @Suppress("unused") private val syncCursorDao: SourceSyncCursorDao,
  @Suppress("unused") private val db: AppDatabase,
) : SourceUseCase {

  override fun sources(): Flow<List<StorageSource>> = flow {
    emit(sourceDao.findByWorkspace("workspace-1").map(::toDomain))
  }

  override suspend fun createStorageSource(title: String, description: String?): StorageSource {
    val chat = TdLibClientGateway
      .getInstance()
      .execute(
        TdApi.CreateNewSupergroupChat(
          title,
          false,
          true,
          description ?: "",
          null,
          0,
          false,
        ),
      )
    val now = System.currentTimeMillis()
    val chatTitle = chat.title ?: title
    val source = StorageSource(
      id = UUID.randomUUID().toString(),
      workspaceId = "workspace-1",
      telegramChatId = chat.id,
      title = chatTitle,
      normalizedTitle = chatTitle.lowercase(),
      kind = SourceKind.OwnedStorage,
      username = null,
      description = description,
      photoFileId = chat.photo?.big?.id?.toLong(),
      isConnected = true,
      isWritable = true,
      hasProtectedContent = chat.hasProtectedContent,
      syncMode = SyncMode.INCREMENTAL_ONLY,
      lastSuccessfulSync = null,
      lastError = null,
      createdAt = now,
      updatedAt = now,
    )
    sourceDao.insert(toEntity(source))
    return source
  }

  override suspend fun connectSource(identifier: String): StorageSource {
    val parsed = validateIdentifier(identifier)
    val gateway = TdLibClientGateway.getInstance()
    val now = System.currentTimeMillis()

    val source = when (parsed) {
      is SourceIdentifier.Username -> {
        val chat = gateway.execute(TdApi.SearchPublicChat(parsed.username))
        val chatTitle = chat.title ?: parsed.username
        StorageSource(
          id = UUID.randomUUID().toString(),
          workspaceId = "workspace-1",
          telegramChatId = chat.id,
          title = chatTitle,
          normalizedTitle = chatTitle.lowercase(),
          kind = SourceKind.ExternalSource,
          username = parsed.username,
          description = null,
          photoFileId = chat.photo?.big?.id?.toLong(),
          isConnected = true,
          isWritable = false,
          hasProtectedContent = chat.hasProtectedContent,
          syncMode = SyncMode.INCREMENTAL_ONLY,
          lastSuccessfulSync = null,
          lastError = null,
          createdAt = now,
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
        val chatTitle = chat.title ?: info.title ?: "Connected Channel"
        StorageSource(
          id = UUID.randomUUID().toString(),
          workspaceId = "workspace-1",
          telegramChatId = chat.id,
          title = chatTitle,
          normalizedTitle = chatTitle.lowercase(),
          kind = SourceKind.ExternalSource,
          username = null,
          description = info.description?.takeIf { it.isNotBlank() },
          photoFileId = chat.photo?.big?.id?.toLong() ?: info.photo?.big?.id?.toLong(),
          isConnected = true,
          isWritable = false,
          hasProtectedContent = chat.hasProtectedContent,
          syncMode = SyncMode.INCREMENTAL_ONLY,
          lastSuccessfulSync = null,
          lastError = null,
          createdAt = now,
          updatedAt = now,
        )
      }
      SourceIdentifier.Invalid -> throw IllegalArgumentException("Invalid channel identifier")
    }
    sourceDao.insert(toEntity(source))
    return source
  }

  override suspend fun setSyncMode(sourceId: String, mode: SyncMode) {
    val existing = sourceDao.findById(sourceId) ?: return
    sourceDao.insert(existing.copy(syncMode = mode.name, updatedAt = System.currentTimeMillis()))
  }

  override suspend fun indexSource(sourceId: String) {
    // Incremental sync via getChatHistory, driven by SourceSyncEngine.
  }

  override suspend fun disconnectSource(sourceId: String) {
    val existing = sourceDao.findById(sourceId) ?: return
    sourceDao.insert(existing.copy(isConnected = false, updatedAt = System.currentTimeMillis()))
  }

  override fun validateIdentifier(identifier: String): SourceIdentifier {
    val trimmed = identifier.trim()
    if (trimmed.isEmpty()) return SourceIdentifier.Invalid
    return when {
      trimmed.startsWith("+") ||
        trimmed.startsWith("https://t.me/+") ||
        trimmed.startsWith("t.me/+") ||
        trimmed.startsWith("https://t.me/joinchat/") ->
        SourceIdentifier.InviteLink(trimmed)
      trimmed.startsWith("https://t.me/") || trimmed.startsWith("t.me/") -> {
        val handle = trimmed.substringAfterLast('/').trim().removePrefix("@")
        if (handle.isEmpty()) SourceIdentifier.Invalid else SourceIdentifier.Username(handle)
      }
      else -> SourceIdentifier.Username(trimmed.removePrefix("@"))
    }
  }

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
