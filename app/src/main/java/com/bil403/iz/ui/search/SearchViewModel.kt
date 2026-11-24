package com.bil403.iz.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bil403.iz.IzApplication
import com.bil403.iz.domain.model.DataResult
import com.bil403.iz.domain.repository.MovieRepository
import com.bil403.iz.domain.repository.SearchHistoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val movieRepository: MovieRepository,
    private val historyRepository: SearchHistoryRepository,
) : ViewModel() {

    val recentSearches: StateFlow<List<String>> = historyRepository.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val query = MutableStateFlow("")
    private val retryCount = MutableStateFlow(0)

    /**
     * Yazılan metin bir boru hattından geçer:
     *  map + distinctUntilChanged : sona boşluk eklemek yeni arama sayılmaz
     *  debounce                   : 400 ms duraksama beklenir, her harfte istek atılmaz
     *  flatMapLatest              : yeni metin gelince önceki istek iptal edilir
     */
    val uiState: StateFlow<SearchUiState> = query
        .map { it.trim() }
        .distinctUntilChanged()
        .debounce { text -> if (text.length < MIN_QUERY_LENGTH) 0L else DEBOUNCE_MS }
        .let { settledQuery -> combine(settledQuery, retryCount) { text, _ -> text } }
        .flatMapLatest { text ->
            if (text.length < MIN_QUERY_LENGTH) flowOf(SearchUiState.Idle) else searchFlow(text)
        }
        .stateIn(
            scope = viewModelScope,
            // Keşfet'ten farklı: burada dinlenen bir Room akışı yok. WhileSubscribed kullansaydık
            // detaydan geri dönünce aynı arama ağa yeniden gönderilirdi.
            started = SharingStarted.Lazily,
            initialValue = SearchUiState.Idle,
        )

    fun onQueryChange(text: String) {
        query.value = text
    }

    /**
     * Arama ancak bir sonuca dokunulunca ya da klavyeden onaylanınca geçmişe yazılır.
     * Her duraksamada yazsaydık "ma", "mat", "matr" gibi yarım metinler birikirdi.
     */
    fun saveToHistory(text: String) {
        if (text.trim().length < MIN_QUERY_LENGTH) return
        viewModelScope.launch { historyRepository.add(text) }
    }

    fun removeFromHistory(text: String) {
        viewModelScope.launch { historyRepository.remove(text) }
    }

    fun clearHistory() {
        viewModelScope.launch { historyRepository.clear() }
    }

    fun retry() {
        retryCount.update { it + 1 }
    }

    private fun searchFlow(text: String): Flow<SearchUiState> = flow {
        emit(SearchUiState.Loading)
        val state = when (val result = movieRepository.search(text)) {
            is DataResult.Failure -> SearchUiState.Error(result.error)
            is DataResult.Success ->
                if (result.data.isEmpty()) SearchUiState.Empty(text) else SearchUiState.Success(result.data)
        }
        emit(state)
    }

    companion object {
        private const val DEBOUNCE_MS = 400L
        private const val MIN_QUERY_LENGTH = 2

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as IzApplication
                SearchViewModel(app.container.movieRepository, app.container.searchHistoryRepository)
            }
        }
    }
}
