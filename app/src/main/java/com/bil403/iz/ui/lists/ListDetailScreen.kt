package com.bil403.iz.ui.lists

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.bil403.iz.ui.common.scoreText
import com.bil403.iz.ui.components.FormDialog
import com.bil403.iz.ui.components.ListNameDialog
import com.bil403.iz.ui.components.PosterImage
import com.bil403.iz.ui.components.TicketListSkeleton
import com.bil403.iz.ui.components.TicketShape
import com.bil403.iz.ui.components.TitleBar
import com.bil403.iz.ui.components.perforationColor
import com.bil403.iz.ui.components.verticalPerforation
import com.bil403.iz.ui.theme.IzTheme
import com.bil403.iz.ui.theme.TicketMono

private val RankStub = 52.dp
private val NotchRadius = 7.dp

private enum class ListDialog { RENAME, DELETE }

/** STATEFUL kapsayıcı. */
@Composable
fun ListDetailScreen(
    onBack: () -> Unit,
    onMovieClick: (Int) -> Unit,
    viewModel: ListDetailViewModel = viewModel(factory = ListDetailViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Salt görsel durumlar ekrana ait (Hafta 3: UI Behavior).
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var dialog by rememberSaveable { mutableStateOf<ListDialog?>(null) }

    when (val current = state) {
        ListDetailUiState.Loading -> TicketListSkeleton()
        ListDetailUiState.Gone -> LaunchedEffect(Unit) { onBack() }
        is ListDetailUiState.Success -> {
            ListDetailContent(
                list = current.list,
                isEditing = isEditing,
                onBack = onBack,
                onToggleEdit = { isEditing = !isEditing },
                onMovieClick = onMovieClick,
                onRemove = viewModel::remove,
                onMove = viewModel::move,
                onRenameClick = { dialog = ListDialog.RENAME },
                onDeleteClick = { dialog = ListDialog.DELETE },
            )
            when (dialog) {
                ListDialog.RENAME -> ListNameDialog(
                    title = stringResource(R.string.lists_rename),
                    initialName = current.list.name,
                    onSave = { name -> viewModel.rename(name); dialog = null },
                    onDismiss = { dialog = null },
                )
                ListDialog.DELETE -> FormDialog(
                    title = stringResource(R.string.lists_delete),
                    confirm = stringResource(R.string.lists_delete_confirm),
                    isDestructive = true,
                    onConfirm = { dialog = null; viewModel.delete() },
                    onDismiss = { dialog = null },
                ) { Text(stringResource(R.string.lists_delete_body, current.list.name)) }
                null -> Unit
            }
        }
    }
}

/** STATELESS içerik. */
@Composable
fun ListDetailContent(
    list: MovieList,
    isEditing: Boolean,
    onBack: () -> Unit,
    onToggleEdit: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onMove: (Int, Boolean) -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        TitleBar(list.name, onBack) {
            TextButton(onClick = onToggleEdit) {
                Text(stringResource(if (isEditing) R.string.list_done else R.string.list_edit))
            }
        }
        if (isEditing) EditActions(onRenameClick, onDeleteClick)
        if (list.movies.isEmpty()) {
            EmptyList()
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // key: sıra değişince satır kimliğinden tanınır ve yeni yerine kayarak gider.
                itemsIndexed(list.movies, key = { _, movie -> movie.id }) { index, movie ->
                    RankedTicket(
                        rank = index + 1,
                        movie = movie,
                        isEditing = isEditing,
                        isFirst = index == 0,
                        isLast = index == list.movies.lastIndex,
                        onClick = { onMovieClick(movie.id) },
                        onRemove = { onRemove(movie.id) },
                        onMove = { up -> onMove(movie.id, up) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

@Composable
private fun EditActions(onRenameClick: () -> Unit, onDeleteClick: () -> Unit) {
    Row(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(onRenameClick, Modifier.weight(1f), shape = MaterialTheme.shapes.small) {
            Text(stringResource(R.string.lists_rename), maxLines = 1)
        }
        OutlinedButton(onDeleteClick, Modifier.weight(1f), shape = MaterialTheme.shapes.small) {
            Text(stringResource(R.string.lists_delete), color = MaterialTheme.colorScheme.error, maxLines = 1)
        }
    }
}

/** Sıra numaralı bilet. Düzenleme açıkken puanın yerini taşıma ve çıkarma düğmeleri alır. */
@Composable
private fun RankedTicket(
    rank: Int,
    movie: Movie,
    isEditing: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    onMove: (up: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = remember { TicketShape(RankStub, NotchRadius) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .verticalPerforation(RankStub, NotchRadius, perforationColor()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = rank.toString(),
            fontFamily = TicketMono,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            textAlign = TextAlign.Center,
            color = if (rank == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(RankStub),
        )
        PosterImage(
            title = movie.title,
            posterPath = movie.posterPath,
            modifier = Modifier
                .padding(start = 12.dp, top = 10.dp, bottom = 10.dp)
                .width(52.dp)
                .clearAndSetSemantics {},
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!isEditing) {
                Text(
                    text = listOfNotNull(
                        movie.releaseDate?.year?.toString(),
                        movie.scoreText()?.let { stringResource(R.string.detail_score, it) },
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (isEditing) {
            RowAction(R.drawable.ic_arrow_up, stringResource(R.string.list_move_up, movie.title), !isFirst) { onMove(true) }
            RowAction(R.drawable.ic_arrow_down, stringResource(R.string.list_move_down, movie.title), !isLast) { onMove(false) }
            RowAction(R.drawable.ic_close, stringResource(R.string.list_remove, movie.title), true, onRemove)
        }
    }
}

@Composable
private fun RowAction(icon: Int, description: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(44.dp)) {
        Icon(painterResource(icon), description, Modifier.size(20.dp))
    }
}

@Composable
private fun EmptyList() {
    Box(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.list_empty),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ListDetailPreview() {
    val movies = List(3) { Movie(it, "Film $it", "", null, null, null, 7.0, emptyList()) }
    IzTheme {
        Surface {
            ListDetailContent(MovieList(1, "En iyi korku filmlerim", movies), true, {}, {}, {}, {}, { _, _ -> }, {}, {})
        }
    }
}
