package com.bil403.iz.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant
import java.time.LocalDate

/**
 * TMDB film bilgisinin yerel önbelleği (Hafta 4: @Entity, snake_case kolonlar).
 * Sadece API verisi tutar. Beğeni ve günlük gibi KULLANICI verileri ayrı tablolarda olacak:
 * önbellek yenilenince kullanıcının kayıtları ezilmesin.
 */
@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val id: Int,                                   // TMDB'nin kendi kimliği
    val title: String,
    @ColumnInfo(name = "original_title") val originalTitle: String,
    val overview: String,
    @ColumnInfo(name = "poster_path") val posterPath: String?,
    @ColumnInfo(name = "backdrop_path") val backdropPath: String?,
    @ColumnInfo(name = "release_date") val releaseDate: LocalDate?,
    @ColumnInfo(name = "vote_average") val voteAverage: Double,
    @ColumnInfo(name = "genre_ids") val genreIds: List<Int>,
    @ColumnInfo(name = "cached_at") val cachedAt: Long = Instant.now().toEpochMilli(),
)
