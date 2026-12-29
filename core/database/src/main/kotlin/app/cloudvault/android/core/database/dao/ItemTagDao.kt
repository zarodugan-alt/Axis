package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.ItemTagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemTagDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(itemTag: ItemTagEntity)

  @Query("SELECT * FROM item_tag WHERE itemId = :itemId")
  suspend fun findTagsForItem(itemId: String): List<ItemTagEntity>

  @Query("SELECT * FROM item_tag WHERE itemId = :itemId")
  fun observeTagsForItem(itemId: String): Flow<List<ItemTagEntity>>

  @Query("DELETE FROM item_tag WHERE itemId = :itemId AND tagId = :tagId")
  suspend fun remove(itemId: String, tagId: String)

  @Query("SELECT * FROM item_tag")
  suspend fun findAll(): List<ItemTagEntity>
}
