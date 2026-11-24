package com.bil403.iz.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Kullanıcının beğenisi ve izleme listesi. movies tablosundan bilerek ayrı:
 * orası API önbelleği, her yenilemede üzerine yazılır.
 *
 * Boolean'lar SQLite'ta 0/1 (INTEGER) olarak durur (Hafta 4: Boolean dönüşüm sırrı).
 * İndeksler "beğenilenler" ve "izlenecekler" sorgularını hızlandırır.
 */
@Entity(
    tableName = "user_movie_state",
    foreignKeys = [
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movie_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("is_liked"), Index("in_watchlist")],
)
data class UserMovieStateEntity(
    @PrimaryKey @ColumnInfo(name = "movie_id") val movieId: Int,
    @ColumnInfo(name = "is_liked") val isLiked: Boolean = false,
    @ColumnInfo(name = "in_watchlist") val inWatchlist: Boolean = false,
    @ColumnInfo(name = "liked_at") val likedAt: Long? = null,
    @ColumnInfo(name = "watchlisted_at") val watchlistedAt: Long? = null,
)
