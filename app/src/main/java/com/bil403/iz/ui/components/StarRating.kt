package com.bil403.iz.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bil403.iz.R
import com.bil403.iz.ui.theme.IzTheme
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val STAR_COUNT = 5
const val MAX_HALF_STARS = STAR_COUNT * 2

/**
 * Yarım yıldızlı puan. STATELESS (Hafta 2): puanı saklamaz, dışarıdan alır ve değişikliği yukarı bildirir.
 * [onRatingChange] null ise sadece gösterir; aynı bileşen hem formda hem bilet koçanında kullanılır.
 */
@Composable
fun StarRating(
    ratingHalf: Int?,
    modifier: Modifier = Modifier,
    starSize: Dp = 16.dp,
    onRatingChange: ((Int?) -> Unit)? = null,
) {
    val filled = MaterialTheme.colorScheme.primary
    // Metin renginin soluk hali: hem açık hem koyu temada boş yıldız seçilebilir.
    val empty = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
    val description = ratingHalf
        ?.let { stringResource(R.string.rating_description, formatStars(it)) }
        ?: stringResource(R.string.rating_none)
    val currentRating by rememberUpdatedState(ratingHalf)
    val currentOnChange by rememberUpdatedState(onRatingChange)

    Canvas(
        modifier = modifier
            .semantics {
                contentDescription = description
                if (onRatingChange != null) {
                    // Ekran okuyucu kullananlar da puanı kaydırarak değiştirebilir.
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        (ratingHalf ?: 0).toFloat(), 0f..MAX_HALF_STARS.toFloat(), MAX_HALF_STARS - 1,
                    )
                    setProgress { value ->
                        onRatingChange(value.roundToInt().takeIf { it in 1..MAX_HALF_STARS })
                        true
                    }
                }
            }
            .then(
                if (onRatingChange == null) Modifier
                else Modifier.pointerInput(Unit) {
                    detectTapGestures { tap ->
                        val half = ceil(tap.x / size.width * MAX_HALF_STARS).toInt().coerceIn(1, MAX_HALF_STARS)
                        // Aynı puana tekrar dokunmak puanı kaldırır.
                        currentOnChange?.invoke(half.takeIf { it != currentRating })
                    }
                },
            )
            .size(width = starSize * STAR_COUNT, height = starSize),
    ) {
        val cell = size.height
        val star = starPath(center = Offset(cell / 2, cell / 2), radius = cell * 0.46f)
        repeat(STAR_COUNT) { index ->
            // Bu yıldızın ne kadarı dolu: 0, yarım ya da tam.
            val fill = (((ratingHalf ?: 0) - index * 2) / 2f).coerceIn(0f, 1f)
            translate(left = index * cell) {
                drawPath(star, empty)
                if (fill > 0f) clipRect(right = cell * fill) { drawPath(star, filled) }
            }
        }
    }
}

/** 7 → "3½", 8 → "4", 1 → "½". */
fun formatStars(ratingHalf: Int): String {
    val whole = (ratingHalf / 2).takeIf { it > 0 }?.toString().orEmpty()
    return whole + if (ratingHalf % 2 == 1) "½" else ""
}

/** Beş köşeli yıldız: dış ve iç çember üzerindeki 10 nokta birleştirilir. */
private fun starPath(center: Offset, radius: Float): Path = Path().apply {
    repeat(10) { i ->
        val r = if (i % 2 == 0) radius else radius * 0.45f
        val angle = -PI / 2 + i * PI / 5
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@Preview(showBackground = true)
@Composable
private fun StarRatingPreview() {
    IzTheme { StarRating(ratingHalf = 7, starSize = 40.dp, onRatingChange = {}) }
}
