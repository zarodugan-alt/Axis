package app.cloudvault.android.core.telegram

import app.cloudvault.android.core.model.AuthenticationCodeDeliveryMethod
import app.cloudvault.android.core.model.AuthorizationState
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.ItemAvailability
import app.cloudvault.android.core.model.MediaType
import app.cloudvault.android.core.model.SourceKind
import app.cloudvault.android.core.model.StorageSource
import app.cloudvault.android.core.model.SyncMode
import app.cloudvault.android.core.model.TelegramUser
import org.drinkless.tdlib.TdApi

/**
 * Pure translation layer from TDLib objects into app-owned models.
 *
 * Composables, ViewModels, and domain use cases never import [TdApi] directly.
 * Every conversion lives here so TDLib types stay confined to :core:telegram
 * and :data.
 */
class TdApiMappers {

  // -----------------------------------------------------------------------
  // Authorization
  // -----------------------------------------------------------------------

  fun toAuthorizationState(state: TdApi.AuthorizationState): AuthorizationState = when (state) {
    is TdApi.AuthorizationStateWaitTdlibParameters -> AuthorizationState.Initializing
    is TdApi.AuthorizationStateWaitPhoneNumber ->
      AuthorizationState.WaitingForPhoneNumber(phoneNumber = null)
    is TdApi.AuthorizationStateWaitCode -> {
      val info = state.codeInfo
      val currentType = info?.type
      val hint = when (currentType) {
        is TdApi.AuthenticationCodeTypeSmsWord -> currentType.firstLetter
        is TdApi.AuthenticationCodeTypeSmsPhrase -> currentType.firstWord
        else -> null
      }
      AuthorizationState.WaitingForCode(
        phoneNumber = info?.phoneNumber.orEmpty(),
        deliveryMethod = currentType.toDeliveryMethod(),
        nextDeliveryMethod = info?.nextType.toDeliveryMethodOrNull(),
        timeout = info?.timeout?.toLong(),
        codeLength = when (currentType) {
          is TdApi.AuthenticationCodeTypeTelegramMessage -> currentType.length
          is TdApi.AuthenticationCodeTypeSms -> currentType.length
          is TdApi.AuthenticationCodeTypeCall -> currentType.length
          is TdApi.AuthenticationCodeTypeMissedCall -> currentType.length
          is TdApi.AuthenticationCodeTypeFirebaseAndroid -> currentType.length
          is TdApi.AuthenticationCodeTypeFirebaseIos -> currentType.length
          else -> null
        },
        codeHint = hint?.takeIf { it.isNotBlank() },
      )
    }
    is TdApi.AuthorizationStateWaitOtherDeviceConfirmation ->
      AuthorizationState.WaitingForOtherDeviceConfirmation(state.link)
    is TdApi.AuthorizationStateWaitRegistration ->
      AuthorizationState.WaitingForRegistration(
        termsOfService = state.termsOfService?.text?.text,
      )
    is TdApi.AuthorizationStateWaitPassword ->
      AuthorizationState.WaitingForPassword(state.passwordHint)
    is TdApi.AuthorizationStateWaitEmailAddress ->
      AuthorizationState.WaitingForEmailAddress(recoveryEmail = null)
    is TdApi.AuthorizationStateWaitEmailCode ->
      AuthorizationState.WaitingForEmailCode(
        emailAddress = state.codeInfo?.emailAddressPattern ?: "",
      )
    is TdApi.AuthorizationStateReady ->
      // The real TelegramUser is populated by the coordinator via GetMe.
      AuthorizationState.Ready(
        TelegramUser(
          id = 0,
          firstName = null,
          lastName = null,
          phoneNumber = null,
          username = null,
          languageCode = null,
        ),
      )
    is TdApi.AuthorizationStateLoggingOut -> AuthorizationState.LoggingOut
    is TdApi.AuthorizationStateClosing -> AuthorizationState.Closing
    is TdApi.AuthorizationStateClosed -> AuthorizationState.Closed
    else -> AuthorizationState.RecoverableError(
      "Unknown authorization state: ${state.javaClass.simpleName}",
    )
  }

