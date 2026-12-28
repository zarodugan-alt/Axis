package app.cloudvault.android.data.cache

import android.content.Context
import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.entity.CloudItemEntity
import app.cloudvault.android.data.gateway.TdLibClientGateway
import app.cloudvault.android.data.gateway.TdLibException
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Owns the local media cache that makes playback feel instant.
 *
 * Two very different kinds of bytes live on the device:
 *
 * 1. The **cache** kept here: a bounded, evictable pool of downloaded media used
 *    for playback and thumbnails. Anything in it can be thrown away and fetched
 *    again, so it never counts as "your files".
 * 2. **Exports** the user explicitly saved through SAF ("Save as"). Those live in
 *    the user's own storage and are never touched by this class.
 *
 * The cache is pinned to `cacheDir` so Android may also reclaim it under storage
 * pressure, and [enforceLimit] keeps it under a user-chosen budget by evicting
 * least-recently-used files.
 */
@Singleton
class VaultCacheManager @Inject constructor(
  @ApplicationContext private val context: Context,
  private val db: AppDatabase,
  private val gateway: TdLibClientGateway = TdLibClientGateway.getInstance(),
) {

  private val io: CoroutineDispatcher = Dispatchers.IO

  /** Default budget for the media cache: 2 GiB. */
  private val _limitBytes = MutableStateFlow(DEFAULT_LIMIT_BYTES)
  val limitBytes: StateFlow<Long> = _limitBytes.asStateFlow()

  private val _usageBytes = MutableStateFlow(0L)
  val usageBytes: StateFlow<Long> = _usageBytes.asStateFlow()

  private val _preparingFileId = MutableStateFlow<Long?>(null)
  val preparingFileId: StateFlow<Long?> = _preparingFileId.asStateFlow()

  /** Directory handed to TDLib as its `filesDirectory` so downloads land in the cache. */
  fun mediaDir(): File = File(context.cacheDir, MEDIA_DIR_NAME).apply { mkdirs() }

  fun mediaDirPath(): String = mediaDir().absolutePath

  /** Sets the cache budget, evicting immediately when it shrinks below current usage. */
  suspend fun setLimit(bytes: Long) = withContext(io) {
    _limitBytes.value = bytes.coerceAtLeast(MIN_LIMIT_BYTES)
    enforceLimit()
  }

  /** Recomputes usage from disk. Cheap enough to call when the Transfers screen opens. */
  suspend fun refreshUsage() = withContext(io) {
    _usageBytes.value = mediaDir().walkTopDown().filter { it.isFile }.sumOf { it.length() }
  }

  /**
   * Materialises [item] on disk and returns its local path, or null when the item
   * has no remote copy.
   *
   * This is what makes playback work: TDLib downloads into [mediaDir], this waits
   * for completion, and the resulting file is handed to ExoPlayer. TDLib's own
   * cache makes a second call for the same item instantaneous.
   */
  suspend fun prepareForPlayback(item: CloudItemEntity): String? = withContext(io) {
    item.localFilePath?.let { existing ->
      if (File(existing).exists()) return@withContext existing
    }

    val fileId = item.tdlibFileId?.toInt() ?: return@withContext null
    _preparingFileId.value = fileId.toLong()
    try {
      val downloaded = download(fileId)
      val path = downloaded?.local?.path ?: return@withContext null
      if (!File(path).exists()) return@withContext null
      db.cloudItemDao().updateLocalPath(item.localItemId, path, System.currentTimeMillis())
      enforceLimit()
      path
    } catch (_: TdLibException) {
      null
    } finally {
      _preparingFileId.value = null
    }
  }

  /**
   * Evicts least-recently-used cache files until usage fits the budget, then asks
   * TDLib to drop its own copy of the largest evicted files.
   */
  suspend fun enforceLimit() = withContext(io) {
    val limit = _limitBytes.value
    val files = mediaDir().walkTopDown()
      .filter { it.isFile }
      .sortedBy { it.lastModified() }
      .toList()

    var total = files.sumOf { it.length() }
    if (total <= limit) {
      _usageBytes.value = total
      return@withContext
    }

    val evicted = mutableListOf<File>()
    for (file in files) {
      if (total <= limit) break
      val size = file.length()
      if (file.delete()) {
        total -= size
        evicted += file
      }
    }
    // Clear the index pointer so the UI stops claiming a local copy exists.
    val dao = db.cloudItemDao()
    evicted.forEach { dao.clearLocalPath(it.absolutePath) }
    _usageBytes.value = total

    if (evicted.isNotEmpty()) {
      runCatching {
        gateway.execute(
          TdApi.OptimizeStorage(
            limit,
            0,
            0,
            0,
            emptyArray<TdApi.FileType>(),
            longArrayOf(),
            longArrayOf(),
            false,
            0,
          ),
        )
      }
    }
  }

  /** Deletes every cached media file. App metadata and Telegram content are untouched. */
  suspend fun clear() = withContext(io) {
    mediaDir().listFiles()?.forEach { runCatching { it.deleteRecursively() } }
    _usageBytes.value = 0L
    runCatching {
      gateway.execute(
        TdApi.OptimizeStorage(
          0L, 0, 0, 0, emptyArray<TdApi.FileType>(), longArrayOf(), longArrayOf(), false, 0,
        ),
      )
    }
    Unit
  }

  /**
   * TDLib downloads are async: `DownloadFile` returns a `File` whose `local` progress
   * advances through `UpdateFile`. Poll the file record until it reports completion.
   */
  private suspend fun download(fileId: Int): TdApi.File? {
    var file: TdApi.File? = gateway.execute(TdApi.DownloadFile(fileId, PRIORITY, 0, 0, false))
    var waited = 0L
    while (waited < MAX_WAIT_MS) {
      val local = file?.local
      if (local != null && local.isDownloadingCompleted && !local.path.isNullOrBlank()) {
        return file
      }
      if (local != null && local.canBeDownloaded.not() && local.isDownloadingActive.not()) {
        return null
      }
      delay(POLL_INTERVAL_MS)
      waited += POLL_INTERVAL_MS
      file = gateway.execute(TdApi.GetFile(fileId)) as? TdApi.File
    }
    return null
  }

  companion object {
    /** Cache budget boundaries exposed to Settings so the slider stays sane. */
    const val MIN_LIMIT_BYTES: Long = 256L * 1024 * 1024
    const val DEFAULT_LIMIT_BYTES: Long = 2L * 1024 * 1024 * 1024
    const val MAX_LIMIT_BYTES: Long = 32L * 1024 * 1024 * 1024

    /** Folder name (under `cacheDir`) handed to TDLib as its download directory. */
    const val MEDIA_DIR_NAME: String = "vault_media"
    private const val PRIORITY = 16
    private const val POLL_INTERVAL_MS = 200L
    private const val MAX_WAIT_MS = 30L * 60 * 1000
  }
}
