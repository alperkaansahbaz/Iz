package com.bil403.iz.ui.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min

// =============================================================================
// Geniş ekran kuralları (tablet, yatay telefon). Telefonun dik ekranında hiçbiri devreye
// girmez: sınırlar telefon genişliğinin üstünde. Ölçüler tek yerde ki ekranlar aynı dili konuşsun.
// =============================================================================

/** Okunur satır genişliği. Bundan geniş metin ve düğme, gözü satır başına geri yollamakta zorlanır. */
val ContentMaxWidth = 640.dp

/** Detaydaki başlık görselinin tavanı. Yoksa yatay tablette 16:9 görsel bütün ekranı kaplar. */
val HeaderMaxHeight = 320.dp

/** Fragman videosu kırpılamaz: yüksekliği tavanda kalsın diye genişliği sınırlanır (16:9). */
val PlayerMaxWidth = HeaderMaxHeight * 16f / 9f

/** Bu genişliğin üstünde başlıkta daha büyük görsel indirilir: tablette w780 bulanık kalıyor. */
val WideScreenWidth = 600.dp

private val PosterMinWidth = 120.dp
private const val MIN_POSTER_COLUMNS = 3

/** İçerik sütunu: dar ekranda tam genişlik, geniş ekranda ortada en fazla [ContentMaxWidth]. */
fun Modifier.readableWidth(): Modifier = widthIn(max = ContentMaxWidth).fillMaxWidth()

/** 16:9 başlık yüksekliği. Geniş ekranda tavana takılır, görsel yanlardan değil üstten-alttan kırpılır. */
fun headerHeight(width: Dp): Dp = min(width * 9f / 16f, HeaderMaxHeight)

/**
 * Bu genişliğe, en az [PosterMinWidth] genişlikte kaç afiş sığar?
 * n afiş + (n - 1) boşluk <= genişlik  =>  n <= (genişlik + boşluk) / (afiş + boşluk).
 * Telefonda 3 (eskisi gibi), dik tablette 5, yatay tablette 8 civarı.
 */
fun posterColumns(contentWidth: Dp, spacing: Dp): Int =
    ((contentWidth + spacing) / (PosterMinWidth + spacing)).toInt().coerceAtLeast(MIN_POSTER_COLUMNS)
