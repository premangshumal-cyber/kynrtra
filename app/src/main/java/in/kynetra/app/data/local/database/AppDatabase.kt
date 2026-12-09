package `in`.kynetra.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import `in`.kynetra.app.data.local.database.entity.BookmarkEntity
import `in`.kynetra.app.data.local.database.entity.NoticeEntity
import `in`.kynetra.app.data.local.database.entity.RecentSearchEntity
import `in`.kynetra.app.data.local.database.dao.BookmarkDao
import `in`.kynetra.app.data.local.database.dao.NoticeDao
import `in`.kynetra.app.data.local.database.dao.RecentSearchDao

@Database(
    entities = [NoticeEntity::class, BookmarkEntity::class, RecentSearchEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noticeDao(): NoticeDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun recentSearchDao(): RecentSearchDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kynetra_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                .also { INSTANCE = it }
            }
        }
    }
}
