package com.bil403.iz.ui.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bil403.iz.IzApplication
import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.domain.repository.DiaryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth

class DiaryViewModel(diaryRepository: DiaryRepository) : ViewModel() {

    val uiState: StateFlow<DiaryUiState> = diaryRepository.observeEntries()
        .map { entries -> entries.toUiState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DiaryUiState.Loading,
        )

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

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as IzApplication
                DiaryViewModel(app.container.diaryRepository)
            }
        }
    }
}
