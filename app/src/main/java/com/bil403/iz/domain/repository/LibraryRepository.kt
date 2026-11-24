package com.bil403.iz.domain.repository

import com.bil403.iz.domain.model.LibraryState
import com.bil403.iz.domain.model.Movie
import kotlinx.coroutines.flow.Flow

/** Kullanıcının kütüphanesi: beğeniler ve izleme listesi. Tamamen yerel, internet gerektirmez. */
interface LibraryRepository {
    fun observeState(movieId: Int): Flow<LibraryState>

    /** En son eklenen en üstte. */
    fun observeLiked(): Flow<List<Movie>>
    fun observeWatchlist(): Flow<List<Movie>>

    suspend fun toggleLiked(movieId: Int)
    suspend fun toggleWatchlist(movieId: Int)
}
