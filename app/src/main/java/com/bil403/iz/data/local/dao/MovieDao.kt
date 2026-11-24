package com.bil403.iz.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.bil403.iz.data.local.entity.FeedEntryEntity
import com.bil403.iz.data.local.entity.GenreEntity
import com.bil403.iz.data.local.entity.MovieEntity
import com.bil403.iz.domain.model.Feed
import kotlinx.coroutines.flow.Flow

/** Okumalar Flow (reaktif), yazmalar suspend (Main Thread korunur). Hafta 4. */
@Dao
interface MovieDao {

    /** Tablo her değiştiğinde Room bu sorguyu kendiliğinden yeniden çalıştırıp yeni listeyi yayar. */
    @Query(
        """
        SELECT m.* FROM movies AS m
        INNER JOIN feed_entries AS f ON f.movie_id = m.id
        WHERE f.feed = :feed
        ORDER BY f.position
        """,
    )
    fun observeFeed(feed: Feed): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE id = :movieId")
    fun observeMovie(movieId: Int): Flow<MovieEntity?>

    @Query("SELECT * FROM genres ORDER BY name")
    fun observeGenres(): Flow<List<GenreEntity>>

    /**
     * REPLACE değil UPSERT: REPLACE çakışmada satırı SİLİP yeniden ekler. movies'e CASCADE ile
     * bağlı tablolardaki kayıtlar da silinirdi. Upsert satırı silmeden günceller.
     */
    @Upsert
    suspend fun upsertMovies(movies: List<MovieEntity>)

    @Upsert
    suspend fun upsertGenres(genres: List<GenreEntity>)

    @Query("DELETE FROM feed_entries WHERE feed = :feed")
    suspend fun clearFeed(feed: Feed)

    @Insert
    suspend fun insertFeedEntries(entries: List<FeedEntryEntity>)

    /** Hiçbir listede, günlükte ya da kütüphanede geçmeyen filmler (ör. aramadan bakılıp geçilenler). */
    @Query(
        """
        DELETE FROM movies WHERE id NOT IN (SELECT movie_id FROM feed_entries)
            AND id NOT IN (SELECT movie_id FROM diary_entries)
            AND id NOT IN (SELECT movie_id FROM user_movie_state)
            AND id NOT IN (SELECT movie_id FROM list_items)
        """,
    )
    suspend fun deleteUnreferenced()

    /** Üç adım tek atomik işlem (ACID): yarıda kalırsa hepsi geri alınır, liste boş kalmaz. */
    @Transaction
    suspend fun replaceFeed(feed: Feed, movies: List<MovieEntity>) {
        upsertMovies(movies)
        clearFeed(feed)
        insertFeedEntries(movies.mapIndexed { index, movie -> FeedEntryEntity(feed, index, movie.id) })
    }
}
