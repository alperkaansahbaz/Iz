package com.bil403.iz.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.bil403.iz.data.local.entity.DiaryEntryEntity
import com.bil403.iz.data.local.entity.DiaryEntryWithMovie
import kotlinx.coroutines.flow.Flow

/** Her sorgu kullanıcıya göre süzülür: bir hesap başkasının günlüğünü göremez, silemez. */
@Dao
interface DiaryDao {

    /** @Transaction: kayıtlar ve filmler aynı anın görüntüsünden okunur, arada değişmez. */
    @Transaction
    @Query(
        """
        SELECT d.*, COALESCE(s.is_liked, 0) AS is_liked FROM diary_entries AS d
        LEFT JOIN user_movie_state AS s ON s.movie_id = d.movie_id AND s.user_id = d.user_id
        WHERE d.user_id = :userId
        ORDER BY d.watched_on DESC, d.created_at DESC
        """,
    )
    fun observeAll(userId: Long): Flow<List<DiaryEntryWithMovie>>

    @Query("SELECT COUNT(*) FROM diary_entries WHERE user_id = :userId AND movie_id = :movieId")
    fun observeWatchCount(userId: Long, movieId: Int): Flow<Int>

    @Transaction
    @Query(
        """
        SELECT d.*, COALESCE(s.is_liked, 0) AS is_liked FROM diary_entries AS d
        LEFT JOIN user_movie_state AS s ON s.movie_id = d.movie_id AND s.user_id = d.user_id
        WHERE d.id = :entryId AND d.user_id = :userId
        """,
    )
    suspend fun find(userId: Long, entryId: Long): DiaryEntryWithMovie?

    @Insert
    suspend fun insert(entry: DiaryEntryEntity): Long

    @Update
    suspend fun update(entry: DiaryEntryEntity)

    @Query("DELETE FROM diary_entries WHERE id = :entryId AND user_id = :userId")
    suspend fun delete(userId: Long, entryId: Long)

    @Query(
        """
        UPDATE user_movie_state SET in_watchlist = 0, watchlisted_at = NULL
        WHERE user_id = :userId AND movie_id = :movieId
        """,
    )
    suspend fun removeFromWatchlist(userId: Long, movieId: Int)

    /** Ya ikisi de olur ya hiçbiri (ACID): izlenen film "izlenecekler"de kalamaz. */
    @Transaction
    suspend fun addEntry(entry: DiaryEntryEntity): Long {
        val id = insert(entry)
        removeFromWatchlist(entry.userId, entry.movieId)
        return id
    }
}
