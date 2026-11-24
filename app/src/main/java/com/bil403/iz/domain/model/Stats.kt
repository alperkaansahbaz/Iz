package com.bil403.iz.domain.model

import androidx.compose.runtime.Immutable
import java.time.YearMonth

/** Günlükten hesaplanan istatistikler. Hiçbiri diskte tutulmaz, her değişimde yeniden hesaplanır. */
@Immutable
data class Stats(
    val totalWatches: Int,
    val distinctFilms: Int,
    val watchesThisYear: Int,
    /** 5 yıldız üzerinden; hiç puan verilmediyse null. */
    val averageStars: Double?,
    /** 10 değer: ilk sıra ½ yıldız, son sıra 5 yıldız. */
    val ratingDistribution: List<Int>,
    /** Son 12 ay, eskiden yeniye. Boş aylar da 0 olarak yer alır. */
    val monthly: List<MonthCount>,
    val topGenre: String?,
)

@Immutable
data class MonthCount(val month: YearMonth, val count: Int)
