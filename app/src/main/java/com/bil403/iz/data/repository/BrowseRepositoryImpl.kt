package com.bil403.iz.data.repository

import com.bil403.iz.data.mapper.toDataError
import com.bil403.iz.data.mapper.toDomain
import com.bil403.iz.data.mapper.toOption
import com.bil403.iz.data.mapper.toQueryParams
import com.bil403.iz.data.remote.TmdbApiService
import com.bil403.iz.domain.model.BrowseFilter
import com.bil403.iz.domain.model.BrowseOption
import com.bil403.iz.domain.model.DataResult
import com.bil403.iz.domain.model.MoviePage
import com.bil403.iz.domain.repository.BrowseRepository
import kotlinx.coroutines.CancellationException
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private const val MAX_PROVIDERS = 30

@Singleton
class BrowseRepositoryImpl @Inject constructor(private val api: TmdbApiService) : BrowseRepository {

    override suspend fun movies(filter: BrowseFilter, page: Int): DataResult<MoviePage> = request {
        api.discover(filter.toQueryParams(LocalDate.now()), page).toDomain()
    }

    override suspend fun providers(): DataResult<List<BrowseOption>> = request {
        api.watchProviders().results.orEmpty()
            .sortedBy { it.priority ?: Int.MAX_VALUE }
            .mapNotNull { it.toOption() }
            .take(MAX_PROVIDERS)
    }

    /** Higher-order function (Hafta 1): ortak try-catch tek yerde, istek lambda olarak gelir. */
    private suspend fun <T> request(block: suspend () -> T): DataResult<T> =
        try {
            DataResult.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            DataResult.Failure(e.toDataError())
        }
}
