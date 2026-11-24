package com.bil403.iz.ui.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.bil403.iz.IzApplication
import com.bil403.iz.domain.model.DiaryDraft
import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.repository.DiaryRepository
import com.bil403.iz.domain.repository.MovieRepository
import com.bil403.iz.ui.navigation.DiaryEditorRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Form ekranının durumu. Kaydetme bitince [finished] dolar, ekran ona göre kapanır. */
data class DiaryEditorUiState(
    val movie: Movie? = null,
    val isNew: Boolean = true,
    val watchedOn: LocalDate,
    val today: LocalDate,
    val ratingHalf: Int? = null,
    /** Kayıttan gelen ilk inceleme metni. Yazarken oluşan metin ekranda tutulur. */
    val initialReview: String = "",
    val isRewatch: Boolean = false,
    val isBusy: Boolean = false,
    val finished: EditorResult? = null,
)

sealed interface EditorResult {
    /** Yeni kayıt: ekranda bu bilet damgalanır. */
    data class Added(val ticket: DiaryEntry) : EditorResult
    data object Updated : EditorResult
    data object Deleted : EditorResult
}

class DiaryEditorViewModel(
    private val movieId: Int,
    private val entryId: Long,
    private val movieRepository: MovieRepository,
    private val diaryRepository: DiaryRepository,
    today: LocalDate = LocalDate.now(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DiaryEditorUiState(isNew = entryId == 0L, watchedOn = today, today = today),
    )
    val uiState: StateFlow<DiaryEditorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val entry = if (entryId == 0L) null else diaryRepository.findEntry(entryId)
            if (entry != null) {
                _uiState.update {
                    it.copy(
                        movie = entry.movie,
                        watchedOn = entry.watchedOn,
                        ratingHalf = entry.ratingHalf,
                        initialReview = entry.review.orEmpty(),
                        isRewatch = entry.isRewatch,
                    )
                }
            } else {
                val movie = movieRepository.observeMovie(movieId).first()
                val watchedBefore = diaryRepository.observeWatchCount(movieId).first() > 0
                _uiState.update { it.copy(movie = movie, isRewatch = watchedBefore) }
            }
        }
    }

    fun onDateChange(date: LocalDate) {
        // Gelecekte izlenmiş film olamaz: kural ekranda değil burada (Hafta 3: Business Logic).
        _uiState.update { it.copy(watchedOn = minOf(date, it.today)) }
    }

    fun onRatingChange(ratingHalf: Int?) = _uiState.update { it.copy(ratingHalf = ratingHalf) }

    fun onRewatchChange(isRewatch: Boolean) = _uiState.update { it.copy(isRewatch = isRewatch) }

    fun save(review: String) {
        val state = _uiState.value
        val movie = state.movie ?: return
        if (state.isBusy) return            // Çift dokunuş iki kayıt oluşturmasın
        _uiState.update { it.copy(isBusy = true) }

        viewModelScope.launch {
            val draft = DiaryDraft(entryId, movieId, state.watchedOn, state.ratingHalf, review, state.isRewatch)
            diaryRepository.save(draft)
            val result = if (state.isNew) {
                EditorResult.Added(
                    DiaryEntry(0, movie, state.watchedOn, state.ratingHalf, review.trim().ifEmpty { null }, state.isRewatch, false),
                )
            } else {
                EditorResult.Updated
            }
            _uiState.update { it.copy(finished = result) }
        }
    }

    fun delete() {
        if (entryId == 0L || _uiState.value.isBusy) return
        _uiState.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            diaryRepository.delete(entryId)
            _uiState.update { it.copy(finished = EditorResult.Deleted) }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as IzApplication).container
                val route = createSavedStateHandle().toRoute<DiaryEditorRoute>()
                DiaryEditorViewModel(
                    movieId = route.movieId,
                    entryId = route.entryId,
                    movieRepository = container.movieRepository,
                    diaryRepository = container.diaryRepository,
                )
            }
        }
    }
}
