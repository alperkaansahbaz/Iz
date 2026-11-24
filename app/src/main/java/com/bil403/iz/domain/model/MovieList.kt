package com.bil403.iz.domain.model

import androidx.compose.runtime.Immutable

private const val MAX_LIST_NAME = 40

/** Kullanıcının listesi. [movies] sıralıdır: ilk film 1 numara. */
@Immutable
data class MovieList(
    val id: Long,
    val name: String,
    val movies: List<Movie>,
)

/** Film detayındaki seçim satırı: bu film bu listede mi? */
@Immutable
data class ListChoice(
    val id: Long,
    val name: String,
    val size: Int,
    val containsMovie: Boolean,
)

fun isValidListName(name: String): Boolean = name.trim().length in 1..MAX_LIST_NAME
