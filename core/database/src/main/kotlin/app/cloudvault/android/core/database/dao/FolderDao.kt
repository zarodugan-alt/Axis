package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.FolderEntity
import app.cloudvault.android.core.database.entity.FolderItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(folder: FolderEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(folders: List<FolderEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun addToFolder(folderItem: FolderItemEntity)

  @Query("SELECT * FROM folder WHERE localFolderId = :id")
  suspend fun findById(id: String): FolderEntity?

  @Query("SELECT * FROM folder WHERE workspaceId = :workspaceId ORDER BY sortOrder, name")
  suspend fun findAllByWorkspace(workspaceId: String): List<FolderEntity>

  @Query("SELECT * FROM folder WHERE workspaceId = :workspaceId ORDER BY sortOrder, name")
  fun observeAllByWorkspace(workspaceId: String): Flow<List<FolderEntity>>

  @Query("SELECT * FROM folder WHERE workspaceId = :workspaceId AND parentFolderId IS NULL ORDER BY sortOrder, name")
  suspend fun findRootFolders(workspaceId: String): List<FolderEntity>

  @Query("SELECT * FROM folder WHERE workspaceId = :workspaceId AND parentFolderId = :parentId ORDER BY sortOrder, name")
  suspend fun findChildren(workspaceId: String, parentId: String): List<FolderEntity>

  @Query("SELECT * FROM folder_item WHERE folderId = :folderId")
  suspend fun findItemsInFolder(folderId: String): List<FolderItemEntity>

  @Query("DELETE FROM folder_item WHERE folderId = :folderId AND itemId = :itemId")
  suspend fun removeFromFolder(folderId: String, itemId: String)

  @Query("DELETE FROM folder WHERE localFolderId = :id")
  suspend fun deleteFolder(id: String)
}
