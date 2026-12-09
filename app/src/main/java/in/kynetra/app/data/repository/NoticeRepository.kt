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
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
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
        emit(
            runCatching { fetchNotices(kind, query, region, subject, page, archive) }
                .fold(
                    onSuccess = { Result.Success(it) },
                    onFailure = { Result.Error(it) }
                )
        )
    }

    override fun invoke(noticeId: String): Flow<Result<Notice>> = flow {
        emit(
            runCatching { fetchNoticeDetail(noticeId) }
                .fold(
                    onSuccess = { Result.Success(it) },
                    onFailure = { Result.Error(it) }
                )
        )
    }

    override fun invoke(query: String, page: Int): Flow<Result<List<Notice>>> = flow {
        emit(
            runCatching { searchNotices(query, page) }
                .fold(
                    onSuccess = { Result.Success(it) },
                    onFailure = { Result.Error(it) }
                )
        )
    }

    private suspend fun fetchNotices(
        kind: String, query: String?, region: String?, subject: String?, page: Int, archive: Boolean
    ): List<Notice> {
        try {
            val response = api.getNotices(kind, query, region, subject, page, if (archive) 1 else 0)
                .first()
            val notices = NoticeMapper.toDomainList(response)
            val entities = notices.map { NoticeMapper.toEntity(it) }
            scope.launch(Dispatchers.IO) { noticeDao.insertAll(entities) }
            return notices
        } catch (e: Exception) {
            return noticeDao.getByKind(kind).first().map { NoticeMapper.toDomain(it) }
        }
    }

    private suspend fun fetchNoticeDetail(noticeId: String): Notice {
        val cached = noticeDao.getById(noticeId)
        if (cached != null) return NoticeMapper.toDomain(cached)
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
            return noticeDao.search("%$query%").map { NoticeMapper.toDomain(it) }
        }
    }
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
        return runBlocking {
            val existing = bookmarkDao.getById(notice.id)
            if (existing != null) {
                bookmarkDao.delete(entityToEntity(Bookmark(
                    id = existing.id,
                    title = existing.title,
                    kind = existing.kind,
                    region = existing.region,
                    closes = existing.closes,
                    status = existing.status,
                    terms = existing.terms,
                    path = existing.path,
                    savedAt = existing.savedAt
                )))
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
                bookmarkDao.insert(entityToEntity(bookmark))
                Result.Success(bookmark)
            }
        }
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

class UpdateRepositoryImpl(
    private val api: KynetraApi
) : CheckForUpdates {

    override fun invoke(manual: Boolean = false): Result<UpdateInfo?> {
        return try {
            val manifest = api.getUpdateManifest().first()
            Result.Success(toDomain(manifest))
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    private fun toDomain(manifest: `in`.kynetra.app.data.remote.dto.UpdateManifest): UpdateInfo =
        UpdateInfo(
            latestVersionCode = manifest.latestVersionCode,
            latestVersionName = manifest.latestVersionName,
            minSupportedVersionCode = manifest.minSupportedVersionCode,
            apkUrl = manifest.apkUrl,
            sha256 = manifest.sha256,
            releaseNotes = manifest.releaseNotes,
            forceUpdate = manifest.forceUpdate ?: false
        )
}
