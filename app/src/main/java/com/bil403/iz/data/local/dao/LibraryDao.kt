package com.bil403.iz.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.bil403.iz.data.local.entity.MovieEntity
import com.bil403.iz.data.local.entity.UserMovieStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {

    @Query("SELECT * FROM user_movie_state WHERE movie_id = :movieId")
    fun observe(movieId: Int): Flow<UserMovieStateEntity?>

    @Query("SELECT * FROM user_movie_state WHERE movie_id = :movieId")
    suspend fun find(movieId: Int): UserMovieStateEntity?

    /** İndeksli sütunlar üzerinden süzme: tablo baştan sona taranmaz (Hafta 4: @Index). */
    @Query(
        """
        SELECT m.* FROM movies AS m
        INNER JOIN user_movie_state AS s ON s.movie_id = m.id
        WHERE s.is_liked = 1
        ORDER BY s.liked_at DESC
        """,
    )
    fun observeLiked(): Flow<List<MovieEntity>>

    @Query(
        """
        SELECT m.* FROM movies AS m
        INNER JOIN user_movie_state AS s ON s.movie_id = m.id
        WHERE s.in_watchlist = 1
        ORDER BY s.watchlisted_at DESC
        """,
    )
    fun observeWatchlist(): Flow<List<MovieEntity>>

    @Upsert
    suspend fun upsert(state: UserMovieStateEntity)

    /**
     * Oku → değiştir → yaz. @Transaction olmasa iki hızlı dokunuş aynı eski değeri okuyup
     * birbirini ezebilirdi (Hafta 4: Race Condition). copy(): sadece değişen alan yenilenir.
     */
    @Transaction
    suspend fun toggleLiked(movieId: Int, now: Long) {
        val current = find(movieId) ?: UserMovieStateEntity(movieId)
        val liked = !current.isLiked
        upsert(current.copy(isLiked = liked, likedAt = now.takeIf { liked }))
    }

    @Transaction
    suspend fun toggleWatchlist(movieId: Int, now: Long) {
        val current = find(movieId) ?: UserMovieStateEntity(movieId)
        val listed = !current.inWatchlist
        upsert(current.copy(inWatchlist = listed, watchlistedAt = now.takeIf { listed }))
    }
}
