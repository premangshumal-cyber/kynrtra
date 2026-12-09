package `in`.kynetra.app.data.local.database.dao

import androidx.room.*
import `in`.kynetra.app.data.local.database.entity.BookmarkEntity
import `in`.kynetra.app.data.local.database.entity.NoticeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoticeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notices: List<NoticeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notice: NoticeEntity)

    @Query("DELETE FROM notices")
    suspend fun deleteAll()

    @Query("SELECT * FROM notices WHERE kind = :kind ORDER BY cachedAt DESC")
    fun getByKind(kind: String): Flow<List<NoticeEntity>>

    @Query("SELECT * FROM notices WHERE id = :id")
    suspend fun getById(id: String): NoticeEntity?

    @Query("SELECT * FROM notices WHERE title LIKE :query OR institution LIKE :query ORDER BY cachedAt DESC LIMIT 50")
    suspend fun search(query: String): List<NoticeEntity>

    @Query("SELECT * FROM notices ORDER BY cachedAt DESC LIMIT :limit")
    suspend fun getRecent(limit: Int): List<NoticeEntity>

    @Query("DELETE FROM notices WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface BookmarkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity)

    @Delete
    suspend fun delete(bookmark: BookmarkEntity)

    @Query("SELECT * FROM bookmarks ORDER BY savedAt DESC")
    fun getAll(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE id = :id")
    suspend fun getById(id: String): BookmarkEntity?

    @Query("DELETE FROM bookmarks")
    suspend fun deleteAll()
}
