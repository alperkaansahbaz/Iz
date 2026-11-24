package com.bil403.iz.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bil403.iz.IzApplication
import com.bil403.iz.domain.calculateStats
import com.bil403.iz.domain.repository.DemoRepository
import com.bil403.iz.domain.repository.DiaryRepository
import com.bil403.iz.domain.repository.LibraryRepository
import com.bil403.iz.domain.repository.MovieRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class ProfileViewModel(
    diaryRepository: DiaryRepository,
    libraryRepository: LibraryRepository,
    movieRepository: MovieRepository,
    private val demoRepository: DemoRepository? = null,
    today: () -> LocalDate = LocalDate::now,
    computeDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    /** Yayın derlemesinde false: gizli menü açılmaz. */
    val isDemoAvailable: Boolean = demoRepository != null

    fun loadDemo() {
        viewModelScope.launch { demoRepository?.load() }
    }

    fun clearDemo() {
        viewModelScope.launch { demoRepository?.clear() }
    }

    /** Dört kaynak tek duruma birleşir. Günlüğe kayıt eklenince istatistikler kendiliğinden yenilenir. */
    val uiState: StateFlow<ProfileUiState> = combine(
        diaryRepository.observeEntries(),
        libraryRepository.observeLiked(),
        libraryRepository.observeWatchlist(),
        movieRepository.observeGenres(),
    ) { entries, liked, watchlist, genres ->
        ProfileUiState.Success(
            stats = calculateStats(entries, genres, today()),
            liked = liked,
            watchlist = watchlist,
        ) as ProfileUiState
    }
        // Hesap işlemci işi: Default havuzunda yapılır, Main Thread çizime kalır (Hafta 3: Dispatchers).
        .flowOn(computeDispatcher)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileUiState.Loading,
        )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as IzApplication).container
                ProfileViewModel(
                    diaryRepository = container.diaryRepository,
                    libraryRepository = container.libraryRepository,
                    movieRepository = container.movieRepository,
                    demoRepository = container.demoRepository,
                )
            }
        }
    }
}
