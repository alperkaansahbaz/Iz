package com.bil403.iz.ui.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.domain.model.RemovedEntry
import com.bil403.iz.domain.repository.DiaryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

/** Günlük ekranındaki tek seferlik bildirimler (Hafta 7). */
sealed interface DiaryMessage {
    data object Updated : DiaryMessage

    /** Bildirimde "Geri al" düğmesi olur; basılırsa [removed] aynen geri yazılır. */
    data class Deleted(val movieTitle: String, val removed: RemovedEntry) : DiaryMessage

    data object RestoreFailed : DiaryMessage
}

@HiltViewModel
class DiaryViewModel @Inject constructor(private val diaryRepository: DiaryRepository) : ViewModel() {

    val uiState: StateFlow<DiaryUiState> = diaryRepository.observeEntries()
        .map { entries -> entries.toUiState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DiaryUiState.Loading,
        )

    private val _messages = Channel<DiaryMessage>(Channel.BUFFERED)
    val messages: Flow<DiaryMessage> = _messages.receiveAsFlow()

    /** Formdan dönen sonuç bildirime çevrilir. Bildirimi ekran değil ViewModel üretir: test edilebilir. */
    fun onEditorResult(result: EditorResult) {
        val message = when (result) {
            EditorResult.Updated -> DiaryMessage.Updated
            is EditorResult.Deleted -> DiaryMessage.Deleted(result.movieTitle, result.toRemovedEntry())
        }
        viewModelScope.launch { _messages.send(message) }
    }

    /** "Geri al". Kayıt Room'a geri yazılınca liste kendiliğinden güncellenir (tek doğru kaynak). */
    fun undoDelete(removed: RemovedEntry) {
        viewModelScope.launch {
            if (!diaryRepository.restore(removed)) _messages.send(DiaryMessage.RestoreFailed)
        }
    }

    /** Döngü yazmadan gruplama (Hafta 1). groupBy sırayı korur: en yeni ay en üstte kalır. */
    private fun List<DiaryEntry>.toUiState(): DiaryUiState =
        if (isEmpty()) {
            DiaryUiState.Empty
        } else {
            DiaryUiState.Success(
                groupBy { YearMonth.from(it.watchedOn) }
                    .map { (month, entries) -> DiaryMonth(month, entries) },
            )
        }
}
