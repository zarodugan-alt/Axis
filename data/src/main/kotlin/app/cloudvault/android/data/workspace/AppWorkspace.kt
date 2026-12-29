package app.cloudvault.android.data.workspace

import app.cloudvault.android.core.database.AppDatabase
import app.cloudvault.android.core.database.dao.WorkspaceDao
import app.cloudvault.android.core.database.entity.WorkspaceEntity

/** Local Room workspace for indexing Telegram channels and their file metadata. */
object AppWorkspace {
  const val WORKSPACE_ID = "workspace-1"

  /** Legacy source id kept only to hide old local-vault records without deleting user data. */
  const val LEGACY_LOCAL_SOURCE_ID = "local-vault"

  suspend fun ensure(db: AppDatabase) = ensure(db.workspaceDao())

  suspend fun ensure(workspaceDao: WorkspaceDao) {
    val current = workspaceDao.findById(WORKSPACE_ID)
    val now = System.currentTimeMillis()
    if (current == null) {
      workspaceDao.insert(
        WorkspaceEntity(
          localWorkspaceId = WORKSPACE_ID,
          telegramUserId = 0L,
          credentialProfileId = "default",
          displayName = "Telegram Files",
          createdAt = now,
          updatedAt = now,
        ),
      )
    } else if (current.displayName == "Personal Vault" || current.displayName == "Local Vault") {
      workspaceDao.insert(current.copy(displayName = "Telegram Files", updatedAt = now))
    }
  }
}
