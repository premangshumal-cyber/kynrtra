package `in`.kynetra.app.data.local.database.dao

import androidx.room.*
import `in`.kynetra.app.data.local.database.entity.RecentSearchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentSearchDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(search: RecentSearchEntity)

    @Query("DELETE FROM recent_searches WHERE query = :query")
    suspend fun deleteByQuery(query: String)

    @Query("SELECT * FROM recent_searches ORDER BY searchedAt DESC LIMIT 10")
    fun getRecent(): Flow<List<RecentSearchEntity>>

    @Query("DELETE FROM recent_searches")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM recent_searches")
    suspend fun count(): Int
}
