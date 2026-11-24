package com.bil403.iz.data.mapper

import com.bil403.iz.data.local.entity.GenreEntity
import com.bil403.iz.data.local.entity.MovieEntity
import com.bil403.iz.data.remote.dto.GenreDto
import com.bil403.iz.data.remote.dto.MovieDto
import com.bil403.iz.domain.model.Genre
import com.bil403.iz.domain.model.Movie
import java.time.LocalDate

// Katmanlar arası dönüşümler: extension function'lar (Hafta 1) ile DTO → Entity → Domain (Hafta 4).

/** Kimliği ya da başlığı olmayan kayıt kullanılamaz: null döner ve listeden elenir. */
fun MovieDto.toEntity(): MovieEntity? {
    val safeId = id ?: return null
    val safeTitle = title?.takeIf(String::isNotBlank)
        ?: originalTitle?.takeIf(String::isNotBlank)
        ?: return null
    return MovieEntity(
        id = safeId,
        title = safeTitle,
        originalTitle = originalTitle.orEmpty(),
        overview = overview.orEmpty(),
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate.toLocalDateOrNull(),
        voteAverage = voteAverage ?: 0.0,
        genreIds = genreIds.orEmpty(),
    )
}

fun GenreDto.toEntity(): GenreEntity? {
    val safeId = id ?: return null
    val safeName = name?.takeIf(String::isNotBlank) ?: return null
    return GenreEntity(safeId, safeName)
}

fun MovieEntity.toDomain(): Movie = Movie(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate,
    voteAverage = voteAverage,
    genreIds = genreIds,
)

fun GenreEntity.toDomain(): Genre = Genre(id, name)

/** TMDB, tarihi bilinmeyen filmlerde boş metin gönderiyor. */
private fun String?.toLocalDateOrNull(): LocalDate? =
    this?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