  fun toTelegramUser(user: TdApi.User): TelegramUser = TelegramUser(
    id = user.id,
    firstName = user.firstName.takeIf { !it.isNullOrBlank() },
    lastName = user.lastName.takeIf { !it.isNullOrBlank() },
    phoneNumber = user.phoneNumber.takeIf { !it.isNullOrBlank() },
    username = user.usernames?.activeUsernames?.firstOrNull(),
    languageCode = user.languageCode.takeIf { !it.isNullOrBlank() },
  )

  // -----------------------------------------------------------------------
  // StorageSource
  // -----------------------------------------------------------------------

  /**
   * Convert a TDLib [TdApi.Chat] into an app-owned [StorageSource].
   */
  fun toStorageSource(
    chat: TdApi.Chat,
    localId: String,
    workspaceId: String,
    kind: SourceKind,
    isWritable: Boolean,
    syncMode: SyncMode,
    now: Long,
    username: String? = null,
    description: String? = null,
  ): StorageSource = StorageSource(
    id = localId,
    workspaceId = workspaceId,
    telegramChatId = chat.id,
    title = chat.title ?: "Untitled Channel",
    normalizedTitle = (chat.title ?: "").lowercase().trim(),
    kind = kind,
    username = username,
    description = description,
    photoFileId = chat.photo?.big?.id?.toLong(),
    isConnected = true,
    isWritable = isWritable,
    hasProtectedContent = chat.hasProtectedContent,
    syncMode = syncMode,
    lastSuccessfulSync = null,
    lastError = null,
    createdAt = now,
    updatedAt = now,
  )

  // -----------------------------------------------------------------------
  // CloudItem
  // -----------------------------------------------------------------------

  /**
   * Convert a TDLib [TdApi.Message] into a [CloudItem], or null if the message
   * is not a file/media item (e.g. service message, poll, call).
   */
  fun toCloudItem(
    message: TdApi.Message,
    localId: String,
    workspaceId: String,
    sourceId: String,
    now: Long,
  ): CloudItem? {
    val content = message.content ?: return null
    val mediaType = classifyContent(content)
    if (mediaType == MediaType.UNSUPPORTED) return null

    val (fileName, mimeType, sizeBytes, fileId, remoteId, remoteUniqueId, duration, width, height, thumbnailId) =
      extractFileMetadata(content)

    val ext = fileName.substringAfterLast('.', "").lowercase()
    val caption = extractCaption(content)
    val appUploadId = extractAppUploadMarker(caption)
    val editDateSeconds = if (message.editDate > 0) message.editDate.toLong() * 1000L else null

    return CloudItem(
      id = localId,
      workspaceId = workspaceId,
      sourceId = sourceId,
      telegramChatId = message.chatId,
      telegramMessageId = message.id,
      mediaAlbumId = if (message.mediaAlbumId != 0L) message.mediaAlbumId.toString() else null,
      mediaType = mediaType,
      originalFileName = fileName,
      displayName = fileName,
      extension = ext,
      mimeType = mimeType,
      sizeBytes = sizeBytes,
      caption = caption,
      messageDate = message.date.toLong() * 1000L,
      editDate = editDateSeconds,
      durationSeconds = duration,
      width = width,
      height = height,
      tdlibFileId = fileId?.toLong(),
      remoteFileId = remoteId,
      remoteUniqueId = remoteUniqueId,
      thumbnailFileId = thumbnailId?.toLong(),
      localFilePath = null,
      thumbnailCachePath = null,
      appUploadId = appUploadId,
      sha256 = null,
      availability = ItemAvailability.AVAILABLE,
      createdAt = now,
      updatedAt = now,
      lastVerifiedAt = now,
    )
  }

  /** Classify a TDLib [TdApi.MessageContent] into our [MediaType]. */
  fun classifyContent(content: TdApi.MessageContent): MediaType = when (content) {
    is TdApi.MessagePhoto -> MediaType.PHOTO
    is TdApi.MessageVideo -> MediaType.VIDEO
    is TdApi.MessageDocument -> {
      val ext = (content.document?.fileName ?: "").substringAfterLast('.', "").lowercase()
      if (ext in ARCHIVE_EXTENSIONS) MediaType.ARCHIVE else MediaType.DOCUMENT
    }
    is TdApi.MessageAudio -> MediaType.AUDIO
    is TdApi.MessageAnimation -> MediaType.ANIMATION
    is TdApi.MessageVoiceNote -> MediaType.VOICE
    is TdApi.MessageVideoNote -> MediaType.VIDEO_NOTE
    else -> MediaType.UNSUPPORTED
  }

