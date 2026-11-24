package com.bil403.iz.domain.model

import androidx.compose.runtime.Immutable
import java.time.LocalDate

/**
 * Uygulamanın saf film modeli: ne JSON'dan ne SQL'den haberi var (Hafta 4: Mapping zorunluluğu).
 * @Immutable: Compose'a "bu nesne değişmez" sözü verir, gereksiz recomposition atlanır (Hafta 2).
 */
@Immutable
data class Movie(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: LocalDate?,
    val voteAverage: Double,
    val genreIds: List<Int>,
)

@Immutable
data class Genre(val id: Int, val name: String)

/** Keşfet ekranındaki listeler. */
enum class Feed { TRENDING, POPULAR }
