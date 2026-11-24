package com.bil403.iz.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Bir kullanıcının bir filmle ilişkisi. Birincil anahtar İKİ sütun: aynı filmi iki kişi
 * ayrı ayrı beğenebilir. movies tablosundan bilerek ayrı: orası API önbelleği.
 *
 * Boolean'lar SQLite'ta 0/1 (INTEGER) olarak durur (Hafta 4: Boolean dönüşüm sırrı).
 */
@Entity(
    tableName = "user_movie_state",
    primaryKeys = ["user_id", "movie_id"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movie_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("movie_id"), Index("user_id", "is_liked"), Index("user_id", "in_watchlist")],
)
data class UserMovieStateEntity(
    @ColumnInfo(name = "user_id") val userId: Long,
    @ColumnInfo(name = "movie_id") val movieId: Int,
    @ColumnInfo(name = "is_liked") val isLiked: Boolean = false,
    @ColumnInfo(name = "in_watchlist") val inWatchlist: Boolean = false,
    @ColumnInfo(name = "liked_at") val likedAt: Long? = null,
    @ColumnInfo(name = "watchlisted_at") val watchlistedAt: Long? = null,
)
