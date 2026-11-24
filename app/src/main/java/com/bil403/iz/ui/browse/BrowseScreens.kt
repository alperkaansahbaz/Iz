package com.bil403.iz.ui.browse

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.bil403.iz.R
import com.bil403.iz.domain.model.BrowseKind
import com.bil403.iz.domain.model.BrowseOption
import com.bil403.iz.ui.common.ErrorView
import com.bil403.iz.ui.common.LoadingView
import com.bil403.iz.ui.common.messageRes
import com.bil403.iz.ui.components.PosterCard

private const val LOGO_BASE_URL = "https://image.tmdb.org/t/p/w92"

/** Sonuna bu kadar öğe kala sıradaki sayfa istenir: kullanıcı boşluk görmez. */
private const val PREFETCH_DISTANCE = 9

@StringRes
fun BrowseKind.titleRes(): Int = when (this) {
    BrowseKind.NOW_PLAYING -> R.string.browse_now_playing
    BrowseKind.UPCOMING -> R.string.browse_upcoming
    BrowseKind.TOP_RATED -> R.string.browse_top_rated
    BrowseKind.POPULAR -> R.string.browse_popular
    BrowseKind.GENRE -> R.string.browse_genre
    BrowseKind.YEARS -> R.string.browse_years
    BrowseKind.LANGUAGE -> R.string.browse_language
    BrowseKind.PROVIDER -> R.string.browse_provider
}

@DrawableRes
fun BrowseKind.iconRes(): Int = when (this) {
    BrowseKind.NOW_PLAYING -> R.drawable.ic_play
    BrowseKind.UPCOMING -> R.drawable.ic_browse_calendar
    BrowseKind.TOP_RATED -> R.drawable.ic_browse_star
    BrowseKind.POPULAR -> R.drawable.ic_browse_trend
    BrowseKind.GENRE -> R.drawable.ic_browse_tag
    BrowseKind.YEARS -> R.drawable.ic_browse_clock
    BrowseKind.LANGUAGE -> R.drawable.ic_browse_globe
    BrowseKind.PROVIDER -> R.drawable.ic_browse_screen
}

/** Film listesi. Sona yaklaşınca devamı kendiliğinden gelir. */
@Composable
fun BrowseListScreen(
    title: String,
    onBack: () -> Unit,
    onMovieClick: (Int) -> Unit,
    viewModel: BrowseListViewModel = viewModel(factory = BrowseListViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        TitleBar(title, onBack)
        BrowseListContent(state, onMovieClick, onLoadMore = viewModel::loadMore)
    }
}

@Composable
private fun BrowseListContent(
    state: BrowseListUiState,
    onMovieClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
) {
    val error = state.error
    when {
        state.movies.isEmpty() && state.isLoading -> LoadingView()
        state.movies.isEmpty() && error != null -> ErrorView(error, onRetry = onLoadMore)
        state.movies.isEmpty() -> EmptyResult()
        else -> MovieGrid(state, onMovieClick, onLoadMore)
    }
}

@Composable
private fun MovieGrid(state: BrowseListUiState, onMovieClick: (Int) -> Unit, onLoadMore: () -> Unit) {
    val gridState = rememberLazyGridState()
    // derivedStateOf: kaydırma her pikselde değişir ama sonuç (true/false) nadiren değişir.
    // Yalnızca sonuç değişince recomposition olur (Hafta 2: performans).
    val nearEnd by remember {
        derivedStateOf {
            val layout = gridState.layoutInfo
            val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= layout.totalItemsCount - PREFETCH_DISTANCE
        }
    }
    // Hata varken kendiliğinden tekrar denenmez: bağlantı yokken sonsuz istek döngüsü olurdu.
    LaunchedEffect(nearEnd, state.movies.size) {
        if (nearEnd && state.error == null) onLoadMore()
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 100.dp),
        state = gridState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(state.movies, key = { it.id }) { movie ->
            PosterCard(movie.title, movie.posterPath, onClick = { onMovieClick(movie.id) })
        }
        item(key = "footer", span = { GridItemSpan(maxLineSpan) }) {
            ListFooter(state, onLoadMore)
        }
    }
}

@Composable
private fun ListFooter(state: BrowseListUiState, onRetry: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        when {
            state.isLoading -> CircularProgressIndicator(Modifier.size(28.dp))
            state.error != null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(state.error.messageRes()),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
                TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
            }
        }
    }
}

@Composable
private fun EmptyResult() {
    Box(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.browse_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** Tür, yıl, dil ya da platform seçimi. */
@Composable
fun BrowsePickerScreen(
    kind: BrowseKind,
    onBack: () -> Unit,
    onOptionClick: (BrowseOption) -> Unit,
    viewModel: BrowsePickerViewModel = viewModel(factory = BrowsePickerViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        TitleBar(stringResource(kind.titleRes()), onBack)
        when (val current = state) {
            BrowsePickerUiState.Loading -> LoadingView()
            is BrowsePickerUiState.Error -> ErrorView(current.error, onRetry = viewModel::load)
            is BrowsePickerUiState.Success -> OptionGrid(
                options = current.options,
                showSource = kind == BrowseKind.PROVIDER,
                onOptionClick = onOptionClick,
            )
        }
    }
}

@Composable
private fun OptionGrid(options: List<BrowseOption>, showSource: Boolean, onOptionClick: (BrowseOption) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(options, key = { it.value }) { option -> OptionCard(option) { onOptionClick(option) } }
        if (showSource) {
            item(key = "source", span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(R.string.browse_provider_source),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun OptionCard(option: BrowseOption, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)      // Tek ve iki satırlık adlar aynı boyda dursun
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        option.logoPath?.let { path ->
            AsyncImage(
                model = LOGO_BASE_URL + path,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(32.dp)
                    .clip(MaterialTheme.shapes.small),
            )
        }
        Text(
            text = option.label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TitleBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_back), stringResource(R.string.action_back))
        }
        Text(title, style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
