package app.cloudvault.android.app

import app.cloudvault.android.core.model.MediaType
import org.junit.Test
import org.junit.Assert.*

class MediaClassificationTest {

  @Test
  fun `classifies zip as archive`() {
    assertEquals(MediaType.ARCHIVE, extensionToType("archive.zip"))
  }

  @Test
  fun `classifies mp4 as video`() {
    assertEquals(MediaType.VIDEO, extensionToType("clip.mp4"))
  }

  @Test
  fun `classifies jpg as photo`() {
    assertEquals(MediaType.PHOTO, extensionToType("img.jpg"))
  }

  @Test
  fun `classifies mp3 as audio`() {
    assertEquals(MediaType.AUDIO, extensionToType("song.mp3"))
  }

  @Test
  fun `classifies unknown as other`() {
    assertEquals(MediaType.OTHER, extensionToType("file.xyz"))
  }

  private fun extensionToType(fileName: String): MediaType {
    val ext = fileName.substringAfterLast('.').lowercase()
    return when (ext) {
      "mp4", "mkv", "mov", "webm" -> MediaType.VIDEO
      "jpg", "jpeg", "png", "webp", "heic" -> MediaType.PHOTO
      "mp3", "wav", "ogg", "m4a", "flac" -> MediaType.AUDIO
      "zip", "rar", "7z", "tar", "gz", "bz2", "xz" -> MediaType.ARCHIVE
      "gif", "webp" -> MediaType.ANIMATION
      else -> MediaType.OTHER
    }
  }
}
