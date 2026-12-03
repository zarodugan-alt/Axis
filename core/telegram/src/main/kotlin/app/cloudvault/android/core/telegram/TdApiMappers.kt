package app.cloudvault.android.core.telegram

import app.cloudvault.android.core.model.AuthorizationState
import app.cloudvault.android.core.model.ItemAvailability
import app.cloudvault.android.core.model.MediaType
import app.cloudvault.android.core.model.SourceKind
import app.cloudvault.android.core.model.StorageSource
import app.cloudvault.android.core.model.SyncMode
import app.cloudvault.android.core.model.TelegramUser
import org.drinkless.tdlib.TdApi

/**
 * Converts TDLib binding objects into app-owned models. TDLib types never leak
 * out of [app.cloudvault.android.core.telegram] and [app.cloudvault.android.data].
 */
object TdApiMappers {

  /** Map a TDLib authorization state to the app-owned sealed model. */
  fun toAuthorizationState(state: TdApi.AuthorizationState): AuthorizationState =
    when (state) {
      is TdApi.AuthorizationStateWaitTdlibParameters ->
        AuthorizationState.Initializing
      is TdApi.AuthorizationStateWaitPhoneNumber ->
        AuthorizationState.WaitingForPhoneNumber(state.phoneNumber)
      is TdApi.AuthorizationStateWaitCode ->
        AuthorizationState.WaitingForCode(state.phoneNumber, state.timeout.toLong())
      is TdApi.AuthorizationStateWaitOtherDeviceConfirmation ->
        AuthorizationState.WaitingForOtherDeviceConfirmation
      is TdApi.AuthorizationStateWaitRegistration ->
        AuthorizationState.WaitingForRegistration(state.termsOfService)
      is TdApi.AuthorizationStateWaitPassword ->
        AuthorizationState.WaitingForPassword(state.passwordHint)
      is TdApi.AuthorizationStateWaitEmailAddress ->
        AuthorizationState.WaitingForEmailAddress(null)
      is TdApi.AuthorizationStateWaitEmailCode ->
        AuthorizationState.WaitingForEmailCode(state.emailAddress)
      is TdApi.AuthorizationStateReady ->
        AuthorizationState.Ready(TelegramUser(0, null, null, null, null, null)) // filled by coordinator
      is TdApi.AuthorizationStateLoggingOut -> AuthorizationState.LoggingOut
      is TdApi.AuthorizationStateClosing -> AuthorizationState.Closing
      is TdApi.AuthorizationStateClosed -> AuthorizationState.Closed
      else -> AuthorizationState.RecoverableError("Unknown authorization state")
    }

  /** Map a TDLib chat to a StorageSource. */
  fun chatToStorageSource(
    workspaceId: String,
    chat: TdApi.Chat,
    kind: SourceKind,
  ): StorageSource {
    val writable = kind is SourceKind.OwnedStorage
    return StorageSource(
      id = java.util.UUID.randomUUID().toString(),
      workspaceId = workspaceId,
      telegramChatId = chat.id,
      title = chat.title,
      normalizedTitle = chat.title.lowercase(),
      kind = kind,
      username = chat.username,
      description = chat.description,
      photoFileId = chat.photo?.bigFileId,
      isConnected = true,
      isWritable = writable,
      hasProtectedContent = chat.hasProtectedContent,
      syncMode = SyncMode.INCREMENTAL_ONLY,
      lastSuccessfulSync = null,
      lastError = null,
      createdAt = System.currentTimeMillis(),
      updatedAt = System.currentTimeMillis(),
    )
  }

