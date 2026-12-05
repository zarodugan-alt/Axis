package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.ItemTagEntity

@Dao
interface ItemTagDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(itemTag: ItemTagEntity)

  @Query("DELETE FROM item_tag WHERE itemId = :itemId AND tagId = :tagId")
  suspend fun delete(itemId: String, tagId: String)

  @Query("SELECT * FROM item_tag WHERE tagId = :tagId")
  suspend fun findByTag(tagId: String): List<ItemTagEntity>
}
