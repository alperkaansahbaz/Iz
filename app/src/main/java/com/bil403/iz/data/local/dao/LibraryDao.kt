package com.bil403.iz.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.bil403.iz.data.local.entity.UserMovieStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {

    @Query("SELECT * FROM user_movie_state WHERE movie_id = :movieId")
    fun observe(movieId: Int): Flow<UserMovieStateEntity?>

    @Query("SELECT * FROM user_movie_state WHERE movie_id = :movieId")
    suspend fun find(movieId: Int): UserMovieStateEntity?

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
