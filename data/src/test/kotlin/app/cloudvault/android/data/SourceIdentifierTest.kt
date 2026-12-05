package app.cloudvault.android.data

import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.SourceSyncCursorDao
import app.cloudvault.android.core.database.dao.StorageSourceDao
import app.cloudvault.android.core.database.dao.WorkspaceDao
import app.cloudvault.android.data.repository.SourceRepository
import app.cloudvault.android.data.sync.SourceSyncEngine
import app.cloudvault.android.domain.SourceIdentifier
import org.junit.Assert.assertTrue
import org.junit.Test

class SourceIdentifierTest {

  private val repository = SourceRepository(
    sourceDao = DummyStorageSourceDao(),
    syncCursorDao = DummyCursorDao(),
    workspaceDao = DummyWorkspaceDao(),
    syncEngine = DummySyncEngine(),
    db = DummyDatabase(),
  )

  @Test
  fun `parses username with and without at sign`() {
    assertTrue(repository.validateIdentifier("@cloudvault") is SourceIdentifier.Username)
    assertTrue(repository.validateIdentifier("cloudvault") is SourceIdentifier.Username)
  }

  @Test
  fun `parses public t me links`() {
    val parsed = repository.validateIdentifier("https://t.me/mychannel")
    assertTrue(parsed is SourceIdentifier.Username)
    assertTrue((parsed as SourceIdentifier.Username).username == "mychannel")
  }

  @Test
  fun `parses invite links`() {
    assertTrue(repository.validateIdentifier("https://t.me/+abcdefg") is SourceIdentifier.InviteLink)
    assertTrue(repository.validateIdentifier("https://t.me/joinchat/abc") is SourceIdentifier.InviteLink)
  }

  @Test
  fun `rejects blank and spaced input`() {
    assertTrue(repository.validateIdentifier("  ") is SourceIdentifier.Invalid)
    assertTrue(repository.validateIdentifier("not a channel") is SourceIdentifier.Invalid)
  }
}
