package com.bil403.iz.ui.diary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bil403.iz.R
import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.ui.common.LoadingView
import com.bil403.iz.ui.components.TicketStub
import com.bil403.iz.ui.theme.IzTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Turkish: Locale = Locale.forLanguageTag("tr-TR")
private val MonthFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("LLLL yyyy", Turkish)

/** STATEFUL kapsayıcı. */
@Composable
fun DiaryScreen(
    onEntryClick: (DiaryEntry) -> Unit,
    onAddClick: () -> Unit,
    viewModel: DiaryViewModel = viewModel(factory = DiaryViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DiaryContent(state, onEntryClick, onAddClick)
}

/** STATELESS içerik. */
@Composable
fun DiaryContent(
    state: DiaryUiState,
    onEntryClick: (DiaryEntry) -> Unit,
    onAddClick: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        when (state) {
            DiaryUiState.Loading -> LoadingView()
            DiaryUiState.Empty -> EmptyDiary(onAddClick)
            is DiaryUiState.Success -> {
                TicketList(state.months, onEntryClick)
                FloatingActionButton(
                    onClick = onAddClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Icon(painterResource(R.drawable.ic_plus), stringResource(R.string.diary_add))
                }
            }
        }
    }
}

@Composable
private fun TicketList(months: List<DiaryMonth>, onEntryClick: (DiaryEntry) -> Unit) {
    LazyColumn(
        // Alttaki boşluk: son bilet + butonunun altında kalmasın.
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "title") {
            Text(stringResource(R.string.diary_title), style = MaterialTheme.typography.headlineMedium)
        }
        months.forEach { (month, entries) ->
            // Yapışkan başlık: kaydırırken hangi ayda olduğun üstte sabit kalır.
            stickyHeader(key = month.toString()) { MonthHeader(month) }
            items(entries, key = { it.id }) { entry ->
                TicketStub(entry, Modifier.animateItem(), onClick = { onEntryClick(entry) })
            }
        }
    }
}

@Composable
private fun MonthHeader(month: YearMonth) {
    Text(
        text = month.format(MonthFormat).uppercase(Turkish),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = 8.dp),
    )
}

@Composable
private fun EmptyDiary(onAddClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.diary_empty_title), style = MaterialTheme.typography.titleLarge)
        Text(
            text = stringResource(R.string.diary_empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onAddClick) { Text(stringResource(R.string.diary_find_movie)) }
    }
}

@Preview(showBackground = true)
@Composable
private fun DiaryPreview() {
    val movie = Movie(1, "Örnek Film", "", null, null, null, 8.0, emptyList())
    val entries = List(2) {
        DiaryEntry(it.toLong(), movie, LocalDate.of(2026, 11, 20 + it), 7, "Güzeldi.", it == 1, true)
    }
    IzTheme { DiaryContent(DiaryUiState.Success(listOf(DiaryMonth(YearMonth.of(2026, 11), entries))), {}, {}) }
}
