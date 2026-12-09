package `in`.kynetra.app.data.repository

import android.content.Context
import `in`.kynetra.app.data.local.database.AppDatabase
import `in`.kynetra.app.data.local.database.dao.BookmarkDao
import `in`.kynetra.app.data.local.database.dao.NoticeDao
import `in`.kynetra.app.data.local.database.entity.BookmarkEntity
import `in`.kynetra.app.data.local.database.entity.NoticeEntity
import `in`.kynetra.app.data.local.prefs.SecurePrefs
import `in`.kynetra.app.data.remote.api.KynetraApi
import `in`.kynetra.app.data.remote.dto.NoticeResponse
import `in`.kynetra.app.data.remote.mapper.NoticeMapper
import `in`.kynetra.app.domain.model.Bookmark
import `in`.kynetra.app.domain.model.Notice
import `in`.kynetra.app.domain.model.Result
import `in`.kynetra.app.domain.usecase.GetBookmarks
import `in`.kynetra.app.domain.usecase.GetNotices
import `in`.kynetra.app.domain.usecase.GetNoticeDetail
import `in`.kynetra.app.domain.usecase.SearchNotices
import `in`.kynetra.app.domain.usecase.ToggleBookmark
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NoticeRepositoryImpl(
    private val api: KynetraApi,
    private val context: Context,
    private val scope: CoroutineScope
) : GetNotices, GetNoticeDetail, SearchNotices {

    private val db: AppDatabase by lazy { AppDatabase.getDatabase(context) }
    private val noticeDao: NoticeDao by lazy { db.noticeDao() }

    override fun invoke(
        kind: String,
        query: String?,
        region: String?,
        subject: String?,
        page: Int,
        archive: Boolean
    ): Flow<Result<List<Notice>>> = flow {
        emit(Result.Success(fetchNotices(kind, query, region, subject, page, archive)))
    }

    override fun invoke(noticeId: String): Flow<Result<Notice>> = flow {
        emit(Result.Success(fetchNoticeDetail(noticeId)))
    }

    override fun invoke(query: String, page: Int): Flow<Result<List<Notice>>> = flow {
        emit(Result.Success(searchNotices(query, page)))
    }

    private suspend fun fetchNotices(
        kind: String, query: String?, region: String?, subject: String?, page: Int, archive: Boolean
    ): List<Notice> {
        try {
            val response = api.getNotices(kind, query, region, subject, page, if (archive) 1 else 0)
                .first()
            val notices = NoticeMapper.toDomainList(response)
            // Cache in Room
            val entities = notices.map {
                NoticeEntity(
                    id = it.id,
                    title = it.title,
                    kind = it.kind,
                    status = it.status,
                    region = it.region,
                    closes = it.closes,
                    description = it.description,
                    institution = it.institution,
                    subject = it.subject,
                    qualification = it.qualification,
                    opens = it.opens,
                    reference = it.reference,
                    verified = it.verified,
                    officialUrl = it.officialUrl,
                    pdfUrl = it.pdfUrl,
                    applicationUrl = it.applicationUrl,
                    amendmentUrl = it.amendmentUrl,
                    path = it.path,
                    updatedAt = it.updatedAt,
                    isUrgent = it.isUrgent,
                    daysLeft = it.daysLeft
                )
            }
            scope.launch { noticeDao.insert(entities) }
            return notices
        } catch (e: Exception) {
            // Fallback to cache
            return noticeDao.getByKind(kind).first().map { entityToDomain(it) }
        }
    }

    private suspend fun fetchNoticeDetail(noticeId: String): Notice {
        val cached = noticeDao.getById(noticeId)
        if (cached != null) return entityToDomain(cached)
        try {
            val response = api.getNoticeById(noticeId).first()
            return NoticeMapper.toDomainDetail(response) ?: throw Exception("Notice not found")
        } catch (e: Exception) {
            throw e
        }
    }

    private suspend fun searchNotices(query: String, page: Int): List<Notice> {
        try {
            val response = api.searchNotices(query, page).first()
            return NoticeMapper.toDomainList(response)
        } catch (e: Exception) {
            return noticeDao.search("%$query%").map { entityToDomain(it) }
        }
    }

    private fun entityToDomain(entity: NoticeEntity): Notice =
        Notice(
            id = entity.id,
            title = entity.title,
            kind = entity.kind,
            status = entity.status,
            region = entity.region,
            closes = entity.closes,
            description = entity.description,
            institution = entity.institution,
            subject = entity.subject,
            qualification = entity.qualification,
            opens = entity.opens,
            reference = entity.reference,
            verified = entity.verified,
            officialUrl = entity.officialUrl,
            pdfUrl = entity.pdfUrl,
            applicationUrl = entity.applicationUrl,
            amendmentUrl = entity.amendmentUrl,
            path = entity.path,
            updatedAt = entity.updatedAt,
            isUrgent = entity.isUrgent,
            daysLeft = entity.daysLeft
        )
}

class BookmarkRepositoryImpl(
    private val context: Context,
    private val securePrefs: SecurePrefs
) : GetBookmarks, ToggleBookmark {

    private val db: AppDatabase by lazy { AppDatabase.getDatabase(context) }
    private val bookmarkDao: BookmarkDao by lazy { db.bookmarkDao() }

    override fun invoke(): Flow<Result<List<Bookmark>>> = bookmarkDao.getAll().map { entities ->
        Result.Success(entities.map { entityToDomain(it) })
    }

    override fun invoke(notice: Notice): Result<Bookmark> {
        val existing = bookmarkDao.getById(notice.id)
        return if (existing != null) {
            bookmarkDao.delete(BookmarkEntity(
                id = existing.id,
                title = existing.title,
                kind = existing.kind,
                region = existing.region,
                closes = existing.closes,
                status = existing.status,
                terms = existing.terms,
                path = existing.path,
                savedAt = existing.savedAt
            ))
            Result.Error(Exception("Removed"))
        } else {
            val bookmark = Bookmark(
                id = notice.id,
                title = notice.title,
                kind = notice.kind,
                region = notice.region,
                closes = notice.closes,
                status = notice.status,
                terms = notice.subject,
                path = notice.path,
                savedAt = System.currentTimeMillis()
            )
            scopeLaunch { bookmarkDao.insert(entityToEntity(bookmark)) }
            Result.Success(bookmark)
        }
    }

    private fun scopeLaunch(block: suspend () -> Unit) = kotlinx.coroutines.GlobalScope.launch {
        block()
    }

    private fun entityToDomain(entity: BookmarkEntity): Bookmark =
        Bookmark(
            id = entity.id,
            title = entity.title,
            kind = entity.kind,
            region = entity.region,
            closes = entity.closes,
            status = entity.status,
            terms = entity.terms,
            path = entity.path,
            savedAt = entity.savedAt
        )

    private fun entityToEntity(bookmark: Bookmark): BookmarkEntity =
        BookmarkEntity(
            id = bookmark.id,
            title = bookmark.title,
            kind = bookmark.kind,
            region = bookmark.region,
            closes = bookmark.closes,
            status = bookmark.status,
            terms = bookmark.terms,
            path = bookmark.path,
            savedAt = bookmark.savedAt
        )
}
