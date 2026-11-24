package com.bil403.iz.ui.discover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bil403.iz.IzApplication
import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.Feed
import com.bil403.iz.domain.model.Genre
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.model.RefreshResult
import com.bil403.iz.domain.repository.MovieRepository
import com.bil403.iz.domain.repository.NetworkMonitor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Keşfet ekranının orkestra şefi (Hafta 3). Ekrana hazır durum verir, olayları alır.
 * Dikkat: Bu dosyada tek bir androidx.compose import'u yok. Bu yüzden emülatörsüz test edilir.
 */
class DiscoverViewModel(
    private val movieRepository: MovieRepository,   // Somut sınıf değil, sözleşme
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {

    private data class RefreshState(
        val isRunning: Boolean = true,
        val error: DataError? = null,
        val isOnline: Boolean = true,
    ) {
        /** Çevrimdışıyken bunu zaten üstteki bant söylüyor: aynı uyarı iki kez görünmesin. */
        val visibleError: DataError?
            get() = error.takeUnless { it == DataError.NO_CONNECTION && !isOnline }
    }

    // Kapsülleme: yazılabilir akışlar private, dışarıya sadece okunabilir uiState açılır.
    private val selectedGenreId = MutableStateFlow<Int?>(null)
    private val refreshState = MutableStateFlow(RefreshState())

    /**
     * Beş kaynak tek duruma birleşir. Herhangi biri değişince (Room'a yazılan film, seçilen tür)
     * durum yeniden hesaplanır ve ekran kendiliğinden güncellenir.
     */
    val uiState: StateFlow<DiscoverUiState> = combine(
        movieRepository.observeFeed(Feed.TRENDING),
        movieRepository.observeFeed(Feed.POPULAR),
        movieRepository.observeGenres(),
        selectedGenreId,
        refreshState,
    ) { trending, popular, genres, genreId, refresh ->
        toUiState(trending, popular, genres, genreId, refresh)
    }.stateIn(
        scope = viewModelScope,
        // Ekran görünmez olduktan 5 sn sonra Room dinlemesi durur. Ekran döndürme bundan kısa
        // sürdüğü için akış boşuna kapanıp yeniden açılmaz.
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DiscoverUiState.Loading,
    )

    init {
        refresh()
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                val before = refreshState.value
                refreshState.update { it.copy(isOnline = online) }
                // Bağlantı geri geldi ve son yenileme başarısızdı: kullanıcı düğmeye basmadan tekrar dene.
                if (online && !before.isOnline && before.error != null) refresh()
            }
        }
    }

    fun refresh() {
        // viewModelScope: ViewModel ölünce istek de otomatik iptal olur.
        viewModelScope.launch {
            refreshState.update { it.copy(isRunning = true, error = null) }
            val error = (movieRepository.refreshDiscover() as? RefreshResult.Failure)?.error
            refreshState.update { it.copy(isRunning = false, error = error) }
        }
    }

    /** Seçili türe tekrar dokunmak filtreyi kaldırır. */
    fun onGenreSelected(genreId: Int?) {
        selectedGenreId.update { current -> if (current == genreId) null else genreId }
    }

    private fun toUiState(
        trending: List<Movie>,
        popular: List<Movie>,
        genres: List<Genre>,
        genreId: Int?,
        refresh: RefreshState,
    ): DiscoverUiState {
        if (trending.isEmpty() && popular.isEmpty()) {
            return when {
                refresh.isRunning -> DiscoverUiState.Loading
                else -> DiscoverUiState.Error(refresh.error ?: DataError.UNKNOWN)
            }
        }
        // Sadece listede karşılığı olan türler çip olur; boş sonuç veren çip gösterilmez.
        val presentIds = (trending + popular).flatMap { it.genreIds }.toSet()
        val availableGenres = genres.filter { it.id in presentIds }
        val activeId = genreId?.takeIf { id -> availableGenres.any { it.id == id } }

        val filteredTrending = trending.filterByGenre(activeId)
        // Geniş görseli olmayan film vitrine çıkmaz, sıradan listede kalır.
        val featured = filteredTrending.filter { it.backdropPath != null }.take(FEATURED_COUNT)

        return DiscoverUiState.Success(
            featured = featured,
            trending = filteredTrending - featured.toSet(),
            popular = popular.filterByGenre(activeId),
            genres = availableGenres,
            selectedGenreId = activeId,
            refreshError = refresh.visibleError,
        )
    }

    private fun List<Movie>.filterByGenre(genreId: Int?): List<Movie> =
        if (genreId == null) this else filter { genreId in it.genreIds }

    companion object {
        const val FEATURED_COUNT = 5

        /** ViewModel'e parametre vermenin resmi yolu (Hafta 3: ViewModelProvider.Factory). */
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as IzApplication
                DiscoverViewModel(app.container.movieRepository, app.container.networkMonitor)
            }
        }
    }
}
