package com.bil403.iz.ui.discover

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bil403.iz.R
import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.Genre
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.ui.common.ErrorView
import com.bil403.iz.ui.common.messageRes
import com.bil403.iz.ui.common.posterColumns
import com.bil403.iz.ui.components.DiscoverSkeleton
import com.bil403.iz.ui.components.FeaturedPager
import com.bil403.iz.ui.components.GenreChips
import com.bil403.iz.ui.components.PosterCard
import com.bil403.iz.ui.components.PosterTicket
import com.bil403.iz.ui.theme.IzTheme

private val ScreenPadding = 16.dp
private val PosterSpacing = 10.dp

/** STATEFUL kapsayıcı: ViewModel'i tanıyan tek yer. Çizim işini stateless içeriğe bırakır. */
@Composable
fun DiscoverScreen(
    onMovieClick: (Int) -> Unit,
    viewModel: DiscoverViewModel = viewModel(factory = DiscoverViewModel.Factory),
) {
    // Uygulama arka plana geçince dinleme durur (Hafta 3: collectAsStateWithLifecycle).
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DiscoverContent(
        state = state,
        onMovieClick = onMovieClick,
        onGenreSelected = viewModel::onGenreSelected,
        onRetry = viewModel::refresh,
    )
}

/** STATELESS içerik: UI = f(State). Aynı duruma her zaman aynı görüntü. */
@Composable
fun DiscoverContent(
    state: DiscoverUiState,
    onMovieClick: (Int) -> Unit,
    onGenreSelected: (Int?) -> Unit,
    onRetry: () -> Unit,
) {
    when (state) {
        DiscoverUiState.Loading -> DiscoverSkeleton()
        is DiscoverUiState.Error -> ErrorView(state.error, onRetry)
        is DiscoverUiState.Success -> DiscoverLists(state, onMovieClick, onGenreSelected, onRetry)
    }
}

@Composable
private fun DiscoverLists(
    state: DiscoverUiState.Success,
    onMovieClick: (Int) -> Unit,
    onGenreSelected: (Int?) -> Unit,
    onRetry: () -> Unit,
) {
    // BoxWithConstraints: ebeveynin bize verdiği genişliği söyler. Sütun sayısı ondan çıkar:
    // telefonda 3, tablette 5-8. Cihaz yan çevrilince genişlik değişir, sayı kendiliğinden güncellenir.
    BoxWithConstraints {
        val columns = posterColumns(maxWidth - ScreenPadding * 2, PosterSpacing)
        // Satırlara bölme işi her çizimde değil, liste ya da sütun sayısı değişince yapılır (Hafta 2: remember + anahtar).
        val popularRows = remember(state.popular, columns) { state.popular.chunked(columns) }
        DiscoverColumn(state, popularRows, columns, onMovieClick, onGenreSelected, onRetry)
    }
}

@Composable
private fun DiscoverColumn(
    state: DiscoverUiState.Success,
    popularRows: List<List<Movie>>,
    columns: Int,
    onMovieClick: (Int) -> Unit,
    onGenreSelected: (Int?) -> Unit,
    onRetry: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "title") {
            Text(
                text = stringResource(R.string.discover_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        state.refreshError?.let { error ->
            item(key = "refresh_error") { RefreshErrorBar(error, onRetry) }
        }
        item(key = "genres") {
            GenreChips(state.genres, state.selectedGenreId, onGenreSelected)
        }
        if (state.featured.isNotEmpty()) {
            item(key = "featured") {
                // Liste yenilenince (önbellek -> güncel sıra ya da tür değişimi) şerit baştan başlasın.
                // Yoksa kaydırma, eski listenin ilk filmine tutunup ortada bir yerde açılıyordu.
                key(state.featured.ids()) { FeaturedSection(state.featured, state.genres, onMovieClick) }
            }
        }
        if (state.trending.isNotEmpty()) {
            item(key = "trending_header") { SectionHeader(stringResource(R.string.discover_trending)) }
            item(key = "trending") {
                key(state.trending.ids()) { TrendingRow(state.trending, onMovieClick) }
            }
        }
        if (popularRows.isNotEmpty()) {
            item(key = "popular_header") { SectionHeader(stringResource(R.string.discover_popular)) }
            // key: liste değişince Compose satırları kimliğinden tanır, hepsini yeniden çizmez.
            items(popularRows, key = { row -> row.first().id }) { row ->
                PosterRow(row, columns, onMovieClick)
            }
        }
    }
}

private fun List<Movie>.ids(): List<Int> = map { it.id }

@Composable
private fun FeaturedSection(movies: List<Movie>, genres: List<Genre>, onMovieClick: (Int) -> Unit) {
    val pagerState = rememberPagerState { movies.size }
    val genreNames = remember(genres) { genres.associate { it.id to it.name } }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SectionHeader(stringResource(R.string.discover_featured))
            if (movies.size > 1) {
                Text(
                    text = stringResource(
                        R.string.discover_featured_position,
                        (pagerState.currentPage + 1).coerceAtMost(movies.size),
                        movies.size,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        FeaturedPager(
            movies = movies,
            genreName = { movie -> movie.genreIds.firstNotNullOfOrNull { genreNames[it] } },
            pagerState = pagerState,
            onMovieClick = onMovieClick,
        )
    }
}

@Composable
private fun TrendingRow(movies: List<Movie>, onMovieClick: (Int) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(movies, key = { it.id }) { movie ->
            PosterTicket(movie, onClick = { onMovieClick(movie.id) }, modifier = Modifier.width(132.dp))
        }
    }
}

@Composable
private fun PosterRow(movies: List<Movie>, columns: Int, onMovieClick: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(PosterSpacing),
    ) {
        movies.forEach { movie ->
            PosterCard(
                title = movie.title,
                posterPath = movie.posterPath,
                onClick = { onMovieClick(movie.id) },
                modifier = Modifier.weight(1f),
            )
        }
        // Son satır eksikse boşlukları doldur ki afişler genişlemesin.
        repeat(columns - movies.size) { Spacer(Modifier.weight(1f)) }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp),
    )
}

@Composable
private fun RefreshErrorBar(error: DataError, onRetry: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.discover_stale, stringResource(error.messageRes())),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
            )
            TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
        }
    }
}

// İki @Preview: Android Studio telefon ve yatay tablet görünümünü yan yana çizer (Hafta 2: çoklu konfigürasyon).
@Preview(name = "Telefon", showBackground = true)
@Preview(name = "Tablet", showBackground = true, device = "spec:width=1280dp,height=800dp,dpi=240")
@Composable
private fun DiscoverPreview() {
    val movies = List(5) { Movie(it, "Film $it", "", null, null, null, 7.5, listOf(1)) }
    IzTheme {
        Surface {
            DiscoverContent(
                state = DiscoverUiState.Success(movies, movies, movies, listOf(Genre(1, "Dram")), 1, DataError.NO_CONNECTION),
                onMovieClick = {},
                onGenreSelected = {},
                onRetry = {},
            )
        }
    }
}
