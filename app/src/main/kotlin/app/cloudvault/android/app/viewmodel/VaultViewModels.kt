package app.cloudvault.android.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.model.AuthorizationState
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.Folder
import app.cloudvault.android.core.model.MediaType
import app.cloudvault.android.core.model.StorageSource
import app.cloudvault.android.core.model.SyncMode
import app.cloudvault.android.core.model.Tag
import app.cloudvault.android.core.model.Transfer
import app.cloudvault.android.core.settings.TelegramCredentialsStore
import app.cloudvault.android.data.cache.VaultCacheManager
import app.cloudvault.android.data.transfer.FileStagingStore
import app.cloudvault.android.data.workspace.AppWorkspace
import app.cloudvault.android.domain.AuthorizationUseCase
import app.cloudvault.android.domain.BackupUseCase
import app.cloudvault.android.domain.CloudItemUseCase
import app.cloudvault.android.domain.FolderUseCase
import app.cloudvault.android.domain.SourceIdentifier
import app.cloudvault.android.domain.SourceUseCase
import app.cloudvault.android.domain.TransferUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Top-level filter rail categories. */
enum class FeedFilter(val label: String) {
  ALL("All files"),
  PHOTOS("Images"),
  VIDEOS("Videos"),
  ARCHIVES("ZIPs & archives"),
  OTHER("Other files"),
  AUDIO("Audio"),
}

fun FeedFilter.matches(item: CloudItem): Boolean = when (this) {
  FeedFilter.ALL -> true
  FeedFilter.VIDEOS -> item.mediaType == MediaType.VIDEO ||
    item.mediaType == MediaType.ANIMATION || item.mediaType == MediaType.VIDEO_NOTE
  FeedFilter.PHOTOS -> item.mediaType == MediaType.PHOTO
  FeedFilter.AUDIO -> item.mediaType == MediaType.AUDIO || item.mediaType == MediaType.VOICE
  FeedFilter.ARCHIVES -> item.mediaType == MediaType.ARCHIVE
  FeedFilter.OTHER -> item.mediaType == MediaType.DOCUMENT || item.mediaType == MediaType.OTHER
}

