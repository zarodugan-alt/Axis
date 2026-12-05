package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.FolderItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderItemDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(folderItem: FolderItemEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun addToFolder(folderItem: FolderItemEntity)

  @Query("SELECT * FROM folder_item WHERE folderId = :folderId")
  suspend fun findByFolder(folderId: String): List<FolderItemEntity>

  @Query("SELECT * FROM folder_item WHERE itemId = :itemId")
  fun observeByItem(itemId: String): Flow<List<FolderItemEntity>>

  @Query("DELETE FROM folder_item WHERE folderId = :folderId AND itemId = :itemId")
  suspend fun remove(folderId: String, itemId: String)

  @Query("SELECT * FROM folder_item")
  suspend fun findAll(): List<FolderItemEntity>
}
