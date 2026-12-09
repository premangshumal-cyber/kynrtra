package `in`.kynetra.app.domain.model

import java.time.LocalDate

/**
 * Domain model for a public notice.
 */
data class Notice(
    val id: String,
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
    val isUrgent: Boolean = false,
    val daysLeft: Long? = null
) {
    fun formattedDeadline(): String {
        val today = LocalDate.now(java.time.ZoneId.of("Asia/Kolkata"))
        val closesDate = closes?.let { LocalDate.parse(it) } ?: return "Deadline not stated"
        val days = java.time.temporal.ChronoUnit.DAYS.between(today, closesDate)
        return when {
            status == "archived" || days < 0 -> "Closed"
            status == "upcoming" -> "Upcoming"
            days == 0L -> "Closes today"
            days == 1L -> "1 day left"
            else -> "$days days left"
        }
    }

    fun formattedDate(date: String?): String? {
        return date?.let {
            try {
                LocalDate.parse(it).format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy", java.util.Locale.UK))
            } catch (e: Exception) {
                it
            }
        }
    }
}

/**
 * Domain model for a saved bookmark.
 */
data class Bookmark(
    val id: String,
    val title: String,
    val kind: String?,
    val region: String?,
    val closes: String?,
    val status: String?,
    val terms: String?,
    val path: String?,
    val savedAt: Long
)

/**
 * Domain model for app update information.
 */
data class UpdateInfo(
    val latestVersionCode: Int,
    val latestVersionName: String,
    val minSupportedVersionCode: Int,
    val apkUrl: String?,
    val sha256: String?,
    val releaseNotes: String?,
    val forceUpdate: Boolean
)

/**
 * Result type for use cases.
 */
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Throwable) : Result<Nothing>()
}
