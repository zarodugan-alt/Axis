package app.cloudvault.android.data

import app.cloudvault.android.data.backup.BackupFolder
import app.cloudvault.android.data.backup.BackupTag
import app.cloudvault.android.data.backup.BackupPayload
import app.cloudvault.android.data.backup.BackupSource
import app.cloudvault.android.data.backup.BackupItem
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupPayloadTest {

  private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

  @Test
  fun `payload round-trips through json`() {
    val payload = BackupPayload(
      formatVersion = 1,
      exportedAt = 1_700_000_000_000L,
      sources = listOf(
        BackupSource(id = "s1", telegramChatId = -1001L, title = "Vault", kind = "OWNED_STORAGE"),
      ),
      items = listOf(
        BackupItem(
          id = "i1",
          sourceId = "s1",
          telegramChatId = -1001L,
          telegramMessageId = 42L,
          itemKind = "VIDEO",
          originalFileName = "clip.mp4",
          displayName = "clip.mp4",
          mimeType = "video/mp4",
          sizeBytes = 2048L,
          messageDate = 1_700_000_000_000L,
          availability = "AVAILABLE",
          sha256 = "abc",
          appUploadId = "",
        ),
      ),
      folders = listOf(BackupFolder(id = "f1", parentId = "", name = "Design")),
      tags = listOf(BackupTag(id = "t1", name = "reference")),
    )

    val encoded = json.encodeToString(BackupPayload.serializer(), payload)
    val decoded = json.decodeFromString(BackupPayload.serializer(), encoded)

    assertEquals(payload.sources, decoded.sources)
    assertEquals(payload.items, decoded.items)
    assertEquals(payload.folders, decoded.folders)
    assertEquals(payload.tags, decoded.tags)
    assertTrue(decoded.folderItems.isEmpty())
    assertTrue(decoded.itemTags.isEmpty())
  }

  @Test
  fun `legacy payload without membership fields still parses`() {
    val legacy = """
      {
        "formatVersion": 1,
        "exportedAt": 1,
        "sources": [],
        "items": [],
        "folders": [],
        "tags": []
      }
    """.trimIndent()
    val decoded = json.decodeFromString(BackupPayload.serializer(), legacy)
    assertEquals(1, decoded.formatVersion)
    assertTrue(decoded.folderItems.isEmpty())
  }
}