/** Feed tab: discovery grid over all indexed items. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FeedViewModel @Inject constructor(
  cloudItemUseCase: CloudItemUseCase,
  sourceUseCase: SourceUseCase,
) : ViewModel() {

  val filter = MutableStateFlow(FeedFilter.ALL)
  val query = MutableStateFlow("")

  val sources: StateFlow<List<StorageSource>> = sourceUseCase.sources()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val items: StateFlow<List<CloudItem>> = combine(
    cloudItemUseCase.allItems(),
    query,
  ) { all, q -> if (q.isBlank()) all else all.filter { it.matchesQuery(q) } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val visibleItems: StateFlow<List<CloudItem>> =
    combine(items, filter) { list, active -> list.filter(active::matches) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val sourceTitles: StateFlow<Map<String, String>> = sourceUseCase.sources()
    .map { list -> list.associate { it.id to it.title } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())
}

private fun CloudItem.matchesQuery(raw: String): Boolean {
  val q = raw.trim().lowercase()
  if (q.isEmpty()) return true
  return displayName.lowercase().contains(q) ||
    originalFileName.lowercase().contains(q) ||
    caption.orEmpty().lowercase().contains(q) ||
    mediaType.name.lowercase().contains(q)
}

/** Channels tab: sources list + create/connect actions. */
@HiltViewModel
class ChannelsViewModel @Inject constructor(
  private val sourceUseCase: SourceUseCase,
  cloudItemUseCase: CloudItemUseCase,
) : ViewModel() {

  private val _busy = MutableStateFlow(false)
  val busy: StateFlow<Boolean> = _busy.asStateFlow()

  private val _message = MutableStateFlow<String?>(null)
  val message: StateFlow<String?> = _message.asStateFlow()

  val sources: StateFlow<List<StorageSource>> = sourceUseCase.sources()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  private val _counts = MutableStateFlow<Map<String, Int>>(emptyMap())
  val counts: StateFlow<Map<String, Int>> = _counts.asStateFlow()

  init {
    viewModelScope.launch {
      cloudItemUseCase.allItems().collect { items ->
        _counts.value = items.groupingBy { it.sourceId }.eachCount()
      }
    }
  }

  fun createChannel(title: String, description: String?, onDone: (String?) -> Unit = {}) {
    if (title.isBlank()) return
    viewModelScope.launch {
      _busy.value = true
      val result = runCatching { sourceUseCase.createStorageSource(title, description) }
      _busy.value = false
      result
        .onSuccess { onDone(null) }
        .onFailure { onDone(it.message ?: "Could not create channel") }
    }
  }

  fun connect(identifier: String, onDone: (String?) -> Unit = {}) {
    if (identifier.isBlank()) return
    val validation = sourceUseCase.validateIdentifier(identifier)
    if (validation is SourceIdentifier.Invalid) {
      onDone("Enter a channel @username or a t.me invite link")
      return
    }
    viewModelScope.launch {
      _busy.value = true
      val result = runCatching { sourceUseCase.connectSource(identifier) }
      _busy.value = false
      result
        .onSuccess { onDone(null) }
        .onFailure { onDone(it.message ?: "Could not connect channel") }
    }
  }

  fun index(sourceId: String) {
    viewModelScope.launch { runCatching { sourceUseCase.indexSource(sourceId) } }
  }

  fun setSyncMode(sourceId: String, mode: SyncMode) {
    viewModelScope.launch { runCatching { sourceUseCase.setSyncMode(sourceId, mode) } }
  }

  fun disconnect(sourceId: String) {
    viewModelScope.launch { sourceUseCase.disconnectSource(sourceId) }
  }

  fun dismissMessage() {
    _message.value = null
  }
}

/** Library tab: folders + tags + sources tree. */
@HiltViewModel
class LibraryViewModel @Inject constructor(
  private val folderUseCase: FolderUseCase,
  private val cloudItemUseCase: CloudItemUseCase,
  sourceUseCase: SourceUseCase,
) : ViewModel() {

  val folders: StateFlow<List<Folder>> = folderUseCase.folders()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val tags: StateFlow<List<Tag>> = cloudItemUseCase.allTags()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val sources: StateFlow<List<StorageSource>> = sourceUseCase.sources()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  fun createFolder(name: String, parentId: String?, onDone: (String?) -> Unit = {}) {
    if (name.isBlank()) return
    viewModelScope.launch {
      runCatching { folderUseCase.createFolder(name, parentId, null, null) }
        .onSuccess { onDone(null) }
        .onFailure { onDone(it.message ?: "Could not create folder") }
    }
  }

  fun renameFolder(folderId: String, name: String) {
    viewModelScope.launch { folderUseCase.renameFolder(folderId, name) }
  }

  fun deleteFolder(folderId: String) {
    viewModelScope.launch { folderUseCase.deleteFolder(folderId) }
  }

  fun itemsInFolder(folderId: String): StateFlow<List<CloudItem>> =
    cloudItemUseCase.folderItems(folderId).stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5_000),
      emptyList(),
    )
}

/** Transfers tab: live durable transfers. */
@HiltViewModel
class TransfersViewModel @Inject constructor(
  private val transferUseCase: TransferUseCase,
  private val fileStagingStore: FileStagingStore,
) : ViewModel() {

  val transfers: StateFlow<List<Transfer>> = transferUseCase.transfers()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  init {
    viewModelScope.launch { runCatching { transferUseCase.reconcilePending() } }
  }

  fun cancel(id: String) {
    viewModelScope.launch { transferUseCase.cancel(id) }
  }

  fun retry(id: String) {
    viewModelScope.launch { transferUseCase.retry(id) }
  }

  fun stagingDirectory(): String = fileStagingStore.stagingDirPath()
}

