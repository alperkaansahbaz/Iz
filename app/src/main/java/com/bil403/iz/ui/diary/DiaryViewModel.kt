package com.bil403.iz.ui.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.domain.repository.DiaryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class DiaryViewModel @Inject constructor(diaryRepository: DiaryRepository) : ViewModel() {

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
}
