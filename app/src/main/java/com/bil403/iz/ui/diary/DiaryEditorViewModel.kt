package com.bil403.iz.ui.diary

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bil403.iz.domain.model.DiaryDraft
import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.model.RemovedEntry
import com.bil403.iz.domain.repository.DiaryRepository
import com.bil403.iz.domain.repository.MovieRepository
import com.bil403.iz.ui.navigation.DiaryEditorRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/** Form ekranının durumu. Yeni kayıt eklenince [stamped] dolar, ekranda bilet damgalanır. */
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
    /**
     * Damga animasyonu DURUMDUR, olay değil: ekran dönerse animasyon yine görünmeli.
     * Bu yüzden Channel'a değil buraya konur.
     */
    val stamped: DiaryEntry? = null,
    /** Form açıldığındaki değerler. "Kaydedilmemiş değişiklik var mı?" bununla karşılaştırılır. */
    val original: EditorSnapshot? = null,
) {
    /**
     * Kullanıcı bir şey değiştirdi mi? İnceleme metni ekranda tutulduğu için parametre olarak gelir.
     * Saf fonksiyon: Android'e bağlı değil, birim testiyle denenir.
     */
    fun hasChanges(review: String): Boolean =
        original != null && EditorSnapshot(watchedOn, ratingHalf, isRewatch, review.trim()) != original
}

/** Formun karşılaştırılan alanları. data class: == bütün alanları tek tek karşılaştırır. */
data class EditorSnapshot(
    val watchedOn: LocalDate,
    val ratingHalf: Int?,
    val isRewatch: Boolean,
    val review: String,
)

/** Tek seferlik olaylar (Hafta 7): ikisinde de ekran kapanır, ama bir kez. */
sealed interface EditorEvent {
    data object Updated : EditorEvent

    /** [removed]: "Geri al" için kaydın kopyası. Kayıt zaten yoksa null. */
    data class Deleted(val movieTitle: String, val removed: RemovedEntry?) : EditorEvent
}

@HiltViewModel
class DiaryEditorViewModel(
    private val movieId: Int,
    private val entryId: Long,
    private val movieRepository: MovieRepository,
    private val diaryRepository: DiaryRepository,
    today: LocalDate = LocalDate.now(),
) : ViewModel() {

    /** Hilt bu kurucuyu kullanır: rota SavedStateHandle'dan okunur (süreç ölse bile kaybolmaz). Testler asıl kurucuya sahte depo verir. */
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        movieRepository: MovieRepository,
        diaryRepository: DiaryRepository,
    ) : this(
        movieId = savedStateHandle.toRoute<DiaryEditorRoute>().movieId,
        entryId = savedStateHandle.toRoute<DiaryEditorRoute>().entryId,
        movieRepository = movieRepository,
        diaryRepository = diaryRepository,
    )

    private val _uiState = MutableStateFlow(
        DiaryEditorUiState(isNew = entryId == 0L, watchedOn = today, today = today),
    )
    val uiState: StateFlow<DiaryEditorUiState> = _uiState.asStateFlow()

    /** ViewModel güdümlü gezinme: "kapat" kararı burada verilir, ekran yalnızca uygular. */
    private val _events = Channel<EditorEvent>(Channel.BUFFERED)
    val events: Flow<EditorEvent> = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            val entry = if (entryId == 0L) null else diaryRepository.findEntry(entryId)
            if (entry != null) {
                val review = entry.review.orEmpty()
                _uiState.update {
                    it.copy(
                        movie = entry.movie,
                        watchedOn = entry.watchedOn,
                        ratingHalf = entry.ratingHalf,
                        initialReview = review,
                        isRewatch = entry.isRewatch,
                        original = EditorSnapshot(entry.watchedOn, entry.ratingHalf, entry.isRewatch, review.trim()),
                    )
                }
            } else {
                val movie = movieRepository.observeMovie(movieId).first()
                val watchedBefore = diaryRepository.observeWatchCount(movieId).first() > 0
                _uiState.update {
                    it.copy(
                        movie = movie,
                        isRewatch = watchedBefore,
                        original = EditorSnapshot(it.watchedOn, null, watchedBefore, ""),
                    )
                }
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
            if (state.isNew) {
                val ticket = DiaryEntry(
                    0, movie, state.watchedOn, state.ratingHalf, review.trim().ifEmpty { null }, state.isRewatch, false,
                )
                _uiState.update { it.copy(stamped = ticket) }
            } else {
                _events.send(EditorEvent.Updated)
            }
        }
    }

    fun delete() {
        if (entryId == 0L || _uiState.value.isBusy) return
        _uiState.update { it.copy(isBusy = true) }
        val title = _uiState.value.movie?.title.orEmpty()
        viewModelScope.launch {
            val removed = diaryRepository.delete(entryId)
            _events.send(EditorEvent.Deleted(title, removed))
        }
    }
}
