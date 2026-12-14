package com.bil403.iz.ui.lists

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bil403.iz.domain.model.MovieList
import com.bil403.iz.domain.model.isValidListName
import com.bil403.iz.domain.repository.ListRepository
import com.bil403.iz.ui.navigation.ListRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Profil'deki "Listeler" sekmesi. */
@HiltViewModel
class ListsViewModel @Inject constructor(private val listRepository: ListRepository) : ViewModel() {

    /** null = henüz okunmadı. Boş listeyle karışmasın: "hiç listen yok" yazısı bir an görünüp kaybolmaz. */
    val lists: StateFlow<List<MovieList>?> = listRepository.observeLists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun create(name: String) {
        if (!isValidListName(name)) return
        viewModelScope.launch { listRepository.create(name) }
    }
}

sealed interface ListDetailUiState {
    data object Loading : ListDetailUiState

    /** Liste silindi: ekran kapanır. */
    data object Gone : ListDetailUiState

    @Immutable
    data class Success(val list: MovieList) : ListDetailUiState
}

@HiltViewModel
class ListDetailViewModel(
    private val listId: Long,
    private val listRepository: ListRepository,
) : ViewModel() {

    /** Hilt bu kurucuyu kullanır: rota SavedStateHandle'dan okunur (süreç ölse bile kaybolmaz). Testler asıl kurucuya sahte depo verir. */
    @Inject
    constructor(savedStateHandle: SavedStateHandle, listRepository: ListRepository) :
        this(savedStateHandle.toRoute<ListRoute>().listId, listRepository)

    val uiState: StateFlow<ListDetailUiState> = listRepository.observeList(listId)
        .map { list -> if (list == null) ListDetailUiState.Gone else ListDetailUiState.Success(list) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListDetailUiState.Loading)

    // Hiçbiri ekranı elle güncellemez: Room'a yazılır, Flow yeni sırayı kendisi getirir (SSOT).
    fun rename(name: String) {
        if (!isValidListName(name)) return
        viewModelScope.launch { listRepository.rename(listId, name) }
    }

    fun delete() {
        viewModelScope.launch { listRepository.delete(listId) }
    }

    fun remove(movieId: Int) {
        viewModelScope.launch { listRepository.toggleMovie(listId, movieId) }
    }

    fun move(movieId: Int, up: Boolean) {
        viewModelScope.launch { listRepository.move(listId, movieId, up) }
    }
}
