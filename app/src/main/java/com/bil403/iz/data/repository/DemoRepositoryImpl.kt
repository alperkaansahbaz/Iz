package com.bil403.iz.data.repository

import android.content.res.AssetManager
import com.bil403.iz.data.local.dao.DemoDao
import com.bil403.iz.data.local.entity.DiaryEntryEntity
import com.bil403.iz.data.local.entity.UserListEntity
import com.bil403.iz.data.local.entity.UserMovieStateEntity
import com.bil403.iz.data.mapper.toEntity
import com.bil403.iz.data.remote.dto.MovieDto
import com.bil403.iz.di.IoDispatcher
import com.bil403.iz.domain.repository.DemoRepository
import com.bil403.iz.domain.repository.SessionProvider
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject

/** Veriyi uygulamanın içindeki JSON'dan okur: internet olmadan da çalışır. */
class DemoRepositoryImpl @Inject constructor(
    private val assets: AssetManager,
    private val demoDao: DemoDao,
    private val session: SessionProvider,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : DemoRepository {

    override suspend fun load() = session.withUser { userId ->
        // Dosya okuma disk işidir: IO havuzunda yapılır, Main Thread beklemez (Hafta 3: Dispatchers).
        val seed = withContext(ioDispatcher) {
            assets.open(SEED_FILE).bufferedReader().use { Gson().fromJson(it, DemoSeed::class.java) }
        }
        // Tarihler "kaç gün önce" olarak yazılı: sunum günü de güncel görünür.
        val today = LocalDate.now()
        demoDao.replace(
            userId = userId,
            movies = seed.movies.mapNotNull { it.toEntity() },
            entries = seed.entries.mapIndexed { index, entry ->
                entry.toEntity(userId, today, createdAt = -(index + 1L))
            },
            states = (seed.liked + seed.watchlist).distinct().map { movieId ->
                UserMovieStateEntity(
                    userId = userId,
                    movieId = movieId,
                    isLiked = movieId in seed.liked,
                    inWatchlist = movieId in seed.watchlist,
                    likedAt = DEMO_MARK.takeIf { movieId in seed.liked },
                    watchlistedAt = DEMO_MARK.takeIf { movieId in seed.watchlist },
                )
            },
            lists = seed.lists.map { list ->
                UserListEntity(userId = userId, name = list.name, createdAt = DEMO_MARK) to list.movieIds
            },
        )
    }

    override suspend fun clear() = session.withUser { userId -> demoDao.clear(userId) }

    private data class DemoSeed(
        @SerializedName("movies") val movies: List<MovieDto>,
        @SerializedName("entries") val entries: List<DemoEntry>,
        @SerializedName("liked") val liked: List<Int>,
        @SerializedName("watchlist") val watchlist: List<Int>,
        @SerializedName("lists") val lists: List<DemoList>,
    )

    private data class DemoList(
        @SerializedName("name") val name: String,
        @SerializedName("movie_ids") val movieIds: List<Int>,
    )

    private data class DemoEntry(
        @SerializedName("movie_id") val movieId: Int,
        @SerializedName("days_ago") val daysAgo: Long,
        @SerializedName("rating_half") val ratingHalf: Int?,
        @SerializedName("review") val review: String?,
        @SerializedName("is_rewatch") val isRewatch: Boolean,
    ) {
        fun toEntity(userId: Long, today: LocalDate, createdAt: Long) = DiaryEntryEntity(
            userId = userId,
            movieId = movieId,
            watchedOn = today.minusDays(daysAgo),
            ratingHalf = ratingHalf,
            review = review,
            isRewatch = isRewatch,
            createdAt = createdAt,
        )
    }

    private companion object {
        const val SEED_FILE = "demo_seed.json"
        const val DEMO_MARK = -1L
    }
}
