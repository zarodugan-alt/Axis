package app.cloudvault.android.app

import app.cloudvault.android.app.ui.components.formatBytes
import app.cloudvault.android.app.ui.components.formatDuration
import app.cloudvault.android.app.ui.components.formatRelative
import app.cloudvault.android.app.viewmodel.FeedFilter
import app.cloudvault.android.core.model.CloudItem
import app.cloudvault.android.core.model.ItemAvailability
import app.cloudvault.android.core.model.MediaType
import com.google.common.truth.Truth.assertThat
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
    assertThat(FeedFilter.VIDEOS.matches(item(MediaType.VIDEO))).isTrue()
    assertThat(FeedFilter.VIDEOS.matches(item(MediaType.PHOTO))).isFalse()
    assertThat(FeedFilter.PHOTOS.matches(item(MediaType.PHOTO))).isTrue()
    assertThat(FeedFilter.DOCUMENTS.matches(item(MediaType.DOCUMENT))).isTrue()
    assertThat(FeedFilter.AUDIO.matches(item(MediaType.AUDIO))).isTrue()
    assertThat(FeedFilter.ARCHIVES.matches(item(MediaType.ARCHIVE))).isTrue()
    assertThat(FeedFilter.ALL.matches(item(MediaType.OTHER))).isTrue()
  }

  @Test
  fun `downloaded filter requires a local copy`() {
    assertThat(FeedFilter.DOWNLOADED.matches(item(MediaType.VIDEO, localPath = null))).isFalse()
    assertThat(FeedFilter.DOWNLOADED.matches(item(MediaType.VIDEO, localPath = "/tmp/a.mp4"))).isTrue()
  }

  @Test
  fun `byte formatting uses binary units`() {
    assertThat(formatBytes(0)).isEqualTo("0 B")
    assertThat(formatBytes(999)).isEqualTo("999 B")
    assertThat(formatBytes(1024)).isEqualTo("1.0 KB")
    assertThat(formatBytes(5L * 1024 * 1024 * 1024)).isEqualTo("5.0 GB")
  }

  @Test
  fun `duration formatting omits zero values`() {
    assertThat(formatDuration(null)).isNull()
    assertThat(formatDuration(0)).isNull()
    assertThat(formatDuration(59)).isEqualTo("0:59")
    assertThat(formatDuration(3599)).isEqualTo("59:59")
    assertThat(formatDuration(3600)).isEqualTo("1:00:00")
  }

  @Test
  fun `relative timestamps are human readable`() {
    val now = System.currentTimeMillis()
    assertThat(formatRelative(now - 30_000)).isEqualTo("Just now")
    assertThat(formatRelative(now - 5 * 60_000)).isEqualTo("5m ago")
    assertThat(formatRelative(now - 3 * 3_600_000)).isEqualTo("3h ago")
    assertThat(formatRelative(0L)).isEmpty()
  }
}
