package com.bil403.iz.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bil403.iz.R
import com.bil403.iz.domain.model.Genre
import com.bil403.iz.ui.theme.IzTheme

/** Tür çipleri. Seçimi kendi saklamaz; yukarı taşınmıştır (Hafta 2: State Hoisting). */
@Composable
fun GenreChips(
    genres: List<Genre>,
    selectedId: Int?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "all") {
            GenreChip(stringResource(R.string.genre_all), selectedId == null) { onSelect(null) }
        }
        items(genres, key = { it.id }) { genre ->
            GenreChip(genre.name, genre.id == selectedId) { onSelect(genre.id) }
        }
    }
}

@Composable
private fun GenreChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = MaterialTheme.shapes.extraSmall,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

@Preview
@Composable
private fun GenreChipsPreview() {
    IzTheme {
        GenreChips(genres = listOf(Genre(1, "Korku"), Genre(2, "Dram")), selectedId = 2, onSelect = {})
    }
}
