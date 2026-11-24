package com.bil403.iz.domain.model

import androidx.compose.runtime.Immutable

/** Göz at başlıkları. [needsOption]: önce bir seçenek (hangi tür, hangi yıl) seçtirilir. */
enum class BrowseKind(val needsOption: Boolean) {
    NOW_PLAYING(false),
    UPCOMING(false),
    TOP_RATED(false),
    POPULAR(false),
    GENRE(true),
    YEARS(true),
    LANGUAGE(true),
    PROVIDER(true),
}

/** Seçilmiş süzgeç. [value] türüne göre: tür kimliği, "1990-1999", "ko", platform kimliği. */
data class BrowseFilter(val kind: BrowseKind, val value: String = "")

/** Seçim ekranındaki bir satır. */
@Immutable
data class BrowseOption(val value: String, val label: String, val logoPath: String? = null)

@Immutable
data class MoviePage(val movies: List<Movie>, val page: Int, val totalPages: Int)
