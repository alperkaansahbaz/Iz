package com.bil403.iz.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.bil403.iz.data.local.entity.DiaryEntryEntity
import com.bil403.iz.data.local.entity.MovieEntity
import com.bil403.iz.data.local.entity.UserMovieStateEntity

/**
 * Demo verisi. Demo satırlarının zaman damgası NEGATİFTİR: gerçek kayıtlarla karışmaz,
 * temizlerken yalnızca onlar silinir.
 */
@Dao
interface DemoDao {

    /** IGNORE: film ya da kullanıcı kaydı zaten varsa dokunma, gerçek veri korunur (Hafta 4). */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMovies(movies: List<MovieEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStates(states: List<UserMovieStateEntity>)

    @Insert
    suspend fun insertEntries(entries: List<DiaryEntryEntity>)

    @Query("DELETE FROM diary_entries WHERE created_at < 0")
    suspend fun deleteDemoEntries()

    @Query("DELETE FROM user_movie_state WHERE liked_at < 0 OR watchlisted_at < 0")
    suspend fun deleteDemoStates()

    @Transaction
    suspend fun clear() {
        deleteDemoEntries()
        deleteDemoStates()
    }

    /** Önce temizler: iki kez basılsa da kayıtlar ikilenmez. */
    @Transaction
    suspend fun replace(
        movies: List<MovieEntity>,
        entries: List<DiaryEntryEntity>,
        states: List<UserMovieStateEntity>,
    ) {
        clear()
        insertMovies(movies)
        insertEntries(entries)
        insertStates(states)
    }
}
