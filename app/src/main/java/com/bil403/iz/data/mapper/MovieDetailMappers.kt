package com.bil403.iz.data.mapper

import com.bil403.iz.data.local.entity.MovieEntity
import com.bil403.iz.data.local.entity.UserMovieStateEntity
import com.bil403.iz.data.remote.dto.CastDto
import com.bil403.iz.data.remote.dto.MovieDetailDto
import com.bil403.iz.data.remote.dto.MovieDto
import com.bil403.iz.data.remote.dto.VideoDto
import com.bil403.iz.domain.model.CastMember
import com.bil403.iz.domain.model.LibraryState
import com.bil403.iz.domain.model.MovieDetail
import com.bil403.iz.domain.model.Trailer

private const val MAX_CAST = 12

/** Temel alanlar liste yanıtıyla aynı kuraldan geçer: kural tek yerde yazılı (MovieDto.toEntity). */
fun MovieDetailDto.toEntity(): MovieEntity? = MovieDto(
    id = id,
    title = title,
    originalTitle = originalTitle,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    genreIds = genres?.mapNotNull { it.id },
).toEntity()

fun MovieDetailDto.toDomain(): MovieDetail = MovieDetail(
    runtimeMinutes = runtime?.takeIf { it > 0 },       // TMDB bilinmeyen süreyi 0 gönderiyor
    genreNames = genres.orEmpty().mapNotNull { it.name?.takeIf(String::isNotBlank) },
    cast = credits?.cast.orEmpty().mapNotNull { it.toDomain() }.distinctBy { it.id }.take(MAX_CAST),
    trailer = videos?.results.orEmpty().pickTrailer(),
)

private fun CastDto.toDomain(): CastMember? {
    val safeId = id ?: return null
    val safeName = name?.takeIf(String::isNotBlank) ?: return null
    return CastMember(safeId, safeName, character.orEmpty(), profilePath)
}

/** YouTube fragmanları arasından: önce Türkçe, sonra resmî olan. */
fun List<VideoDto>.pickTrailer(): Trailer? =
    filter { it.site == "YouTube" && it.type == "Trailer" && !it.key.isNullOrBlank() }
        .sortedWith(
            compareByDescending<VideoDto> { it.language == "tr" }
                .thenByDescending { it.official == true },
        )
        .firstOrNull()
        ?.let { Trailer(youtubeKey = it.key.orEmpty(), name = it.name.orEmpty()) }

/** Kayıt yoksa (film hiç işaretlenmemişse) varsayılan: ikisi de kapalı. */
fun UserMovieStateEntity?.toDomain(): LibraryState =
    LibraryState(isLiked = this?.isLiked ?: false, inWatchlist = this?.inWatchlist ?: false)
