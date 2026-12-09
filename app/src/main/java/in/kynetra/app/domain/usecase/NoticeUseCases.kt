package `in`.kynetra.app.domain.usecase

import `in`.kynetra.app.domain.model.Notice
import `in`.kynetra.app.domain.model.Result
import kotlinx.coroutines.flow.Flow

/**
 * Use case to fetch a paginated list of notices.
 */
interface GetNotices {
    operator fun invoke(
        kind: String,
        query: String?,
        region: String?,
        subject: String?,
        page: Int,
        archive: Boolean
    ): Flow<Result<List<Notice>>>
}

/**
 * Use case to fetch a single notice detail by ID.
 */
interface GetNoticeDetail {
    operator fun invoke(noticeId: String): Flow<Result<Notice>>
}

/**
 * Use case to search notices by title/institute/subject.
 */
interface SearchNotices {
    operator fun invoke(
        query: String,
        page: Int
    ): Flow<Result<List<Notice>>>
}

/**
 * Use case to toggle a bookmark on a notice.
 */
interface ToggleBookmark {
    operator fun invoke(notice: Notice): Result<Bookmark>
}

/**
 * Use case to get all saved bookmarks.
 */
interface GetBookmarks {
    operator fun invoke(): Flow<Result<List<Bookmark>>>
}

/**
 * Use case to check for app updates.
 */
interface CheckForUpdates {
    operator fun invoke(manual: Boolean = false): Result<UpdateInfo?>
}