  /** Map a TDLib message to a CloudItem. */
  fun messageToCloudItem(
    workspaceId: String,
    sourceId: String,
    message: TdApi.Message,
  ): app.cloudvault.android.core.model.CloudItem {
    val mediaType = classify(message.content)
    val fileInfo = primaryFile(message.content)
    return app.cloudvault.android.core.model.CloudItem(
      id = java.util.UUID.randomUUID().toString(),
      workspaceId = workspaceId,
      sourceId = sourceId,
      telegramChatId = 0, // filled by caller from message.chatId
      telegramMessageId = message.id.toLong(),
      mediaAlbumId = null,
      mediaType = mediaType,
      originalFileName = fileInfo.fileName,
      displayName = fileInfo.fileName,
      extension = fileInfo.extension,
      mimeType = fileInfo.mimeType,
      sizeBytes = fileInfo.size,
      caption = captionOf(message),
      messageDate = message.date.toLong(),
      editDate = message.editDate?.toLong(),
      durationSeconds = durationOf(message.content),
      width = widthOf(message.content),
      height = heightOf(message.content),
      tdlibFileId = fileInfo.fileId,
      remoteFileId = fileInfo.remoteFileId,
      remoteUniqueId = fileInfo.remoteUniqueId,
      thumbnailFileId = null,
      localFilePath = null,
      thumbnailCachePath = null,
      appUploadId = null,
      sha256 = null,
      availability = ItemAvailability.AVAILABLE,
      createdAt = System.currentTimeMillis(),
      updatedAt = System.currentTimeMillis(),
      lastVerifiedAt = null,
    )
  }

  private fun classify(content: TdApi.MessageContent): MediaType =
    when (content) {
      is TdApi.MessagePhoto -> MediaType.PHOTO
      is TdApi.MessageVideo -> MediaType.VIDEO
      is TdApi.MessageDocument -> MediaType.DOCUMENT
      is TdApi.MessageAudio -> MediaType.AUDIO
      is TdApi.MessageAnimation -> MediaType.ANIMATION
      else -> MediaType.OTHER
    }

  private data class FileInfo(
    val fileName: String,
    val extension: String,
    val mimeType: String?,
    val size: Long,
    val fileId: Long?,
    val remoteFileId: String?,
    val remoteUniqueId: String?,
  )

  private fun primaryFile(content: TdApi.MessageContent): FileInfo {
    return when (content) {
      is TdApi.MessageDocument -> FileInfo(
        content.document.fileName,
        extensionOf(content.document.fileName),
        content.document.mimeType,
        content.document.fileSize.toLong(),
        null, content.document.thumbnail?.fileId, null
      )
      is TdApi.MessageVideo -> FileInfo(
        content.video.fileName,
        extensionOf(content.video.fileName),
        content.video.mimeType,
        content.video.fileSize.toLong(),
        null, content.video.thumbnail?.fileId, null
      )
      is TdApi.MessageAudio -> FileInfo(
        content.audio.fileName,
        extensionOf(content.audio.fileName),
        content.audio.mimeType,
        content.audio.fileSize.toLong(),
        null, null, null
      )
      is TdApi.MessagePhoto -> FileInfo(
        "photo.jpg", "jpg", "image/jpeg", 0L,
        null, null, null
      )
      else -> FileInfo("file", "", null, 0L, null, null, null)
    }
  }

  private fun extensionOf(name: String?): String? =
    name?.substringAfterLast('.')?.lowercase()

  private fun captionOf(message: TdApi.Message): String? =
    when (val c = message.content) {
      is TdApi.MessagePhoto -> c.caption
      is TdApi.MessageVideo -> c.caption
      is TdApi.MessageDocument -> c.caption
      is TdApi.MessageAudio -> c.caption
      is TdApi.MessageAnimation -> c.caption
      is TdApi.MessageText -> c.text
      else -> null
    }

  private fun durationOf(content: TdApi.MessageContent): Long? =
    when (content) {
      is TdApi.MessageVideo -> content.video.duration
      is TdApi.MessageAudio -> content.audio.duration
      is TdApi.MessageAnimation -> content.animation.duration
      else -> null
    }

  private fun widthOf(content: TdApi.MessageContent): Int? =
    when (content) {
      is TdApi.MessageVideo -> content.video.width
      is TdApi.MessageAnimation -> content.animation.width
      else -> null
    }

  private fun heightOf(content: TdApi.MessageContent): Int? =
    when (content) {
      is TdApi.MessageVideo -> content.video.height
      is TdApi.MessageAnimation -> content.animation.height
      else -> null
    }
}
