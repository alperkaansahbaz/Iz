package com.bil403.iz.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bil403.iz.R
import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.ui.theme.IzTheme
import com.bil403.iz.ui.theme.TicketMono
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val Turkish: Locale = Locale.forLanguageTag("tr-TR")
private val DateColumnWidth = 64.dp
private val NotchRadius = 7.dp

/**
 * Bilet biçimi: dikdörtgenin üst ve alt kenarından, koparma çizgisinin hizasında
 * yarım daireler çıkarılır (Path.op ile kesişim farkı).
 */
class TicketShape(private val notchX: Dp, private val notchRadius: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        with(density) {
            val x = if (layoutDirection == LayoutDirection.Ltr) notchX.toPx() else size.width - notchX.toPx()
            val r = notchRadius.toPx()
            val body = Path().apply {
                addRoundRect(RoundRect(Rect(Offset.Zero, size), CornerRadius(4.dp.toPx())))
            }
            val notches = Path().apply {
                addOval(Rect(Offset(x, 0f), r))
                addOval(Rect(Offset(x, size.height), r))
            }
            Outline.Generic(Path().apply { op(body, notches, PathOperation.Difference) })
        }
}

/** Günlük kaydının bilet koçanı. Stateless: kayıt gelir, dokunuş yukarı gider. */
@Composable
fun TicketStub(
    entry: DiaryEntry,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val shape = remember { TicketShape(DateColumnWidth, NotchRadius) }
    val perforation = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            // Koparma çizgisi: çentiklerin arasında kesik kesik.
            .drawBehind {
                val x = DateColumnWidth.toPx()
                val inset = NotchRadius.toPx() + 4.dp.toPx()
                drawLine(
                    color = perforation,
                    start = Offset(x, inset),
                    end = Offset(x, size.height - inset),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
                )
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DateColumn(entry.watchedOn)
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 12.dp, end = 12.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PosterImage(entry.movie.title, entry.movie.posterPath, Modifier.width(52.dp))
            TicketInfo(entry)
        }
    }
}

@Composable
private fun DateColumn(date: LocalDate) {
    Column(
        modifier = Modifier
            .width(DateColumnWidth)
            .fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "%02d".format(date.dayOfMonth),
            fontFamily = TicketMono,
            fontWeight = FontWeight.SemiBold,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Turkish).uppercase(Turkish),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TicketInfo(entry: DiaryEntry) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = entry.movie.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (entry.ratingHalf != null) StarRating(entry.ratingHalf)
            if (entry.isLiked) {
                Icon(
                    painterResource(R.drawable.ic_heart_filled),
                    contentDescription = stringResource(R.string.detail_liked),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
            }
            if (entry.isRewatch) {
                Text(
                    text = stringResource(R.string.diary_rewatch_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        entry.review?.let { review ->
            Text(
                text = review,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFE4E7EA)
@Composable
private fun TicketStubPreview() {
    IzTheme {
        Box(Modifier.padding(16.dp)) {
            TicketStub(
                DiaryEntry(
                    id = 1,
                    movie = Movie(1, "Örnek Film", "", null, null, null, 8.0, emptyList()),
                    watchedOn = LocalDate.of(2026, 11, 24),
                    ratingHalf = 9, review = "Müzikler çok iyiydi.", isRewatch = true, isLiked = true,
                ),
            )
        }
    }
}
