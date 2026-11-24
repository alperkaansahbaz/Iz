package com.bil403.iz.ui.lists

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.bil403.iz.IzApplication
import com.bil403.iz.domain.model.MovieList
import com.bil403.iz.domain.model.isValidListName
import com.bil403.iz.domain.repository.ListRepository
import com.bil403.iz.ui.navigation.ListRoute
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Profil'deki "Listeler" sekmesi. */
class ListsViewModel(private val listRepository: ListRepository) : ViewModel() {

    /** null = henüz okunmadı. Boş listeyle karışmasın: "hiç listen yok" yazısı bir an görünüp kaybolmaz. */
    val lists: StateFlow<List<MovieList>?> = listRepository.observeLists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun create(name: String) {
        if (!isValidListName(name)) return
        viewModelScope.launch { listRepository.create(name) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                ListsViewModel((this[APPLICATION_KEY] as IzApplication).container.listRepository)
            }
        }
    }
}

sealed interface ListDetailUiState {
    data object Loading : ListDetailUiState

    /** Liste silindi: ekran kapanır. */
    data object Gone : ListDetailUiState

    @Immutable
    data class Success(val list: MovieList) : ListDetailUiState
}

class ListDetailViewModel(
    private val listId: Long,
    private val listRepository: ListRepository,
) : ViewModel() {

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

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as IzApplication).container
                val route = createSavedStateHandle().toRoute<ListRoute>()
                ListDetailViewModel(route.listId, container.listRepository)
            }
        }
    }
}
