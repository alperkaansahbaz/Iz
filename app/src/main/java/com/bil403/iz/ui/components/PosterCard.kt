package com.bil403.iz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.bil403.iz.ui.theme.IzTheme

private const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/w342"

/** Dokunulabilir film afişi. Stateless: film bilgisi aşağı gelir, tıklama yukarı çıkar (Hafta 2: UDF). */
@Composable
fun PosterCard(
    title: String,
    posterPath: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick),
    ) {
        PosterImage(title, posterPath)
    }
}

/** Afişin kendisi. Dokunma davranışı yok; bilet koçanı gibi başka kartların içinde de kullanılır. */
@Composable
fun PosterImage(
    title: String,
    posterPath: String?,
    modifier: Modifier = Modifier,
) {
    // Modifier sırası önemli: önce kırp, sonra boya. Tersi olsaydı zemin köşelerden taşardı.
    Box(
        modifier = modifier
            .aspectRatio(2f / 3f)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        // Afiş inene kadar (ya da hiç yoksa) altta film adı okunur.
        Text(
            text = title,
            modifier = Modifier.padding(6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
        posterPath?.let { path ->
            AsyncImage(
                model = IMAGE_BASE_URL + path,
                contentDescription = null,      // Ekran okuyucu adı zaten alttaki Text'ten okur
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Preview
@Composable
private fun PosterCardPreview() {
    IzTheme { PosterCard(title = "Örnek Film", posterPath = null, onClick = {}) }
}
