package com.bil403.iz.fake

import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.DataResult
import com.bil403.iz.domain.model.Feed
import com.bil403.iz.domain.model.Genre
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.model.MovieDetail
import com.bil403.iz.domain.model.RefreshResult
import com.bil403.iz.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Arayüze bağımlı olmanın ödülü: testte ağ ve veritabanı yerine bu sahte sınıf takılır. */
class FakeMovieRepository : MovieRepository {
    val trending = MutableStateFlow<List<Movie>>(emptyList())
    val popular = MutableStateFlow<List<Movie>>(emptyList())
    val genres = MutableStateFlow<List<Genre>>(emptyList())
    val movie = MutableStateFlow<Movie?>(null)

    /** Çağrılınca ne olacağını test belirler. */
    var onRefresh: suspend () -> RefreshResult = { RefreshResult.Success }
    var onFetchDetail: suspend () -> DataResult<MovieDetail> = { DataResult.Failure(DataError.UNKNOWN) }

    override fun observeFeed(feed: Feed): Flow<List<Movie>> =
        if (feed == Feed.TRENDING) trending else popular

    override fun observeGenres(): Flow<List<Genre>> = genres

    override fun observeMovie(movieId: Int): Flow<Movie?> = movie

    override suspend fun refreshDiscover(): RefreshResult = onRefresh()

    override suspend fun fetchDetail(movieId: Int): DataResult<MovieDetail> = onFetchDetail()
}

fun testMovie(id: Int, vararg genreIds: Int) =
    Movie(id, "Film $id", "", null, null, null, 7.0, genreIds.toList())
