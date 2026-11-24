package com.bil403.iz.data.mapper

import com.bil403.iz.data.remote.TmdbApiService
import com.bil403.iz.data.remote.dto.MoviePageDto
import com.bil403.iz.data.remote.dto.WatchProviderDto
import com.bil403.iz.domain.model.BrowseFilter
import com.bil403.iz.domain.model.BrowseKind
import com.bil403.iz.domain.model.BrowseOption
import com.bil403.iz.domain.model.MoviePage
import java.time.LocalDate

private const val NOW_PLAYING_DAYS = 45L
private const val UPCOMING_DAYS = 180L
private const val MAX_PAGES = 500          // TMDB 500. sayfadan sonrasını vermiyor

/** Sinema gösterimi: 2 = sınırlı, 3 = genel. "|" TMDB'de "ya da" demek. */
private const val THEATRICAL = "2|3"

/**
 * Göz at süzgecini TMDB parametrelerine çevirir. Saf fonksiyon: "bugün" dışarıdan gelir, JVM'de test edilir.
 * when ifadesi bütün BrowseKind'ları kapsar; yeni bir başlık eklenip burada unutulursa kod derlenmez.
 */
fun BrowseFilter.toQueryParams(today: LocalDate): Map<String, String> {
    val byPopularity = mapOf("sort_by" to "popularity.desc")
    return when (kind) {
        BrowseKind.POPULAR -> byPopularity
        BrowseKind.NOW_PLAYING -> byPopularity + theatrical(today.minusDays(NOW_PLAYING_DAYS), today)
        BrowseKind.UPCOMING -> byPopularity + theatrical(today.plusDays(1), today.plusDays(UPCOMING_DAYS))
        // Oy alt sınırı olmasa tek oyla 10 puan almış bilinmeyen filmler başa geçerdi.
        BrowseKind.TOP_RATED -> mapOf("sort_by" to "vote_average.desc", "vote_count.gte" to "1500")
        BrowseKind.GENRE -> byPopularity + ("with_genres" to value)
        BrowseKind.LANGUAGE -> byPopularity + ("with_original_language" to value)
        BrowseKind.PROVIDER -> byPopularity + mapOf(
            "with_watch_providers" to value,
            "watch_region" to TmdbApiService.REGION,
        )
        BrowseKind.YEARS -> {
            val (first, last) = value.split("-").let { it.first() to it.last() }
            byPopularity + mapOf(
                "primary_release_date.gte" to "$first-01-01",
                "primary_release_date.lte" to "$last-12-31",
            )
        }
    }
}

private fun theatrical(from: LocalDate, to: LocalDate) = mapOf(
    "region" to TmdbApiService.REGION,
    "with_release_type" to THEATRICAL,
    "release_date.gte" to from.toString(),
    "release_date.lte" to to.toString(),
)

fun MoviePageDto.toDomain(): MoviePage = MoviePage(
    movies = results.orEmpty().mapNotNull { it.toEntity()?.toDomain() }.distinctBy { it.id },
    page = page ?: 1,
    totalPages = (totalPages ?: 1).coerceIn(1, MAX_PAGES),
)

fun WatchProviderDto.toOption(): BrowseOption? {
    val safeId = id ?: return null
    val safeName = name?.takeIf(String::isNotBlank) ?: return null
    return BrowseOption(value = safeId.toString(), label = safeName, logoPath = logoPath)
}
