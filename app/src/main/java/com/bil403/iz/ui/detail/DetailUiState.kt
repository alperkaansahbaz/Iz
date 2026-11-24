package com.bil403.iz.ui.detail

import androidx.compose.runtime.Immutable
import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.LibraryState
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.model.MovieDetail

sealed interface DetailUiState {

    data object Loading : DetailUiState

    /** Film ne Room'da var ne de ağdan alınabildi. */
    data class Error(val error: DataError) : DetailUiState

    /** Temel bilgi Room'dan hemen gelir; [extras] ağdan sonradan eklenir ya da hiç gelmeyebilir. */
    @Immutable
    data class Success(
        val movie: Movie,
        val library: LibraryState,
        /** Günlükteki kayıt sayısı. 0 = henüz izlenmedi. */
        val watchCount: Int,
        val extras: ExtrasState,
    ) : DetailUiState
}

/** Süre, oyuncular ve fragmanın durumu. Çevrimdışıyken ekranın kalanı yine çalışır. */
sealed interface ExtrasState {
    data object Loading : ExtrasState
    data class Failed(val error: DataError) : ExtrasState

    @Immutable
    data class Ready(val detail: MovieDetail) : ExtrasState
}
