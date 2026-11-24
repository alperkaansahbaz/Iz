package com.bil403.iz.ui.profile

import androidx.compose.runtime.Immutable
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.model.Stats
import com.bil403.iz.domain.model.User

/** Her şey yerelden okunur: ağ hatası olamayacağı için Error durumu yok. */
sealed interface ProfileUiState {
    data object Loading : ProfileUiState

    @Immutable
    data class Success(
        val user: User,
        val stats: Stats,
        val liked: List<Movie>,
        val watchlist: List<Movie>,
    ) : ProfileUiState
}
