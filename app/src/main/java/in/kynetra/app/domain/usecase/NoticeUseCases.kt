package `in`.kynetra.app.domain.usecase

import `in`.kynetra.app.domain.model.Bookmark
import `in`.kynetra.app.domain.model.Notice
import `in`.kynetra.app.domain.model.Result
import kotlinx.coroutines.flow.Flow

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

interface GetNoticeDetail {
    operator fun invoke(noticeId: String): Flow<Result<Notice>>
}

interface SearchNotices {
    operator fun invoke(query: String, page: Int): Flow<Result<List<Notice>>>
}

interface ToggleBookmark {
    operator fun invoke(notice: Notice): Result<Bookmark>
}

interface GetBookmarks {
    operator fun invoke(): Flow<Result<List<Bookmark>>>
}

interface CheckForUpdates {
    operator fun invoke(manual: Boolean = false): Result<UpdateInfo?>
}
