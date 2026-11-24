package com.bil403.iz.domain.repository

import com.bil403.iz.domain.model.LibraryState
import kotlinx.coroutines.flow.Flow

/** Kullanıcının kütüphanesi: beğeniler ve izleme listesi. Tamamen yerel, internet gerektirmez. */
interface LibraryRepository {
    fun observeState(movieId: Int): Flow<LibraryState>
    suspend fun toggleLiked(movieId: Int)
    suspend fun toggleWatchlist(movieId: Int)
}
