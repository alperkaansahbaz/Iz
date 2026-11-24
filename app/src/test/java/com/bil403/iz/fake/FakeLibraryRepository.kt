package com.bil403.iz.fake

import com.bil403.iz.domain.model.LibraryState
import com.bil403.iz.domain.repository.LibraryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeLibraryRepository : LibraryRepository {
    private val state = MutableStateFlow(LibraryState())

    override fun observeState(movieId: Int): Flow<LibraryState> = state
    override suspend fun toggleLiked(movieId: Int) = state.update { it.copy(isLiked = !it.isLiked) }
    override suspend fun toggleWatchlist(movieId: Int) = state.update { it.copy(inWatchlist = !it.inWatchlist) }
}
