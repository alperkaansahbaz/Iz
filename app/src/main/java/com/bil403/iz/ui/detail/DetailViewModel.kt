package com.bil403.iz.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.DataResult
import com.bil403.iz.domain.model.LibraryState
import com.bil403.iz.domain.model.ListChoice
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.model.isValidListName
import com.bil403.iz.domain.repository.DiaryRepository
import com.bil403.iz.domain.repository.LibraryRepository
import com.bil403.iz.domain.repository.ListRepository
import com.bil403.iz.domain.repository.MovieRepository
import com.bil403.iz.ui.navigation.DetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel(
    private val movieId: Int,
    private val movieRepository: MovieRepository,
    private val libraryRepository: LibraryRepository,
    diaryRepository: DiaryRepository,
    private val listRepository: ListRepository,
) : ViewModel() {

    /** Hilt bu kurucuyu kullanır: rota SavedStateHandle'dan okunur (süreç ölse bile kaybolmaz). Testler asıl kurucuya sahte depo verir. */
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        movieRepository: MovieRepository,
        libraryRepository: LibraryRepository,
        diaryRepository: DiaryRepository,
        listRepository: ListRepository,
    ) : this(
        movieId = savedStateHandle.toRoute<DetailRoute>().movieId,
        movieRepository = movieRepository,
        libraryRepository = libraryRepository,
        diaryRepository = diaryRepository,
        listRepository = listRepository,
    )

    private val extras = MutableStateFlow<ExtrasState>(ExtrasState.Loading)

    val uiState: StateFlow<DetailUiState> = combine(
        movieRepository.observeMovie(movieId),
        libraryRepository.observeState(movieId),
        diaryRepository.observeWatchCount(movieId),
        extras,
        ::toUiState,
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetailUiState.Loading,
    )

    /** Kullanıcının listeleri ve bu filmin hangilerinde olduğu. */
    val listChoices: StateFlow<List<ListChoice>> = listRepository.observeLists()
        .map { lists ->
            lists.map { list ->
                ListChoice(list.id, list.name, list.movies.size, list.movies.any { it.id == movieId })
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        loadExtras()
    }

    fun loadExtras() {
        viewModelScope.launch {
            extras.value = ExtrasState.Loading
            extras.value = when (val result = movieRepository.fetchDetail(movieId)) {
                is DataResult.Success -> ExtrasState.Ready(result.data)
                is DataResult.Failure -> ExtrasState.Failed(result.error)
            }
        }
    }

    // Ekranı elle güncellemiyoruz: Room'a yazmak yeterli, Flow yeni durumu kendisi getirir.
    fun onLikeClick() {
        viewModelScope.launch { libraryRepository.toggleLiked(movieId) }
    }

    fun onWatchlistClick() {
        viewModelScope.launch { libraryRepository.toggleWatchlist(movieId) }
    }

    fun onListToggle(listId: Long) {
        viewModelScope.launch { listRepository.toggleMovie(listId, movieId) }
    }

    /** Yeni liste bu filmle birlikte açılır. */
    fun onListCreate(name: String) {
        if (!isValidListName(name)) return
        viewModelScope.launch { listRepository.create(name, firstMovieId = movieId) }
    }

    private fun toUiState(
        movie: Movie?,
        library: LibraryState,
        watchCount: Int,
        extras: ExtrasState,
    ): DetailUiState =
        when {
            movie != null -> DetailUiState.Success(movie, library, watchCount, extras)
            extras is ExtrasState.Failed -> DetailUiState.Error(extras.error)
            // İstek başarılı ama yanıtta kullanılabilir film yok (kimliği ya da adı eksik).
            extras is ExtrasState.Ready -> DetailUiState.Error(DataError.NOT_FOUND)
            else -> DetailUiState.Loading
        }
}