  // -----------------------------------------------------------------------
  // Private helpers
  // -----------------------------------------------------------------------

  private data class FileMeta(
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val fileId: Int?,
    val remoteId: String?,
    val remoteUniqueId: String?,
    val duration: Long?,
    val width: Int?,
    val height: Int?,
    val thumbnailId: Int?,
  )

  private fun extractFileMetadata(content: TdApi.MessageContent): FileMeta = when (content) {
    is TdApi.MessageDocument -> {
      val doc = content.document
      val file = doc?.document
      FileMeta(
        fileName = doc?.fileName?.takeIf { it.isNotBlank() } ?: "document",
        mimeType = doc?.mimeType ?: "application/octet-stream",
        sizeBytes = file?.size ?: 0L,
        fileId = file?.id,
        remoteId = file?.remote?.id,
        remoteUniqueId = file?.remote?.uniqueId,
        duration = null,
        width = null,
        height = null,
        thumbnailId = doc?.thumbnail?.file?.id,
      )
    }
    is TdApi.MessagePhoto -> {
      val sizes = content.photo?.sizes
      val largest = sizes?.maxByOrNull { it.width.toLong() * it.height.toLong() }
      val smallest = sizes?.minByOrNull { it.width.toLong() * it.height.toLong() }
      val file = largest?.photo
      FileMeta(
        fileName = "photo_${file?.id ?: 0}.jpg",
        mimeType = "image/jpeg",
        sizeBytes = file?.size ?: 0L,
        fileId = file?.id,
        remoteId = file?.remote?.id,
        remoteUniqueId = file?.remote?.uniqueId,
        duration = null,
        width = largest?.width,
        height = largest?.height,
        thumbnailId = smallest?.photo?.id,
      )
    }
    is TdApi.MessageVideo -> {
      val video = content.video
      val file = video?.video
      FileMeta(
        fileName = video?.fileName?.takeIf { it.isNotBlank() } ?: "video_${file?.id ?: 0}.mp4",
        mimeType = video?.mimeType ?: "video/mp4",
        sizeBytes = file?.size ?: 0L,
        fileId = file?.id,
        remoteId = file?.remote?.id,
        remoteUniqueId = file?.remote?.uniqueId,
        duration = video?.duration?.toLong(),
        width = video?.width,
        height = video?.height,
        thumbnailId = video?.thumbnail?.file?.id,
      )
    }
    is TdApi.MessageAudio -> {
      val audio = content.audio
      val file = audio?.audio
      FileMeta(
        fileName = audio?.fileName?.takeIf { it.isNotBlank() } ?: "audio_${file?.id ?: 0}.mp3",
        mimeType = audio?.mimeType ?: "audio/mpeg",
        sizeBytes = file?.size ?: 0L,
        fileId = file?.id,
        remoteId = file?.remote?.id,
        remoteUniqueId = file?.remote?.uniqueId,
        duration = audio?.duration?.toLong(),
        width = null,
        height = null,
        thumbnailId = audio?.albumCoverThumbnail?.file?.id,
      )
    }
    is TdApi.MessageAnimation -> {
      val anim = content.animation
      val file = anim?.animation
      FileMeta(
        fileName = anim?.fileName?.takeIf { it.isNotBlank() } ?: "animation_${file?.id ?: 0}.mp4",
        mimeType = anim?.mimeType ?: "video/mp4",
        sizeBytes = file?.size ?: 0L,
        fileId = file?.id,
        remoteId = file?.remote?.id,
        remoteUniqueId = file?.remote?.uniqueId,
        duration = anim?.duration?.toLong(),
        width = anim?.width,
        height = anim?.height,
        thumbnailId = anim?.thumbnail?.file?.id,
      )
    }
    is TdApi.MessageVoiceNote -> {
      val voice = content.voiceNote
      val file = voice?.voice
      FileMeta(
        fileName = "voice_${file?.id ?: 0}.ogg",
        mimeType = voice?.mimeType ?: "audio/ogg",
        sizeBytes = file?.size ?: 0L,
        fileId = file?.id,
        remoteId = file?.remote?.id,
        remoteUniqueId = file?.remote?.uniqueId,
        duration = voice?.duration?.toLong(),
        width = null,
        height = null,
        thumbnailId = null,
      )
    }
    is TdApi.MessageVideoNote -> {
      val videoNote = content.videoNote
      val file = videoNote?.video
      FileMeta(
        fileName = "videonote_${file?.id ?: 0}.mp4",
        mimeType = "video/mp4",
        sizeBytes = file?.size ?: 0L,
        fileId = file?.id,
        remoteId = file?.remote?.id,
        remoteUniqueId = file?.remote?.uniqueId,
        duration = videoNote?.duration?.toLong(),
        width = videoNote?.length,
        height = videoNote?.length,
        thumbnailId = videoNote?.thumbnail?.file?.id,
      )
    }
    else -> FileMeta("file", "application/octet-stream", 0L, null, null, null, null, null, null, null)
  }

