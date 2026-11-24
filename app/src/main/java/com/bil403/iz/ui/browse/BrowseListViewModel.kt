package com.bil403.iz.ui.browse

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.bil403.iz.IzApplication
import com.bil403.iz.domain.model.BrowseFilter
import com.bil403.iz.domain.model.BrowseKind
import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.DataResult
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.repository.BrowseRepository
import com.bil403.iz.ui.navigation.BrowseListRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Sayfalı liste tek nesnede: ilk yükleme, devamı yükleniyor, hata ve son sayfa hepsi buradan okunur. */
@Immutable
data class BrowseListUiState(
    val movies: List<Movie> = emptyList(),
    val isLoading: Boolean = false,
    val error: DataError? = null,
    val endReached: Boolean = false,
)

class BrowseListViewModel(
    private val filter: BrowseFilter,
    private val repository: BrowseRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BrowseListUiState())
    val uiState: StateFlow<BrowseListUiState> = _uiState.asStateFlow()

    private var nextPage = 1

    init {
        loadMore()
    }

    /**
     * Sıradaki sayfayı getirir. Kaydırırken defalarca çağrılabilir: yükleme sürüyorsa ya da
     * liste bittiyse hiçbir şey yapmaz, aynı sayfa iki kez istenmez.
     */
    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.endReached) return
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            when (val result = repository.movies(filter, nextPage)) {
                is DataResult.Failure -> _uiState.update { it.copy(isLoading = false, error = result.error) }
                is DataResult.Success -> {
                    nextPage++
                    _uiState.update { current ->
                        current.copy(
                            // Sıralama iki istek arasında değişebilir: aynı film iki sayfada gelirse key çakışır.
                            movies = (current.movies + result.data.movies).distinctBy(Movie::id),
                            isLoading = false,
                            endReached = result.data.page >= result.data.totalPages,
                        )
                    }
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as IzApplication).container
                val route = createSavedStateHandle().toRoute<BrowseListRoute>()
                BrowseListViewModel(
                    filter = BrowseFilter(BrowseKind.valueOf(route.kind), route.value),
                    repository = container.browseRepository,
                )
            }
        }
    }
}
