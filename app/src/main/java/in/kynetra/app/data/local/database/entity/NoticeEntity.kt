package `in`.kynetra.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

/**
 * Room entity for a cached notice.
 */
@Entity(tableName = "notices")
data class NoticeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val kind: String,
    val status: String,
    val region: String,
    val closes: String?,
    val description: String,
    val institution: String?,
    val subject: String?,
    val qualification: String?,
    val opens: String?,
    val reference: String?,
    val verified: String?,
    val officialUrl: String?,
    val pdfUrl: String?,
    val applicationUrl: String?,
    val amendmentUrl: String?,
    val path: String?,
    val updatedAt: Long?,
    val isUrgent: Boolean,
    val daysLeft: Long?,
    val cachedAt: Long = System.currentTimeMillis()
)

/**
 * Room entity for a saved bookmark.
 */
@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val title: String,
    val kind: String?,
    val region: String?,
    val closes: String?,
    val status: String?,
    val terms: String?,
    val path: String?,
    val savedAt: Long = System.currentTimeMillis()
)
