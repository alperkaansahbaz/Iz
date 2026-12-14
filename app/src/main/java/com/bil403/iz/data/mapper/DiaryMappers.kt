package com.bil403.iz.data.mapper

import com.bil403.iz.data.local.entity.DiaryEntryEntity
import com.bil403.iz.data.local.entity.DiaryEntryWithMovie
import com.bil403.iz.domain.model.DiaryDraft
import com.bil403.iz.domain.model.DiaryEntry

fun DiaryEntryWithMovie.toDomain(): DiaryEntry = DiaryEntry(
    id = entry.id,
    movie = movie.toDomain(),
    watchedOn = entry.watchedOn,
    ratingHalf = entry.ratingHalf,
    review = entry.review,
    isRewatch = entry.isRewatch,
    isLiked = isLiked,
)

/** Geçersiz puan ve boş inceleme diske yazılmaz, null olur. */
/** Veritabanı satırından form verisine: "Geri al" için silinmeden önce alınan kopya. */
fun DiaryEntryEntity.toDraft(): DiaryDraft = DiaryDraft(id, movieId, watchedOn, ratingHalf, review, isRewatch)

fun DiaryDraft.toEntity(userId: Long, createdAt: Long): DiaryEntryEntity = DiaryEntryEntity(
    id = id,
    userId = userId,
    movieId = movieId,
    watchedOn = watchedOn,
    ratingHalf = ratingHalf?.takeIf { it in 1..10 },
    review = review?.trim()?.takeIf(String::isNotEmpty),
    isRewatch = isRewatch,
    createdAt = createdAt,
)
