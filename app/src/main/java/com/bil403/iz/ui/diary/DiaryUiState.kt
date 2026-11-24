package com.bil403.iz.ui.diary

import androidx.compose.runtime.Immutable
import com.bil403.iz.domain.model.DiaryEntry
import java.time.YearMonth

/** Günlük yerelden okunur: ağ hatası olamayacağı için Error durumu da yok. */
sealed interface DiaryUiState {
    data object Loading : DiaryUiState
    data object Empty : DiaryUiState

    @Immutable
    data class Success(val months: List<DiaryMonth>) : DiaryUiState
}

@Immutable
data class DiaryMonth(val month: YearMonth, val entries: List<DiaryEntry>)
