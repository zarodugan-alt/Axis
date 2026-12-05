package app.cloudvault.android.app

import app.cloudvault.android.app.ui.components.formatBytes
import app.cloudvault.android.app.ui.components.formatDuration
import app.cloudvault.android.app.ui.components.formatRelative
import app.cloudvault.android.app.viewmodel.FeedFilter
import app.cloudvault.android.app.viewmodel.matches
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.ItemAvailability
import app.cloudvault.android.core.model.MediaType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class VaultFormattingTest {

  private fun item(
    type: MediaType,
    localPath: String? = null,
    name: String = "clip.mp4",
  ) = CloudItem(
    id = "id-1",
    workspaceId = "workspace-1",
    sourceId = "local-vault",
    telegramChatId = 0L,
    telegramMessageId = 0L,
    mediaAlbumId = null,
    mediaType = type,
    originalFileName = name,
    displayName = name,
    extension = name.substringAfterLast('.', ""),
    mimeType = "application/octet-stream",
    sizeBytes = 1024L,
    caption = null,
    messageDate = System.currentTimeMillis(),
    editDate = null,
    durationSeconds = null,
    width = null,
    height = null,
    tdlibFileId = null,
    remoteFileId = null,
    remoteUniqueId = null,
    thumbnailFileId = null,
    localFilePath = localPath,
    thumbnailCachePath = null,
    appUploadId = null,
    sha256 = null,
    availability = ItemAvailability.AVAILABLE,
    createdAt = 0L,
    updatedAt = 0L,
    lastVerifiedAt = null,
  )

  @Test
  fun `filters match media classes`() {
    assertTrue(FeedFilter.VIDEOS.matches(item(MediaType.VIDEO)))
    assertFalse(FeedFilter.VIDEOS.matches(item(MediaType.PHOTO)))
    assertTrue(FeedFilter.PHOTOS.matches(item(MediaType.PHOTO)))
    assertTrue(FeedFilter.DOCUMENTS.matches(item(MediaType.DOCUMENT)))
    assertTrue(FeedFilter.AUDIO.matches(item(MediaType.AUDIO)))
    assertTrue(FeedFilter.ARCHIVES.matches(item(MediaType.ARCHIVE)))
    assertTrue(FeedFilter.ALL.matches(item(MediaType.OTHER)))
  }

  @Test
  fun `downloaded filter requires a local copy`() {
    assertFalse(FeedFilter.DOWNLOADED.matches(item(MediaType.VIDEO, localPath = null)))
    assertTrue(FeedFilter.DOWNLOADED.matches(item(MediaType.VIDEO, localPath = "/tmp/a.mp4")))
  }

  @Test
  fun `byte formatting uses binary units`() {
    assertEquals("0 B", formatBytes(0))
    assertEquals("999 B", formatBytes(999))
    assertEquals("1.0 KB", formatBytes(1024))
    assertEquals("5.0 GB", formatBytes(5L * 1024 * 1024 * 1024))
  }

  @Test
  fun `duration formatting omits zero values`() {
    assertNull(formatDuration(null))
    assertNull(formatDuration(0))
    assertEquals("0:59", formatDuration(59))
    assertEquals("59:59", formatDuration(3599))
    assertEquals("1:00:00", formatDuration(3600))
  }

  @Test
  fun `relative timestamps are human readable`() {
    val now = System.currentTimeMillis()
    assertEquals("Just now", formatRelative(now - 30_000))
    assertEquals("5m ago", formatRelative(now - 5 * 60_000))
    assertEquals("3h ago", formatRelative(now - 3 * 3_600_000))
    assertTrue(formatRelative(0L).isEmpty())
  }
}
