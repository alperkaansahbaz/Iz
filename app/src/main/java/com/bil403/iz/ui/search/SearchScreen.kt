package com.bil403.iz.ui.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bil403.iz.R
import com.bil403.iz.domain.model.BrowseKind
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.ui.browse.BrowseHome
import com.bil403.iz.ui.common.ErrorView
import com.bil403.iz.ui.common.LoadingView
import com.bil403.iz.ui.components.PosterCard
import com.bil403.iz.ui.theme.IzTheme
import java.util.Locale

/** STATEFUL kapsayıcı. */
@Composable
fun SearchScreen(
    onMovieClick: (Int) -> Unit,
    onBrowse: (BrowseKind) -> Unit,
    viewModel: SearchViewModel = viewModel(factory = SearchViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    // rememberSaveable: ekran dönse de süreç ölüp dirilse de yazılan metin kaybolmaz (Hafta 2).
    var query by rememberSaveable { mutableStateOf("") }

    // Metin her değiştiğinde ViewModel'e iletilir. Geri yüklenen metin de bu yolla aramayı başlatır.
    LaunchedEffect(query) { viewModel.onQueryChange(query) }

    SearchContent(
        query = query,
        state = state,
        onQueryChange = { query = it },
        onSubmit = { viewModel.saveToHistory(query) },
        onMovieClick = { movieId ->
            viewModel.saveToHistory(query)
            onMovieClick(movieId)
        },
        onRetry = viewModel::retry,
        idleContent = {
            BrowseHome(
                recentSearches = recentSearches,
                onRecentClick = { query = it },
                onRecentRemove = viewModel::removeFromHistory,
                onRecentClear = viewModel::clearHistory,
                onKindClick = onBrowse,
            )
        },
    )
}

/** STATELESS içerik. */
@Composable
fun SearchContent(
    query: String,
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onRetry: () -> Unit,
    idleContent: @Composable () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        SearchField(query, onQueryChange, onSubmit)
        when (state) {
            SearchUiState.Idle -> idleContent()
            SearchUiState.Loading -> LoadingView()
            is SearchUiState.Empty -> MessageView(stringResource(R.string.search_empty, state.query))
            is SearchUiState.Error -> ErrorView(state.error, onRetry)
            is SearchUiState.Success -> ResultList(state.movies, onMovieClick)
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit, onSubmit: () -> Unit) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_tab_search), contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.search_clear))
                }
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        // Arama zaten kendiliğinden başlıyor; klavyedeki tuş klavyeyi kapatır ve aramayı geçmişe yazar.
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus(); onSubmit() }),
    )
}

@Composable
private fun ResultList(movies: List<Movie>, onMovieClick: (Int) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(movies, key = { it.id }) { movie -> ResultRow(movie, onClick = { onMovieClick(movie.id) }) }
    }
}

@Composable
private fun ResultRow(movie: Movie, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PosterCard(movie.title, movie.posterPath, onClick, Modifier.width(64.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = resultMeta(movie),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun resultMeta(movie: Movie): String = listOfNotNull(
    movie.releaseDate?.year?.toString(),
    movie.voteAverage.takeIf { it > 0 }?.let {
        stringResource(R.string.detail_score, String.format(Locale.forLanguageTag("tr"), "%.1f", it))
    },
).joinToString(" · ")

@Composable
private fun MessageView(text: String) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchPreview() {
    IzTheme {
        Surface {
            SearchContent(
                query = "örnek",
                state = SearchUiState.Success(List(3) { Movie(it, "Örnek Film $it", "", null, null, null, 7.5, emptyList()) }),
                onQueryChange = {}, onSubmit = {}, onMovieClick = {}, onRetry = {}, idleContent = {},
            )
        }
    }
}