  private fun extractCaption(content: TdApi.MessageContent): String? = when (content) {
    is TdApi.MessageDocument -> content.caption?.text
    is TdApi.MessagePhoto -> content.caption?.text
    is TdApi.MessageVideo -> content.caption?.text
    is TdApi.MessageAudio -> content.caption?.text
    is TdApi.MessageAnimation -> content.caption?.text
    is TdApi.MessageVoiceNote -> content.caption?.text
    is TdApi.MessageText -> content.text?.text
    else -> null
  }?.takeIf { it.isNotBlank() }

  /**
   * Extract the CloudVault upload correlation marker (`cv1:<uuid>`) from a
   * caption, if present. Only used for owned-channel upload correlation.
   */
  private fun extractAppUploadMarker(caption: String?): String? {
    if (caption.isNullOrBlank()) return null
    val match = UPLOAD_MARKER_REGEX.find(caption)
    return match?.value
  }

  companion object {
    private val ARCHIVE_EXTENSIONS = setOf(
      "zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "xz", "zst", "iso", "dmg", "apk", "aab",
    )
    private val UPLOAD_MARKER_REGEX = Regex("cv1:[0-9a-fA-F\\-]{36}")
  }
}

private fun TdApi.AuthenticationCodeType?.toDeliveryMethodOrNull(): AuthenticationCodeDeliveryMethod? =
  this?.toDeliveryMethod()

private fun TdApi.AuthenticationCodeType?.toDeliveryMethod(): AuthenticationCodeDeliveryMethod = when (this) {
  is TdApi.AuthenticationCodeTypeTelegramMessage -> AuthenticationCodeDeliveryMethod.TELEGRAM_MESSAGE
  is TdApi.AuthenticationCodeTypeSms -> AuthenticationCodeDeliveryMethod.SMS
  is TdApi.AuthenticationCodeTypeSmsWord -> AuthenticationCodeDeliveryMethod.SMS_WORD
  is TdApi.AuthenticationCodeTypeSmsPhrase -> AuthenticationCodeDeliveryMethod.SMS_PHRASE
  is TdApi.AuthenticationCodeTypeCall -> AuthenticationCodeDeliveryMethod.PHONE_CALL
  is TdApi.AuthenticationCodeTypeFlashCall -> AuthenticationCodeDeliveryMethod.FLASH_CALL
  is TdApi.AuthenticationCodeTypeMissedCall -> AuthenticationCodeDeliveryMethod.MISSED_CALL
  is TdApi.AuthenticationCodeTypeFragment -> AuthenticationCodeDeliveryMethod.FRAGMENT
  is TdApi.AuthenticationCodeTypeFirebaseAndroid,
  is TdApi.AuthenticationCodeTypeFirebaseIos,
  -> AuthenticationCodeDeliveryMethod.FIREBASE
  null -> AuthenticationCodeDeliveryMethod.UNKNOWN
  else -> AuthenticationCodeDeliveryMethod.UNKNOWN
}
