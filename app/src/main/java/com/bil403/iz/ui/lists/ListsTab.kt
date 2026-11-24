package com.bil403.iz.ui.lists

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bil403.iz.R
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.model.MovieList
import com.bil403.iz.ui.components.ListNameDialog
import com.bil403.iz.ui.components.PosterImage
import com.bil403.iz.ui.components.TicketShape
import com.bil403.iz.ui.components.perforationColor
import com.bil403.iz.ui.components.verticalPerforation
import com.bil403.iz.ui.theme.IzTheme
import com.bil403.iz.ui.theme.TicketMono

private const val COVER_COUNT = 5
private val CountStub = 64.dp
private val NotchRadius = 7.dp

/** STATEFUL kapsayıcı. Profil'in içinde yaşar ama kendi ViewModel'i vardır. */
@Composable
fun ListsTab(
    onListClick: (Long) -> Unit,
    viewModel: ListsViewModel = viewModel(factory = ListsViewModel.Factory),
) {
    val lists by viewModel.lists.collectAsStateWithLifecycle()
    var isCreating by rememberSaveable { mutableStateOf(false) }

    lists?.let { ListsContent(it, onListClick, onCreateClick = { isCreating = true }) }

    if (isCreating) {
        ListNameDialog(
            title = stringResource(R.string.lists_new),
            initialName = "",
            onSave = { name -> viewModel.create(name); isCreating = false },
            onDismiss = { isCreating = false },
        )
    }
}

/** STATELESS içerik. */
@Composable
fun ListsContent(lists: List<MovieList>, onListClick: (Long) -> Unit, onCreateClick: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "new") {
            OutlinedButton(
                onClick = onCreateClick,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
            ) {
                Icon(painterResource(R.drawable.ic_plus), contentDescription = null, Modifier.size(18.dp))
                Text(stringResource(R.string.lists_new), Modifier.padding(start = 8.dp))
            }
        }
        if (lists.isEmpty()) {
            item(key = "empty") {
                Text(
                    text = stringResource(R.string.lists_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                )
            }
        }
        items(lists, key = { it.id }) { list ->
            ListCard(list, onClick = { onListClick(list.id) }, modifier = Modifier.animateItem())
        }
    }
}

/** Liste bileti: koçanda film sayısı, sağda ad ve ilk filmlerin afişleri. */
@Composable
private fun ListCard(list: MovieList, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = remember { TicketShape(CountStub, NotchRadius) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .verticalPerforation(CountStub, NotchRadius, perforationColor()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.width(CountStub), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = list.movies.size.toString(),
                fontFamily = TicketMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 26.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.lists_film),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = list.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (list.movies.isNotEmpty()) Covers(list.movies)
        }
    }
}

/** Süs: adları zaten listenin içinde okunuyor, ekran okuyucu burada tek tek saymaz. */
@Composable
private fun Covers(movies: List<Movie>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        movies.take(COVER_COUNT).forEach { movie ->
            PosterImage(movie.title, movie.posterPath, Modifier.width(44.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E7EA)
@Composable
private fun ListsPreview() {
    val movies = List(3) { Movie(it, "Film $it", "", null, null, null, 7.0, emptyList()) }
    IzTheme { ListsContent(listOf(MovieList(1, "En iyi korku filmlerim", movies)), {}, {}) }
}
