package com.bil403.iz.domain

import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.domain.model.Genre
import com.bil403.iz.domain.model.MonthCount
import com.bil403.iz.domain.model.Stats
import java.time.LocalDate
import java.time.YearMonth

private const val MONTHS_SHOWN = 12
private const val RATING_STEPS = 10

/**
 * İstatistik hesabı: saf Kotlin, saf fonksiyon. Android, Room ve Compose'dan habersizdir;
 * aynı girdiye hep aynı sonucu verir, bu yüzden JVM'de kolayca test edilir (Hafta 3: Business Logic).
 * "Bugün" dışarıdan verilir: içeride LocalDate.now() çağırsaydık test her gün farklı sonuç verirdi.
 */
fun calculateStats(entries: List<DiaryEntry>, genres: List<Genre>, today: LocalDate): Stats {
    val ratings = entries.mapNotNull { it.ratingHalf }
    val perRating = ratings.groupingBy { it }.eachCount()
    val perMonth = entries.groupingBy { YearMonth.from(it.watchedOn) }.eachCount()
    val currentMonth = YearMonth.from(today)

    return Stats(
        totalWatches = entries.size,
        distinctFilms = entries.distinctBy { it.movie.id }.size,
        watchesThisYear = entries.count { it.watchedOn.year == today.year },
        averageStars = ratings.takeIf { it.isNotEmpty() }?.average()?.div(2),
        ratingDistribution = (1..RATING_STEPS).map { perRating[it] ?: 0 },
        monthly = (MONTHS_SHOWN - 1 downTo 0).map { monthsAgo ->
            val month = currentMonth.minusMonths(monthsAgo.toLong())
            MonthCount(month, perMonth[month] ?: 0)
        },
        topGenre = topGenre(entries, genres),
    )
}

/** Her izleme, filmin bütün türlerine bir oy verir. Eşitlikte alfabetik ilk tür seçilir. */
private fun topGenre(entries: List<DiaryEntry>, genres: List<Genre>): String? {
    val names = genres.associate { it.id to it.name }
    return entries
        .flatMap { it.movie.genreIds }
        .mapNotNull { names[it] }
        .groupingBy { it }
        .eachCount()
        .entries
        .minWithOrNull(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        ?.key
}
