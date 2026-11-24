package com.bil403.iz.ui.discover

import androidx.compose.runtime.Immutable
import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.Genre
import com.bil403.iz.domain.model.Movie

/** Ekranın 3 kutsal durumu (Hafta 5). sealed: when içinde bir durumu unutursak kod derlenmez. */
sealed interface DiscoverUiState {

    data object Loading : DiscoverUiState

    /** Gösterecek hiçbir şey yok VE yenileme başarısız. */
    data class Error(val error: DataError) : DiscoverUiState

    @Immutable
    data class Success(
        /** Tepedeki büyük biletler: trendin ilk filmleri. [trending] bunların devamıdır, film iki kez görünmez. */
        val featured: List<Movie>,
        val trending: List<Movie>,
        val popular: List<Movie>,
        val genres: List<Genre>,
        val selectedGenreId: Int?,
        /** Yenileme başarısız ama önbellek var: liste görünür, üstünde bu uyarı çıkar. */
        val refreshError: DataError?,
    ) : DiscoverUiState
}
