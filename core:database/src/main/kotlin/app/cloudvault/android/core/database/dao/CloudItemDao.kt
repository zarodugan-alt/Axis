package app.cloudvault.android.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import app.cloudvault.android.core.database.entity.CloudItemEntity

@Dao
interface CloudItemDao {

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<CloudItemEntity>)

  @Query("SELECT * FROM cloud_item WHERE sourceId = :sourceId")
  suspend fun findBySource(sourceId: String): List<CloudItemEntity>

  @Query("DELETE FROM cloud_item WHERE itemId = :itemId")
  suspend fun deleteByItemId(itemId: String)
}
