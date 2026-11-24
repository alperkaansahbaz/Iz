package com.bil403.iz.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bil403.iz.R
import com.bil403.iz.domain.model.MonthCount
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.model.Stats
import com.bil403.iz.domain.model.User
import com.bil403.iz.ui.common.LoadingView
import com.bil403.iz.ui.components.Bar
import com.bil403.iz.ui.components.BarChart
import com.bil403.iz.ui.components.PosterCard
import com.bil403.iz.ui.components.formatStars
import com.bil403.iz.ui.lists.ListsTab
import com.bil403.iz.ui.theme.IzTheme
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val Turkish: Locale = Locale.forLanguageTag("tr-TR")
private val MonthFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("LLLL yyyy", Turkish)

/** STATEFUL kapsayıcı. */
@Composable
fun ProfileScreen(
    onMovieClick: (Int) -> Unit,
    onUpgradeClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onListClick: (Long) -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDemoMenu by rememberSaveable { mutableStateOf(false) }
    when (val current = state) {
        ProfileUiState.Loading -> LoadingView()
        is ProfileUiState.Success -> ProfileContent(
            state = current,
            onMovieClick = onMovieClick,
            onUpgradeClick = onUpgradeClick,
            onSettingsClick = onSettingsClick,
            listsTab = { ListsTab(onListClick) },
            onTitleLongClick = { showDemoMenu = viewModel.isDemoAvailable },
        )
    }
    if (showDemoMenu) {
        DemoMenu(
            onLoad = { viewModel.loadDemo(); showDemoMenu = false },
            onClear = { viewModel.clearDemo(); showDemoMenu = false },
            onDismiss = { showDemoMenu = false },
        )
    }
}

/** Sunum için gizli menü: başlığa uzun basınca açılır, yalnızca debug derlemesinde vardır. */
@Composable
private fun DemoMenu(onLoad: () -> Unit, onClear: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.demo_title)) },
        text = { Text(stringResource(R.string.demo_body)) },
        confirmButton = { TextButton(onClick = onLoad) { Text(stringResource(R.string.demo_load)) } },
        dismissButton = { TextButton(onClick = onClear) { Text(stringResource(R.string.demo_clear)) } },
    )
}

/** STATELESS içerik. Sadece hangi sekmenin açık olduğunu (görsel durum) kendisi tutar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    state: ProfileUiState.Success,
    onMovieClick: (Int) -> Unit,
    listsTab: @Composable () -> Unit,     // Slot: kendi ViewModel'i olan sekme, önizlemede boş bırakılır
    onUpgradeClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onTitleLongClick: () -> Unit = {},
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val currentOnLongClick by rememberUpdatedState(onTitleLongClick)
    val tabs = listOf(
        stringResource(R.string.profile_tab_stats),
        stringResource(R.string.lists_tab),
        stringResource(R.string.profile_tab_liked, state.liked.size),
        stringResource(R.string.profile_tab_watchlist, state.watchlist.size),
    )

    Column(Modifier.fillMaxSize()) {
        AccountHeader(
            user = state.user,
            onUpgradeClick = onUpgradeClick,
            onSettingsClick = onSettingsClick,
            modifier = Modifier.pointerInput(Unit) {
                detectTapGestures(onLongPress = { currentOnLongClick() })
            },
        )
        // Kaydırılabilir: büyük yazı boyutunda dört sekme adı sıkışmaz.
        PrimaryScrollableTabRow(
            selectedTabIndex = tab,
            containerColor = MaterialTheme.colorScheme.background,
            edgePadding = 8.dp,
            minTabWidth = 64.dp,
        ) {
            tabs.forEachIndexed { index, label ->
                Tab(
                    selected = index == tab,
                    onClick = { tab = index },
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            }
        }
        when (tab) {
            0 -> StatsTab(state.stats)
            1 -> listsTab()
            2 -> PosterGrid(state.liked, stringResource(R.string.profile_liked_empty), onMovieClick)
            else -> PosterGrid(state.watchlist, stringResource(R.string.profile_watchlist_empty), onMovieClick)
        }
    }
}

/** Adın baş harfi, kullanıcı adı ve Ayarlar. Misafire "Hesap oluştur" teklif edilir. */
@Composable
private fun AccountHeader(
    user: User,
    onUpgradeClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp, top = 16.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = user.displayName.take(1).uppercase(Turkish),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = user.displayName,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = user.username?.let { "@$it" } ?: stringResource(R.string.profile_guest_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (user.isGuest) {
            TextButton(onClick = onUpgradeClick) { Text(stringResource(R.string.profile_upgrade)) }
        }
        IconButton(onClick = onSettingsClick) {
            Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.settings_title))
        }
    }
}

@Composable
private fun StatsTab(stats: Stats) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(stringResource(R.string.stats_total), stats.totalWatches.toString(), Modifier.weight(1f))
            StatTile(stringResource(R.string.stats_year), stats.watchesThisYear.toString(), Modifier.weight(1f))
            StatTile(
                label = stringResource(R.string.stats_average),
                value = stats.averageStars?.let { String.format(Turkish, "%.1f", it) } ?: "–",
                modifier = Modifier.weight(1f),
            )
        }
        if (stats.totalWatches == 0) {
            Text(
                text = stringResource(R.string.stats_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp),
            )
        } else {
            Text(
                text = summaryLine(stats),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (stats.averageStars != null) {
                BarChart(stringResource(R.string.stats_ratings), ratingBars(stats.ratingDistribution))
            }
            BarChart(stringResource(R.string.stats_months), monthBars(stats.monthly))
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(value, style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun summaryLine(stats: Stats): String = listOfNotNull(
    stringResource(R.string.stats_distinct, stats.distinctFilms),
    stats.topGenre?.let { stringResource(R.string.stats_top_genre, it) },
).joinToString(" · ")

@Composable
private fun ratingBars(distribution: List<Int>): List<Bar> = distribution.mapIndexed { index, count ->
    val stars = formatStars(index + 1)
    Bar(stars, count, stringResource(R.string.stats_rating_bar, stars, count))
}

@Composable
private fun monthBars(monthly: List<MonthCount>): List<Bar> = monthly.map { (month, count) ->
    Bar(
        label = month.month.getDisplayName(TextStyle.NARROW_STANDALONE, Turkish),
        value = count,
        description = stringResource(R.string.stats_month_bar, month.format(MonthFormat), count),
    )
}

@Composable
private fun PosterGrid(movies: List<Movie>, emptyText: String, onMovieClick: (Int) -> Unit) {
    if (movies.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        return
    }
    LazyVerticalGrid(
        // Adaptive: telefonda 3, yatay ekranda daha çok sütun.
        columns = GridCells.Adaptive(minSize = 100.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(movies, key = { it.id }) { movie ->
            PosterCard(movie.title, movie.posterPath, onClick = { onMovieClick(movie.id) })
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfilePreview() {
    val stats = Stats(
        totalWatches = 23, distinctFilms = 20, watchesThisYear = 18, averageStars = 3.8,
        ratingDistribution = listOf(0, 1, 0, 2, 1, 4, 5, 6, 3, 1),
        monthly = List(12) { MonthCount(YearMonth.of(2026, it + 1), it % 4) },
        topGenre = "Dram",
    )
    IzTheme { Surface { ProfileContent(ProfileUiState.Success(User(1, "ornek", "Örnek", false), stats, emptyList(), emptyList()), {}, {}) } }
}
