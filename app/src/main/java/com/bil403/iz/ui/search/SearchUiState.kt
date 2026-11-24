package com.bil403.iz.ui.search

import androidx.compose.runtime.Immutable
import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.Movie

sealed interface SearchUiState {
    /** Henüz arama yapılmadı (metin boş ya da çok kısa). */
    data object Idle : SearchUiState
    data object Loading : SearchUiState

    /** İstek başarılı ama sonuç yok. Hata değildir, ayrı bir durumdur. */
    data class Empty(val query: String) : SearchUiState
    data class Error(val error: DataError) : SearchUiState

    @Immutable
    data class Success(val movies: List<Movie>) : SearchUiState
}
