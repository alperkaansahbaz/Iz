package com.bil403.iz.ui.detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.bil403.iz.R
import com.bil403.iz.domain.model.CastMember
import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.LibraryState
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.model.MovieDetail
import com.bil403.iz.domain.model.Trailer
import com.bil403.iz.ui.common.ErrorView
import com.bil403.iz.ui.common.PlayerMaxWidth
import com.bil403.iz.ui.common.WideScreenWidth
import com.bil403.iz.ui.common.headerHeight
import com.bil403.iz.ui.common.messageRes
import com.bil403.iz.ui.common.readableWidth
import com.bil403.iz.ui.common.scoreText
import com.bil403.iz.ui.components.DetailSkeleton
import com.bil403.iz.ui.components.MovieTicket
import com.bil403.iz.ui.theme.IzTheme

private const val BACKDROP_BASE_URL = "https://image.tmdb.org/t/p/w780"
private const val BACKDROP_WIDE_BASE_URL = "https://image.tmdb.org/t/p/w1280"
private const val PROFILE_BASE_URL = "https://image.tmdb.org/t/p/w185"

/** STATEFUL kapsayıcı. */
@Composable
fun DetailScreen(
    onBack: () -> Unit,
    onAddToDiary: (Int) -> Unit,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listChoices by viewModel.listChoices.collectAsStateWithLifecycle()
    var showLists by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    DetailContent(
        state = state,
        listCount = listChoices.count { it.containsMovie },
        onListsClick = { showLists = true },
        onBack = onBack,
        onShare = context::shareMovie,
        onAddToDiary = onAddToDiary,
        onLikeClick = viewModel::onLikeClick,
        onWatchlistClick = viewModel::onWatchlistClick,
        onRetry = viewModel::loadExtras,
    )
    if (showLists) {
        AddToListSheet(
            choices = listChoices,
            onToggle = viewModel::onListToggle,
            onCreate = viewModel::onListCreate,
            onDismiss = { showLists = false },
        )
    }
}

/** STATELESS içerik. Geri butonu üç durumda da görünür: kullanıcı hata ekranında sıkışmaz. */
@Composable
fun DetailContent(
    state: DetailUiState,
    listCount: Int,
    onListsClick: () -> Unit,
    onBack: () -> Unit,
    onShare: (Movie) -> Unit,
    onAddToDiary: (Int) -> Unit,
    onLikeClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onRetry: () -> Unit,
) {
    val buttonColors = IconButtonDefaults.filledIconButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    )
    Box(Modifier.fillMaxSize()) {
        when (state) {
            DetailUiState.Loading -> DetailSkeleton()
            is DetailUiState.Error -> ErrorView(state.error, onRetry)
            is DetailUiState.Success -> MovieBody(
                state = state,
                listCount = listCount,
                onListsClick = onListsClick,
                onAddToDiary = { onAddToDiary(state.movie.id) },
                onLikeClick = onLikeClick,
                onWatchlistClick = onWatchlistClick,
                onRetry = onRetry,
            )
        }
        FilledIconButton(onClick = onBack, modifier = Modifier.padding(12.dp), colors = buttonColors) {
            Icon(painterResource(R.drawable.ic_back), contentDescription = stringResource(R.string.action_back))
        }
        // Paylaşılacak film ancak yüklendiyse bellidir: düğme yalnızca Success durumunda görünür.
        if (state is DetailUiState.Success) {
            FilledIconButton(
                onClick = { onShare(state.movie) },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                colors = buttonColors,
            ) {
                Icon(painterResource(R.drawable.ic_share), contentDescription = stringResource(R.string.action_share))
            }
        }
    }
}

