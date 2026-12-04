package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.FolderItemEntity

@Dao
interface FolderItemDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(folderItem: FolderItemEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun addToFolder(folderItem: FolderItemEntity)

  @Query("SELECT * FROM folder_item WHERE folderId = :folderId")
  suspend fun findByFolder(folderId: String): List<FolderItemEntity>

  @Query("DELETE FROM folder_item WHERE folderId = :folderId AND itemId = :itemId")
  suspend fun remove(folderId: String, itemId: String)
}