/** Item detail: single item + tags + folders + download/export actions. */
@HiltViewModel
class ItemDetailViewModel @Inject constructor(
  private val cloudItemUseCase: CloudItemUseCase,
  private val transferUseCase: TransferUseCase,
  private val folderUseCase: FolderUseCase,
  private val db: AppDatabase,
  private val fileStagingStore: FileStagingStore,
  private val credentialsStore: TelegramCredentialsStore,
) : ViewModel() {

  private val _item = MutableStateFlow<CloudItem?>(null)
  val item: StateFlow<CloudItem?> = _item.asStateFlow()

  private val _tags = MutableStateFlow<List<Tag>>(emptyList())
  val tags: StateFlow<List<Tag>> = _tags.asStateFlow()

  private val _allTags = MutableStateFlow<List<Tag>>(emptyList())
  val allTags: StateFlow<List<Tag>> = _allTags.asStateFlow()

  private val _folderIds = MutableStateFlow<Set<String>>(emptySet())
  val folderIds: StateFlow<Set<String>> = _folderIds.asStateFlow()

  private val _folders = MutableStateFlow<List<Folder>>(emptyList())
  val folders: StateFlow<List<Folder>> = _folders.asStateFlow()

  private val _busy = MutableStateFlow(false)
  val busy: StateFlow<Boolean> = _busy.asStateFlow()

  private val _message = MutableStateFlow<String?>(null)
  val message: StateFlow<String?> = _message.asStateFlow()

  /** Local path of the file currently being fetched for playback, if any. */
  private val _streamingPath = MutableStateFlow<String?>(null)
  val streamingPath: StateFlow<String?> = _streamingPath.asStateFlow()

  private val _streaming = MutableStateFlow(false)
  val streaming: StateFlow<Boolean> = _streaming.asStateFlow()

  private val _archiveImages = MutableStateFlow<List<String>>(emptyList())
  val archiveImages: StateFlow<List<String>> = _archiveImages.asStateFlow()

  val zipSlideshowIntervalSeconds: StateFlow<Long> = credentialsStore.zipSlideshowIntervalSeconds
    .stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5_000),
      TelegramCredentialsStore.DEFAULT_ZIP_SLIDESHOW_INTERVAL_SECONDS,
    )

  private var loadedId: String? = null
  @Volatile private var archivePreparationInProgress = false

  /**
   * Plays [itemId] without a permanent download. Fills the evictable media cache,
   * then hands the path to the player.
   */
  fun play(itemId: String) {
    viewModelScope.launch {
      _streaming.value = true
      val path = runCatching { transferUseCase.ensurePlayable(itemId) }
        .onFailure { _message.value = it.message ?: "Could not load this file" }
        .getOrNull()
      _streaming.value = false
      if (path != null) _streamingPath.value = path else _message.value = "Could not load this file"
    }
  }

  fun prepareArchiveSlideshow(itemId: String) {
    if (archivePreparationInProgress) return
    archivePreparationInProgress = true
    viewModelScope.launch {
      _busy.value = true
      _message.value = "Opening archive images…"
      try {
        val result = runCatching {
          val archivePath = transferUseCase.ensurePlayable(itemId)
            ?: throw IllegalStateException("Could not download this archive")
          val images = fileStagingStore.extractZipImages(archivePath, itemId)
          if (images.isEmpty()) throw IllegalStateException("No supported images were found in this ZIP")
          val thumb = images.first()
          db.cloudItemDao().updateThumbnailCachePath(itemId, thumb, System.currentTimeMillis())
          images
        }
        result.onSuccess { images ->
          _archiveImages.value = images
          _message.value = null
        }.onFailure { error ->
          _message.value = error.message ?: "Could not open this ZIP slideshow"
        }
      } finally {
        _busy.value = false
        archivePreparationInProgress = false
      }
    }
  }

  fun clearArchiveSlideshow() {
    _archiveImages.value = emptyList()
  }

  fun consumedStreamingPath() {
    _streamingPath.value = null
  }

  fun load(itemId: String) {
    if (loadedId == itemId) return
    loadedId = itemId
    viewModelScope.launch { cloudItemUseCase.item(itemId).collect { _item.value = it } }
    viewModelScope.launch { cloudItemUseCase.itemTags(itemId).collect { _tags.value = it } }
    viewModelScope.launch { cloudItemUseCase.itemFolderIds(itemId).collect { _folderIds.value = it } }
    viewModelScope.launch { cloudItemUseCase.allTags().collect { _allTags.value = it } }
    viewModelScope.launch { folderUseCase.folders().collect { _folders.value = it } }
  }

  fun createTag(name: String) {
    val id = loadedId ?: return
    if (name.isBlank()) return
    viewModelScope.launch {
      runCatching { cloudItemUseCase.createAndAssignTag(id, name) }
        .onFailure { _message.value = it.message ?: "Could not add tag" }
    }
  }

  fun toggleTag(tagId: String) {
    val id = loadedId ?: return
    val has = _tags.value.any { it.id == tagId }
    viewModelScope.launch { cloudItemUseCase.setTag(id, tagId, !has) }
  }

  fun toggleFolder(folderId: String) {
    val id = loadedId ?: return
    val has = _folderIds.value.contains(folderId)
    viewModelScope.launch { cloudItemUseCase.setFolderMembership(id, folderId, !has) }
  }

  fun download(destinationUri: String = "") {
    val id = loadedId ?: return
    viewModelScope.launch {
      _busy.value = true
      runCatching { transferUseCase.createDownload(id, destinationUri) }
        .onSuccess { _message.value = "Download started" }
        .onFailure { _message.value = it.message ?: "Download failed" }
      _busy.value = false
    }
  }

  /** Copies an already-cached item to a user-chosen SAF destination. */
  fun exportTo(destinationUri: String) {
    val item = _item.value ?: return
    val local = item.localFilePath
    if (local == null) {
      download(destinationUri)
      return
    }
    viewModelScope.launch {
      val ok = fileStagingStore.writeToUri(local, destinationUri)
      _message.value = if (ok) "Saved to chosen location" else "Could not write file"
    }
  }

  fun resetMessage() {
    _message.value = null
  }
}

