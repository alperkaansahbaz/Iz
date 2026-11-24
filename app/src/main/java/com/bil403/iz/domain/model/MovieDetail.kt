package com.bil403.iz.domain.model

import androidx.compose.runtime.Immutable

/** Detay ekranının ağdan gelen ek bilgileri. Temel film bilgisi Room'daki [Movie]'den gelir. */
@Immutable
data class MovieDetail(
    val runtimeMinutes: Int?,
    val genreNames: List<String>,
    val cast: List<CastMember>,
    val trailer: Trailer?,
)

@Immutable
data class CastMember(val id: Int, val name: String, val character: String, val profilePath: String?)

@Immutable
data class Trailer(val youtubeKey: String, val name: String)

/** Kullanıcının bir filmle ilişkisi. */
@Immutable
data class LibraryState(val isLiked: Boolean = false, val inWatchlist: Boolean = false)
