package com.bil403.iz.data.mapper

import com.bil403.iz.data.local.entity.ListWithItems
import com.bil403.iz.domain.model.MovieList

/** @Relation sıra garantisi vermez: sıralama burada, köprü tablodaki position'a göre yapılır. */
fun ListWithItems.toDomain(): MovieList = MovieList(
    id = list.id,
    name = list.name,
    movies = items.sortedBy { it.item.position }.map { it.movie.toDomain() },
)
