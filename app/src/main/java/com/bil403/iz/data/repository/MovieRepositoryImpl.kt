package com.bil403.iz.data.repository

import com.bil403.iz.data.local.dao.MovieDao
import com.bil403.iz.data.mapper.toDataError
import com.bil403.iz.data.mapper.toDomain
import com.bil403.iz.data.mapper.toEntity
import com.bil403.iz.data.remote.TmdbApiService
import com.bil403.iz.data.remote.dto.MoviePageDto
import com.bil403.iz.domain.model.DataResult
import com.bil403.iz.domain.model.Feed
import com.bil403.iz.domain.model.Genre
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.model.MovieDetail
import com.bil403.iz.domain.model.RefreshResult
import com.bil403.iz.domain.repository.MovieRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Sözleşmenin gerçek hali. İş mantığı içermez: veriyi getirir, çevirir ve taşır (Hafta 4). */
@Singleton
class MovieRepositoryImpl @Inject constructor(
    private val api: TmdbApiService,
    private val movieDao: MovieDao,
) : MovieRepository {

    override fun observeFeed(feed: Feed): Flow<List<Movie>> =
        movieDao.observeFeed(feed).map { entities -> entities.map { it.toDomain() } }

    override fun observeGenres(): Flow<List<Genre>> =
        movieDao.observeGenres().map { entities -> entities.map { it.toDomain() } }

    override fun observeMovie(movieId: Int): Flow<Movie?> =
        movieDao.observeMovie(movieId).map { it?.toDomain() }

    override suspend fun refreshDiscover(): RefreshResult =
        try {
            // Üç istek aynı anda uçar; biri hata verirse diğerleri de iptal edilir (Structured Concurrency).
            coroutineScope {
                val trending = async { api.trendingMovies() }
                val popular = async { api.popularMovies() }
                val genres = async { api.genres() }

                // Önce diske yaz. Ekranı güncelleyen, Room'un Flow'u olacak (SSOT).
                movieDao.upsertGenres(genres.await().genres.orEmpty().mapNotNull { it.toEntity() })
                movieDao.replaceFeed(Feed.TRENDING, trending.await().toEntities())
                movieDao.replaceFeed(Feed.POPULAR, popular.await().toEntities())
            }
            RefreshResult.Success
        } catch (e: CancellationException) {
            throw e   // İptal bir hata değildir; yutulursa coroutine iptali bozulur.
        } catch (e: Exception) {
            RefreshResult.Failure(e.toDataError())
        }

    override suspend fun fetchDetail(movieId: Int): DataResult<MovieDetail> =
        try {
            val dto = api.movieDetail(movieId)
            // Film Keşfet'te hiç görünmemiş olabilir (ör. aramadan gelindi). Önce movies'e yazılır,
            // yoksa beğeni kaydının yabancı anahtarı işaret edecek satır bulamazdı.
            dto.toEntity()?.let { movieDao.upsertMovies(listOf(it)) }
            DataResult.Success(dto.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            DataResult.Failure(e.toDataError())
        }

    override suspend fun search(query: String): DataResult<List<Movie>> =
        try {
            DataResult.Success(api.searchMovies(query).toEntities().map { it.toDomain() })
        } catch (e: CancellationException) {
            throw e   // Yeni harf yazılınca flatMapLatest bu isteği iptal eder; hata sayılmamalı.
        } catch (e: Exception) {
            DataResult.Failure(e.toDataError())
        }

    private fun MoviePageDto.toEntities() =
        results.orEmpty().mapNotNull { it.toEntity() }.distinctBy { it.id }
}
