package `in`.kynetra.app.data.repository

import android.content.Context
import `in`.kynetra.app.data.local.database.AppDatabase
import `in`.kynetra.app.data.local.database.dao.RecentSearchDao
import `in`.kynetra.app.data.local.database.entity.RecentSearchEntity
import `in`.kynetra.app.domain.model.RecentSearch
import `in`.kynetra.app.domain.model.Result
import `in`.kynetra.app.domain.usecase.ClearRecentSearches
import `in`.kynetra.app.domain.usecase.GetRecentSearches
import `in`.kynetra.app.domain.usecase.SaveRecentSearch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking

class SearchRepositoryImpl(
    private val context: Context
) : SaveRecentSearch, GetRecentSearches, ClearRecentSearches {

    private val db: AppDatabase by lazy { AppDatabase.getDatabase(context) }
    private val recentSearchDao: RecentSearchDao by lazy { db.recentSearchDao() }

    override fun invoke(query: String): Result<Unit> {
        return runBlocking {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) {
                Result.Error(IllegalArgumentException("Query cannot be empty"))
            } else if (recentSearchDao.count() >= 50) {
                // Remove oldest before adding new
                val recent = recentSearchDao.getRecent().first()
                if (recent.isNotEmpty()) {
                    recentSearchDao.deleteByQuery(recent.last().query)
                }
                recentSearchDao.insert(RecentSearchEntity(query = trimmed))
                Result.Success(Unit)
            } else {
                recentSearchDao.insert(RecentSearchEntity(query = trimmed))
                Result.Success(Unit)
            }
        }
    }

    override fun invoke(): Flow<Result<List<RecentSearch>>> = recentSearchDao.getRecent().map { entities ->
        Result.Success(entities.map { entityToDomain(it) })
    }

    override fun invoke(): Result<Unit> {
        return runBlocking {
            recentSearchDao.deleteAll()
            Result.Success(Unit)
        }
    }

    private fun entityToDomain(entity: RecentSearchEntity): RecentSearch =
        RecentSearch(query = entity.query, searchedAt = entity.searchedAt)
}
