package app.cloudvault.android.data.vault

import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.StorageSourceDao
import app.cloudvault.android.core.database.dao.WorkspaceDao
import app.cloudvault.android.core.database.entity.StorageSourceEntity
import app.cloudvault.android.core.database.entity.WorkspaceEntity

/**
 * Every CloudVault workspace always has a [WorkspaceEntity] row and a dedicated
 * "Local Vault" source. The local vault is a first-class, offline-capable source
 * that stores files in app-private storage, so the app stays fully usable
 * (upload, folders, tags, previews, search, export) before Telegram is connected.
 */
object LocalVault {

  const val WORKSPACE_ID = "workspace-1"
  const val SOURCE_ID = "local-vault"
  const val CHAT_ID = 0L
  const val TITLE = "Local Vault"

  suspend fun ensure(db: AppDatabase) {
    ensure(db.workspaceDao(), db.storageSourceDao())
  }

  suspend fun ensure(workspaceDao: WorkspaceDao, sourceDao: StorageSourceDao) {
    val now = System.currentTimeMillis()
    val workspace = workspaceDao.findById(WORKSPACE_ID)
    if (workspace == null) {
      workspaceDao.insert(
        WorkspaceEntity(
          localWorkspaceId = WORKSPACE_ID,
          telegramUserId = 0L,
          credentialProfileId = "default",
          displayName = "Personal Vault",
          createdAt = now,
          updatedAt = now,
        ),
      )
    }
    if (sourceDao.findById(SOURCE_ID) == null) {
      sourceDao.insert(
        StorageSourceEntity(
          localSourceId = SOURCE_ID,
          workspaceId = WORKSPACE_ID,
          telegramChatId = CHAT_ID,
          title = TITLE,
          normalizedTitle = TITLE.lowercase(),
          kind = "OWNED_STORAGE",
          username = null,
          description = "Encrypted on-device storage. Works without a connection.",
          photoFileId = null,
          isConnected = true,
          isWritable = true,
          hasProtectedContent = false,
          syncMode = "PAUSED",
          lastSuccessfulSync = now,
          lastError = null,
          createdAt = now,
          updatedAt = now,
        ),
      )
    }
  }
}
