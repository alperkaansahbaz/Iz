package com.bil403.iz.ui.browse

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bil403.iz.domain.model.BrowseKind
import com.bil403.iz.domain.model.BrowseOption
import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.DataResult
import com.bil403.iz.domain.repository.BrowseRepository
import com.bil403.iz.domain.repository.MovieRepository
import com.bil403.iz.ui.navigation.BrowsePickerRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale
import javax.inject.Inject

sealed interface BrowsePickerUiState {
    data object Loading : BrowsePickerUiState
    data class Error(val error: DataError) : BrowsePickerUiState

    @Immutable
    data class Success(val options: List<BrowseOption>) : BrowsePickerUiState
}

@HiltViewModel
class BrowsePickerViewModel(
    private val kind: BrowseKind,
    private val movieRepository: MovieRepository,
    private val browseRepository: BrowseRepository,
    private val currentYear: Int = LocalDate.now().year,
) : ViewModel() {

    /** Hilt bu kurucuyu kullanır: rota SavedStateHandle'dan okunur (süreç ölse bile kaybolmaz). Testler asıl kurucuya sahte depo verir. */
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        movieRepository: MovieRepository,
        browseRepository: BrowseRepository,
    ) : this(
        kind = BrowseKind.valueOf(savedStateHandle.toRoute<BrowsePickerRoute>().kind),
        movieRepository = movieRepository,
        browseRepository = browseRepository,
    )

    private val _uiState = MutableStateFlow<BrowsePickerUiState>(BrowsePickerUiState.Loading)
    val uiState: StateFlow<BrowsePickerUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = BrowsePickerUiState.Loading
            _uiState.value = when (kind) {
                BrowseKind.GENRE -> genres()
                BrowseKind.PROVIDER -> providers()
                BrowseKind.LANGUAGE -> BrowsePickerUiState.Success(languageOptions())
                BrowseKind.YEARS -> BrowsePickerUiState.Success(yearOptions(currentYear))
                else -> BrowsePickerUiState.Success(emptyList())     // Bu başlıklar seçim istemez
            }
        }
    }

    /** Türler Room'da hazır: çevrimdışıyken de listelenir. */
    private suspend fun genres(): BrowsePickerUiState {
        val genres = movieRepository.observeGenres().first()
        return if (genres.isEmpty()) BrowsePickerUiState.Error(DataError.NO_CONNECTION)
        else BrowsePickerUiState.Success(genres.map { BrowseOption(it.id.toString(), it.name) })
    }

    private suspend fun providers(): BrowsePickerUiState =
        when (val result = browseRepository.providers()) {
            is DataResult.Success -> BrowsePickerUiState.Success(result.data)
            is DataResult.Failure -> BrowsePickerUiState.Error(result.error)
        }
}

private const val SINGLE_YEARS = 10
private const val FIRST_DECADE = 1920
private val LanguageCodes =
    listOf("tr", "en", "ko", "ja", "fr", "es", "it", "de", "fa", "hi", "ru", "sv", "da", "zh", "ar", "pt")
private val Turkish: Locale = Locale.forLanguageTag("tr-TR")

/** Son 10 yıl tek tek, öncesi on yıllık dilimler halinde: "2026", "2025" … "2000–2009". */
fun yearOptions(currentYear: Int): List<BrowseOption> {
    val firstSingle = currentYear - SINGLE_YEARS + 1
    val singles = (currentYear downTo firstSingle).map { BrowseOption("$it-$it", it.toString()) }
    val decades = ((firstSingle - 1) / 10 * 10 downTo FIRST_DECADE step 10).map { start ->
        val end = minOf(start + 9, firstSingle - 1)
        BrowseOption("$start-$end", "$start–$end")
    }
    return singles + decades
}

/** Dil adları cihazın kendi sözlüğünden Türkçe alınır, elle yazılmaz. */
fun languageOptions(): List<BrowseOption> = LanguageCodes.map { code ->
    val name = Locale.forLanguageTag(code).getDisplayLanguage(Turkish)
    BrowseOption(code, name.replaceFirstChar { it.uppercase(Turkish) })
}
