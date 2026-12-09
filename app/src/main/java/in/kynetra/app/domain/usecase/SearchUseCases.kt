package `in`.kynetra.app.domain.usecase

import `in`.kynetra.app.domain.model.RecentSearch
import `in`.kynetra.app.domain.model.Result
import kotlinx.coroutines.flow.Flow

interface SaveRecentSearch {
    operator fun invoke(query: String): Result<Unit>
}

interface GetRecentSearches {
    operator fun invoke(): Flow<Result<List<RecentSearch>>>
}

interface ClearRecentSearches {
    operator fun invoke(): Result<Unit>
}
