package app.cloudvault.android.data.transfer

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Real SAF / local file staging used by the transfer pipeline.
 *
 * - Copies a SAF `content://` URI into app-private staging (streaming, never
 *   loading whole files into memory).
 * - Computes SHA-256 while staging so uploads can be verified/deduped.
 * - Copies a staged/downloaded file back out to a user-picked SAF destination.
 */
@Singleton
class FileStagingStore @Inject constructor(
  @ApplicationContext private val context: Context,
) {

  private val io: CoroutineDispatcher = kotlinx.coroutines.Dispatchers.IO

  data class StagedFile(
    val path: String,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val sha256: String,
  )

  data class PickedFileInfo(
    val displayName: String,
    val sizeBytes: Long,
  )

  private val resolver get() = context.contentResolver

  private fun stagingDir(): File =
    File(context.filesDir, "staging").apply { if (!exists()) mkdirs() }

  fun stagingDirPath(): String = stagingDir().absolutePath

  /** Reads display name + size for a picked SAF URI. */
  fun queryPickedFile(uri: Uri): PickedFileInfo = runCatching {
    resolver.query(uri, null, null, null, null)?.use { cursor ->
      if (!cursor.moveToFirst()) return@use PickedFileInfo(uri.lastPathSegment ?: "file", 0L)
      val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
      val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
      val name = if (nameIndex >= 0) cursor.getString(nameIndex) else null
      val size = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) cursor.getLong(sizeIndex) else 0L
      PickedFileInfo(name ?: uri.lastPathSegment ?: "file", size)
    } ?: PickedFileInfo(uri.lastPathSegment ?: "file", 0L)
  }.getOrDefault(PickedFileInfo(uri.lastPathSegment ?: "file", 0L))

  /**
   * Streams [uri] into app-private staging and computes its SHA-256.
   * Returns null when the source stream cannot be opened.
   */
  suspend fun stageFromUri(uri: Uri, preferredName: String? = null): StagedFile? =
    withContext(io) {
      val info = queryPickedFile(uri)
      val safeName = sanitizeFileName(preferredName?.takeIf { it.isNotBlank() } ?: info.displayName)
      val target = File(stagingDir(), "${System.currentTimeMillis()}_$safeName")
      val mime = resolver.getType(uri) ?: guessMimeType(safeName)
      val digest = MessageDigest.getInstance("SHA-256")
      var total = 0L
      val input = runCatching { resolver.openInputStream(uri) }.getOrNull() ?: return@withContext null
      input.use { source ->
        FileOutputStream(target).use { sink ->
          val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
          while (true) {
            val read = source.read(buffer)
            if (read <= 0) break
            digest.update(buffer, 0, read)
            sink.write(buffer, 0, read)
            total += read
          }
          sink.flush()
        }
      }
      if (total == 0L) {
        target.delete()
        return@withContext null
      }
      StagedFile(
        path = target.absolutePath,
        displayName = safeName,
        mimeType = mime,
        sizeBytes = total,
        sha256 = digest.digest().joinToString("") { "%02x".format(it) },
      )
    }

  /** Writes app-private [sourcePath] out to a user-picked SAF destination URI. */
  suspend fun writeToUri(sourcePath: String, destinationUri: String): Boolean = withContext(io) {
    runCatching {
      val source = File(sourcePath)
      if (!source.exists()) return@runCatching false
      val out = resolver.openOutputStream(Uri.parse(destinationUri), "w") ?: return@runCatching false
      FileInputStream(source).use { input ->
        out.use { sink ->
          input.copyTo(sink, DEFAULT_BUFFER_SIZE)
          sink.flush()
        }
      }
      true
    }.getOrDefault(false)
  }

  /** Writes in-memory bytes out to a SAF destination URI (JSON backup export). */
  suspend fun writeBytesToUri(destinationUri: String, bytes: ByteArray): Unit = withContext(io) {
    val uri = Uri.parse(destinationUri)
    val out = resolver.openOutputStream(uri, "w")
      ?: throw IllegalStateException("Destination is not writable")
    out.use { sink ->
      sink.write(bytes)
      sink.flush()
    }
  }

  /** Reads all bytes from a SAF source URI (JSON backup import). */
  suspend fun readBytesFromUri(sourceUri: String): ByteArray = withContext(io) {
    val uri = Uri.parse(sourceUri)
    val input = resolver.openInputStream(uri)
      ?: throw IllegalStateException("Source is not readable")
    input.use { it.readBytes() }
  }

  /** Deletes a staged file after a transfer is finalized/cancelled. */
  fun deleteStaged(path: String?) {
    if (path.isNullOrBlank()) return
    runCatching { File(path).delete() }
  }

  /** Clears orphaned staged files older than [olderThanMs]. */
  fun pruneStaging(olderThanMs: Long = 7L * 24 * 60 * 60 * 1000) {
    val cutoff = System.currentTimeMillis() - olderThanMs
    runCatching {
      stagingDir().listFiles()?.forEach { file ->
        if (file.lastModified() < cutoff) file.delete()
      }
    }
  }

  private fun sanitizeFileName(name: String): String {
    val cleaned = name.replace(Regex("[/\\\\:*?\"<>|]"), "_").trim()
    return cleaned.ifBlank { "file" }.take(96)
  }

  fun guessMimeType(fileName: String): String = when (fileName.substringAfterLast('.', "").lowercase()) {
    "jpg", "jpeg" -> "image/jpeg"
    "png" -> "image/png"
    "webp" -> "image/webp"
    "gif" -> "image/gif"
    "heic" -> "image/heic"
    "mp4" -> "video/mp4"
    "mkv" -> "video/x-matroska"
    "mov" -> "video/quicktime"
    "webm" -> "video/webm"
    "mp3" -> "audio/mpeg"
    "m4a" -> "audio/mp4"
    "wav" -> "audio/wav"
    "flac" -> "audio/flac"
    "ogg" -> "audio/ogg"
    "pdf" -> "application/pdf"
    "zip" -> "application/zip"
    "rar" -> "application/vnd.rar"
    "7z" -> "application/x-7z-compressed"
    "tar" -> "application/x-tar"
    "gz" -> "application/gzip"
    "apk" -> "application/vnd.android.package-archive"
    "txt", "md", "log" -> "text/plain"
    "json" -> "application/json"
    else -> "application/octet-stream"
  }
}
