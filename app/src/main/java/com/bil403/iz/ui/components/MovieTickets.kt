package com.bil403.iz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.bil403.iz.R
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.ui.common.releaseText
import com.bil403.iz.ui.common.scoreText
import com.bil403.iz.ui.theme.IzTheme
import com.bil403.iz.ui.theme.TicketMono

private const val BACKDROP_BASE_URL = "https://image.tmdb.org/t/p/w780"
private const val FEATURED_RATIO = 4f / 3f
private const val POSTER_RATIO = 2f / 3f
private val NotchRadius = 7.dp
private val PosterInset = 10.dp

// Vitrin afişinin üstündeki yazı iki temada da koyu perde üzerinde durur; bu yüzden temadan bağımsız.
private val ScrimText = Color(0xFFFDF8F2)
private val Scrim = Color(0xE60B0709)

@Composable
fun perforationColor(): Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)

/** Keşfet'in tepesindeki kaydırılan büyük biletler. Kaydırma durumu dışarıdan gelir (State Hoisting). */
@Composable
fun FeaturedPager(
    movies: List<Movie>,
    genreName: (Movie) -> String?,
    pagerState: PagerState,
    onMovieClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    HorizontalPager(
        state = pagerState,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        pageSpacing = 10.dp,
        pageSize = if (movies.size > 1) PeekingPage else PageSize.Fill,
        key = { page -> movies.getOrNull(page)?.id ?: page },
    ) { page ->
        // Tür süzgeci listeyi kısaltırken pager bir kare boyunca eski sayfayı isteyebilir.
        movies.getOrNull(page)?.let { movie ->
            FeaturedTicket(movie, genreName(movie), onClick = { onMovieClick(movie.id) })
        }
    }
}

/** Bilet ekranı kaplamaz: sıradakinin ucu görünür ve kaydırılabildiği anlaşılır. Yatay ekranda da büyümez. */
private object PeekingPage : PageSize {
    override fun Density.calculateMainAxisPageSize(availableSpace: Int, pageSpacing: Int): Int =
        minOf(availableSpace - 28.dp.roundToPx(), 400.dp.roundToPx())
}

@Composable
private fun FeaturedTicket(movie: Movie, genre: String?, onClick: () -> Unit) {
    val stubTop = remember { { size: Size -> size.width / FEATURED_RATIO } }
    val shape = remember { StubShape(NotchRadius, stubTop) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .horizontalPerforation(NotchRadius, perforationColor(), stubTop),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(FEATURED_RATIO)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.BottomStart,
        ) {
            AsyncImage(
                model = movie.backdropPath?.let { BACKDROP_BASE_URL + it },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(0.45f to Color.Transparent, 1f to Scrim)),
            )
            Text(
                text = movie.title,
                style = MaterialTheme.typography.headlineMedium,
                color = ScrimText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            movie.releaseText()?.let { TicketField(stringResource(R.string.ticket_date), it) }
            TicketField(stringResource(R.string.ticket_genre), genre ?: "—", Modifier.weight(1f))
            movie.scoreText()?.let { TicketField(stringResource(R.string.ticket_score), it, accent = true) }
        }
    }
}

/** Biletin üzerindeki küçük başlıklı alan: "TARİH / 18 ARA 2026". */
@Composable
private fun TicketField(label: String, value: String, modifier: Modifier = Modifier, accent: Boolean = false) {
    Column(modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            fontFamily = TicketMono,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Trend şeridindeki dikey bilet: afiş ve altında yıl ile puan yazan koçan. */
@Composable
fun PosterTicket(movie: Movie, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val stubTop = remember { { size: Size -> size.width / POSTER_RATIO } }
    val shape = remember { StubShape(NotchRadius, stubTop) }
    Column(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .horizontalPerforation(NotchRadius, perforationColor(), stubTop),
    ) {
        PosterImage(movie.title, movie.posterPath)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = movie.releaseDate?.year?.toString() ?: "—",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            movie.scoreText()?.let { score ->
                Text(score, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

/**
 * Yatay film bileti: solda afişli koçan, sağda ekranın verdiği içerik (slot).
 * Arama sonucu ve film detayı aynı bileşeni kullanır.
 */
@Composable
fun MovieTicket(
    title: String,
    posterPath: String?,
    posterWidth: Dp,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val stubWidth = posterWidth + PosterInset * 2
    val shape = remember(stubWidth) { TicketShape(stubWidth, NotchRadius) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .verticalPerforation(stubWidth, NotchRadius, perforationColor()),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PosterImage(
            title = title,
            posterPath = posterPath,
            modifier = Modifier
                .padding(PosterInset)
                .width(posterWidth)
                .clearAndSetSemantics {},      // Adı sağdaki başlık söylüyor, ekran okuyucu iki kez okumasın
        )
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            content = content,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E7EA)
@Composable
private fun MovieTicketsPreview() {
    val movie = Movie(1, "Örnek Film", "", null, null, null, 8.2, emptyList())
    IzTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FeaturedTicket(movie, "Dram", onClick = {})
            PosterTicket(movie, onClick = {}, modifier = Modifier.width(132.dp))
            MovieTicket(movie.title, null, 64.dp) { Text(movie.title) }
        }
    }
}
