package com.bil403.iz.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bil403.iz.di.DefaultDispatcher
import com.bil403.iz.domain.calculateStats
import com.bil403.iz.domain.repository.AccountRepository
import com.bil403.iz.domain.repository.DemoRepository
import com.bil403.iz.domain.repository.DiaryRepository
import com.bil403.iz.domain.repository.LibraryRepository
import com.bil403.iz.domain.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel(
    diaryRepository: DiaryRepository,
    libraryRepository: LibraryRepository,
    movieRepository: MovieRepository,
    accountRepository: AccountRepository,
    private val demoRepository: DemoRepository? = null,
    today: () -> LocalDate = LocalDate::now,
    computeDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    /**
     * Hilt bu kurucuyu kullanır. Hesap havuzu @DefaultDispatcher etiketiyle dışarıdan gelir;
     * testler asıl kurucuya kendi test dispatcher'ını ve sabit bir "bugün" verir.
     */
    @Inject
    constructor(
        diaryRepository: DiaryRepository,
        libraryRepository: LibraryRepository,
        movieRepository: MovieRepository,
        accountRepository: AccountRepository,
        demoRepository: DemoRepository?,
        @DefaultDispatcher computeDispatcher: CoroutineDispatcher,
    ) : this(
        diaryRepository = diaryRepository,
        libraryRepository = libraryRepository,
        movieRepository = movieRepository,
        accountRepository = accountRepository,
        demoRepository = demoRepository,
        today = LocalDate::now,     // Bu parametre yalnızca asıl kurucuda var: çağrı oraya gider, kendine dönmez
        computeDispatcher = computeDispatcher,
    )

    /** Yayın derlemesinde false: gizli menü açılmaz. */
    val isDemoAvailable: Boolean = demoRepository != null

    fun loadDemo() {
        viewModelScope.launch { demoRepository?.load() }
    }

    fun clearDemo() {
        viewModelScope.launch { demoRepository?.clear() }
    }

    /** Beş kaynak tek duruma birleşir. Günlüğe kayıt eklenince istatistikler kendiliğinden yenilenir. */
    val uiState: StateFlow<ProfileUiState> = combine(
        accountRepository.currentUser,
        diaryRepository.observeEntries(),
        libraryRepository.observeLiked(),
        libraryRepository.observeWatchlist(),
        movieRepository.observeGenres(),
    ) { user, entries, liked, watchlist, genres ->
        if (user == null) {
            ProfileUiState.Loading      // Çıkış anı: ekran zaten giriş sayfasına dönüyor
        } else {
            ProfileUiState.Success(
                user = user,
                stats = calculateStats(entries, genres, today()),
                liked = liked,
                watchlist = watchlist,
            )
        }
    }
        // Hesap işlemci işi: Default havuzunda yapılır, Main Thread çizime kalır (Hafta 3: Dispatchers).
        .flowOn(computeDispatcher)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ProfileUiState.Loading,
        )
}