@Composable
private fun MovieBody(
    state: DetailUiState.Success,
    listCount: Int,
    onListsClick: () -> Unit,
    onAddToDiary: () -> Unit,
    onLikeClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onRetry: () -> Unit,
) {
    val detail = (state.extras as? ExtrasState.Ready)?.detail

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        // Geniş ekranda içerik sütunu ortada durur; telefonda zaten tam genişlik.
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TrailerHeader(state.movie, detail?.trailer)

        Column(
            modifier = Modifier
                .readableWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MovieTicket(state.movie.title, state.movie.posterPath, posterWidth = 92.dp) {
                Text(
                    text = state.movie.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = metaLine(state.movie, detail),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                state.movie.scoreText()?.let { score ->
                    Text(
                        text = stringResource(R.string.detail_score, score),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            LibraryButtons(state.library, onLikeClick, onWatchlistClick)
            ToggleButton(
                selected = listCount > 0,
                icon = R.drawable.ic_list,
                label = if (listCount > 0) stringResource(R.string.detail_in_lists, listCount)
                else stringResource(R.string.detail_add_list),
                onClick = onListsClick,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = onAddToDiary,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
            ) {
                Icon(painterResource(R.drawable.ic_plus), contentDescription = null, Modifier.size(18.dp))
                Text(stringResource(R.string.detail_add_diary), Modifier.padding(start = 8.dp))
            }
            if (state.watchCount > 0) {
                Text(
                    text = stringResource(R.string.detail_watch_count, state.watchCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            (state.extras as? ExtrasState.Failed)?.let { failed -> ExtrasError(failed.error, onRetry) }
            Text(
                text = state.movie.overview.ifBlank { stringResource(R.string.detail_no_overview) },
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        detail?.cast?.takeIf { it.isNotEmpty() }?.let { cast -> CastRow(cast, Modifier.readableWidth()) }
    }
}

/**
 * Afiş alanı. "Fragmanı izle"ye basılınca yerini oynatıcıya bırakır.
 * BoxWithConstraints ekranın genişliğini verir: yükseklik 16:9'dan hesaplanır ama tavanı aşamaz.
 * Telefonda (411 dp) 231 dp çıkar, sınıra hiç değmez; yatay tablette 320 dp'de durur.
 */
@Composable
private fun TrailerHeader(movie: Movie, trailer: Trailer?) {
    // Salt görsel durumlar: ViewModel'e değil ekrana ait (Hafta 3: UI Behavior).
    var isPlaying by rememberSaveable { mutableStateOf(false) }
    var hasFailed by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        if (isPlaying && trailer != null) {
            // Video kırpılamaz: oranı korunur, geniş ekranda ortada daha dar oynar.
            TrailerPlayer(
                videoKey = trailer.youtubeKey,
                onError = { isPlaying = false; hasFailed = true },
                modifier = Modifier.widthIn(max = PlayerMaxWidth),
            )
        } else {
            Backdrop(
                movie = movie,
                trailer = trailer,
                height = headerHeight(maxWidth),
                imageBaseUrl = if (maxWidth > WideScreenWidth) BACKDROP_WIDE_BASE_URL else BACKDROP_BASE_URL,
                hasFailed = hasFailed,
                onPlay = { isPlaying = true },
                onOpenYouTube = { trailer?.let { context.openInYouTube(it.youtubeKey) } },
            )
        }
    }
}

@Composable
private fun Backdrop(
    movie: Movie,
    trailer: Trailer?,
    height: Dp,
    imageBaseUrl: String,
    hasFailed: Boolean,
    onPlay: () -> Unit,
    onOpenYouTube: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        (movie.backdropPath ?: movie.posterPath)?.let { path ->
            AsyncImage(
                model = imageBaseUrl + path,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        // Görselin altı zemine karışır: başlığa yumuşak geçiş.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.7f to Color.Transparent,
                        1f to MaterialTheme.colorScheme.background,
                    ),
                ),
        )
        if (trailer != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (hasFailed) {
                    Button(onClick = onOpenYouTube, shape = MaterialTheme.shapes.small) {
                        Text(stringResource(R.string.detail_open_youtube))
                    }
                } else {
                    Button(onClick = onPlay, shape = MaterialTheme.shapes.small) {
                        Icon(painterResource(R.drawable.ic_play), contentDescription = null, Modifier.size(18.dp))
                        Text(stringResource(R.string.detail_play_trailer), Modifier.padding(start = 8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryButtons(library: LibraryState, onLikeClick: () -> Unit, onWatchlistClick: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ToggleButton(
            selected = library.isLiked,
            icon = if (library.isLiked) R.drawable.ic_heart_filled else R.drawable.ic_heart,
            label = stringResource(if (library.isLiked) R.string.detail_liked else R.string.detail_like),
            onClick = onLikeClick,
            modifier = Modifier.weight(1f),
        )
        ToggleButton(
            selected = library.inWatchlist,
            icon = if (library.inWatchlist) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark,
            label = stringResource(if (library.inWatchlist) R.string.detail_in_watchlist else R.string.detail_add_watchlist),
            onClick = onWatchlistClick,
            modifier = Modifier.weight(1f),
        )
    }
}

/** Seçili olma bilgisini dışarıdan alan stateless buton. */
@Composable
private fun ToggleButton(
    selected: Boolean,
    @DrawableRes icon: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
            contentColor = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Icon(painterResource(icon), contentDescription = null, Modifier.size(18.dp))
        Text(label, Modifier.padding(start = 8.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ExtrasError(error: DataError, onRetry: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.small,
    ) {
        Row(Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.detail_extras_failed, stringResource(error.messageRes())),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
            )
            TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
        }
    }
}

@Composable
private fun CastRow(cast: List<CastMember>, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.detail_cast),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(cast, key = { it.id }) { member -> CastItem(member) }
        }
    }
}

@Composable
private fun CastItem(member: CastMember) {
    Column(
        modifier = Modifier.width(84.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            member.profilePath?.let { path ->
                AsyncImage(
                    model = PROFILE_BASE_URL + path,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Text(
            member.name,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            member.character,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** "2024 · 2 sa 46 dk · Bilim Kurgu, Macera". Bilinmeyen parçalar atlanır. */
@Composable
private fun metaLine(movie: Movie, detail: MovieDetail?): String = listOfNotNull(
    movie.releaseDate?.year?.toString(),
    detail?.runtimeMinutes?.let { minutes ->
        if (minutes >= 60) stringResource(R.string.detail_runtime, minutes / 60, minutes % 60)
        else stringResource(R.string.detail_runtime_short, minutes)
    },
    detail?.genreNames?.takeIf { it.isNotEmpty() }?.joinToString(", "),
).joinToString(" · ")

/** Uygulama içi oynatıcı hata verirse yedek yol: YouTube uygulaması ya da tarayıcı. */
private fun Context.openInYouTube(videoKey: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, "https://www.youtube.com/watch?v=$videoKey".toUri()))
    } catch (_: ActivityNotFoundException) {
        // Cihazda bağlantı açabilecek hiçbir uygulama yok: yapılacak bir şey yok, çökmemek yeterli.
    }
}

@Preview(name = "Telefon", showBackground = true)
@Preview(name = "Tablet", showBackground = true, device = "spec:width=1280dp,height=800dp,dpi=240")
@Composable
private fun DetailPreview() {
    IzTheme {
        Surface {
            DetailContent(
                state = DetailUiState.Success(
                    movie = Movie(1, "Örnek Film", "Kısa bir özet.", null, null, null, 8.2, listOf(1)),
                    library = LibraryState(isLiked = true),
                    watchCount = 1,
                    extras = ExtrasState.Ready(
                        MovieDetail(166, listOf("Dram"), listOf(CastMember(1, "Oyuncu", "Rol", null)), Trailer("x", "Fragman")),
                    ),
                ),
                listCount = 0, onListsClick = {}, onBack = {}, onShare = {}, onAddToDiary = {}, onLikeClick = {}, onWatchlistClick = {}, onRetry = {},
            )
        }
    }
}
