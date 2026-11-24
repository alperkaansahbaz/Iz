package com.bil403.iz.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.bil403.iz.data.local.entity.DiaryEntryEntity
import com.bil403.iz.data.local.entity.DiaryEntryWithMovie
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryDao {

    /** @Transaction: kayıtlar ve filmler aynı anın görüntüsünden okunur, arada değişmez. */
    @Transaction
    @Query("SELECT * FROM diary_entries ORDER BY watched_on DESC, created_at DESC")
    fun observeAll(): Flow<List<DiaryEntryWithMovie>>

    @Query("SELECT COUNT(*) FROM diary_entries WHERE movie_id = :movieId")
    fun observeWatchCount(movieId: Int): Flow<Int>

    @Transaction
    @Query("SELECT * FROM diary_entries WHERE id = :entryId")
    suspend fun find(entryId: Long): DiaryEntryWithMovie?

    @Insert
    suspend fun insert(entry: DiaryEntryEntity): Long

    @Update
    suspend fun update(entry: DiaryEntryEntity)

    @Query("DELETE FROM diary_entries WHERE id = :entryId")
    suspend fun delete(entryId: Long)

    @Query("UPDATE user_movie_state SET in_watchlist = 0, watchlisted_at = NULL WHERE movie_id = :movieId")
    suspend fun removeFromWatchlist(movieId: Int)

    /** Ya ikisi de olur ya hiçbiri (ACID): izlenen film "izlenecekler"de kalamaz. */
    @Transaction
    suspend fun addEntry(entry: DiaryEntryEntity): Long {
        val id = insert(entry)
        removeFromWatchlist(entry.movieId)
        return id
    }
}