/** Search tab: instant search across the index. */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
  private val cloudItemUseCase: CloudItemUseCase,
  sourceUseCase: SourceUseCase,
) : ViewModel() {

  val query = MutableStateFlow("")
  val mediaType = MutableStateFlow<MediaType?>(null)

  val sourceTitles: StateFlow<Map<String, String>> = sourceUseCase.sources()
    .map { list -> list.associate { it.id to it.title } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

  val results: StateFlow<List<CloudItem>> = combine(query, mediaType) { q, type -> q.trim() to type }
    .flatMapLatest { (q, type) ->
      if (q.isEmpty()) flowOf(emptyList()) else cloudItemUseCase.search(q, type)
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  fun onQueryChange(value: String) {
    query.value = value
  }

  fun onTypeChange(type: MediaType?) {
    mediaType.value = type
  }
}

/** Settings + security + backup actions. */
@HiltViewModel
class SettingsViewModel @Inject constructor(
  private val backupUseCase: BackupUseCase,
  private val authorizationUseCase: AuthorizationUseCase,
  private val transferUseCase: TransferUseCase,
  private val db: AppDatabase,
  private val credentialsStore: TelegramCredentialsStore,
  private val cacheManager: VaultCacheManager,
  sourceUseCase: SourceUseCase,
) : ViewModel() {

  private val _busy = MutableStateFlow(false)
  val busy: StateFlow<Boolean> = _busy.asStateFlow()

  private val _message = MutableStateFlow<String?>(null)
  val message: StateFlow<String?> = _message.asStateFlow()

  val authState: StateFlow<AuthorizationState> = authorizationUseCase.authorizationState
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AuthorizationState.MissingApiCredentials)

  val lastExport: StateFlow<app.cloudvault.android.domain.BackupInfo?> = backupUseCase.lastExport()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

  val security = credentialsStore.securityPreferences
    .stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5_000),
      TelegramCredentialsStore.SecurityPreferences(),
    )

  val zipSlideshowIntervalSeconds: StateFlow<Long> = credentialsStore.zipSlideshowIntervalSeconds
    .stateIn(
      viewModelScope,
      SharingStarted.WhileSubscribed(5_000),
      TelegramCredentialsStore.DEFAULT_ZIP_SLIDESHOW_INTERVAL_SECONDS,
    )

  val channelCount: StateFlow<Int> = sourceUseCase.sources()
    .map { sources -> sources.size }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

  val storageUsage: StateFlow<Long> = db.cloudItemDao()
    .observeByWorkspace(AppWorkspace.WORKSPACE_ID)
    .map { items -> items.filterNot(::isLegacyLocalItem).sumOf { it.sizeBytes } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

  val itemCount: StateFlow<Int> = db.cloudItemDao()
    .observeByWorkspace(AppWorkspace.WORKSPACE_ID)
    .map { items -> items.count { it.sourceId != AppWorkspace.LEGACY_LOCAL_SOURCE_ID && it.telegramChatId != 0L } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

  private fun isLegacyLocalItem(item: app.cloudvault.android.core.database.entity.CloudItemEntity): Boolean =
    item.sourceId == AppWorkspace.LEGACY_LOCAL_SOURCE_ID || item.telegramChatId == 0L

  val cacheUsage: StateFlow<Long> = cacheManager.usageBytes
  val cacheLimit: StateFlow<Long> = cacheManager.limitBytes

  fun setCacheLimit(bytes: Long) {
    viewModelScope.launch { cacheManager.setLimit(bytes) }
  }

  fun clearCache() {
    viewModelScope.launch {
      _busy.value = true
      runCatching { cacheManager.clear() }
        .onSuccess { _message.value = "Media cache cleared" }
        .onFailure { _message.value = it.message ?: "Could not clear cache" }
      _busy.value = false
    }
  }

  fun refreshCacheUsage() {
    viewModelScope.launch { cacheManager.refreshUsage() }
  }

  fun export(destinationUri: String) {
    viewModelScope.launch {
      _busy.value = true
      runCatching { backupUseCase.exportIndex(destinationUri) }
        .onSuccess { _message.value = "Index exported" }
        .onFailure { _message.value = it.message ?: "Export failed" }
      _busy.value = false
    }
  }

  fun import(sourceUri: String) {
    viewModelScope.launch {
      _busy.value = true
      runCatching { backupUseCase.importIndex(sourceUri) }
        .onSuccess { _message.value = "Index restored" }
        .onFailure { _message.value = it.message ?: "Import failed" }
      _busy.value = false
    }
  }

  fun retryTransfers() {
    viewModelScope.launch { transferUseCase.reconcilePending() }
  }

  fun setBiometricEnabled(enabled: Boolean) {
    viewModelScope.launch { credentialsStore.setBiometricEnabled(enabled) }
  }

  fun setZipSlideshowIntervalSeconds(seconds: Long) {
    viewModelScope.launch { credentialsStore.setZipSlideshowIntervalSeconds(seconds) }
  }

  fun setAutoLock(seconds: Long) {
    viewModelScope.launch { credentialsStore.setAutoLockTimeoutSeconds(seconds) }
  }

  fun logout() {
    viewModelScope.launch { authorizationUseCase.logout() }
  }

  fun eraseLocalData() {
    viewModelScope.launch {
      _busy.value = true
      runCatching { authorizationUseCase.eraseAllLocalData() }
        .onSuccess { _message.value = "All local data erased" }
        .onFailure { _message.value = it.message ?: "Could not erase local data" }
      _busy.value = false
    }
  }

  fun clearMessage() {
    _message.value = null
  }
}
