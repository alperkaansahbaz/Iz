package com.bil403.iz.fake

import com.bil403.iz.domain.model.BrowseFilter
import com.bil403.iz.domain.model.BrowseOption
import com.bil403.iz.domain.model.DataResult
import com.bil403.iz.domain.model.MoviePage
import com.bil403.iz.domain.repository.BrowseRepository
import com.bil403.iz.domain.repository.SearchHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeBrowseRepository : BrowseRepository {
    val requestedPages = mutableListOf<Int>()
    var onMovies: suspend (Int) -> DataResult<MoviePage> = { DataResult.Success(MoviePage(emptyList(), it, 1)) }
    var onProviders: suspend () -> DataResult<List<BrowseOption>> = { DataResult.Success(emptyList()) }

    override suspend fun movies(filter: BrowseFilter, page: Int): DataResult<MoviePage> {
        requestedPages += page
        return onMovies(page)
    }

    override suspend fun providers() = onProviders()
}

class FakeSearchHistoryRepository : SearchHistoryRepository {
    val items = MutableStateFlow<List<String>>(emptyList())

    override fun observe(): Flow<List<String>> = items
    override suspend fun add(query: String) = items.update { listOf(query.trim()) + (it - query.trim()) }
    override suspend fun remove(query: String) = items.update { it - query }
    override suspend fun clear() = items.update { emptyList() }
}
