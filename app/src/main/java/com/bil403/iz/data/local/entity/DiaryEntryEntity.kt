package com.bil403.iz.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.time.LocalDate

/**
 * Günlük kaydı. Bir filmin BİRDEN ÇOK kaydı olabilir (1-N ilişki, Hafta 4: ForeignKey).
 * "İzlendi" diye bir sütun yok: kaydı olan film izlenmiştir. Aynı bilgi iki yerde tutulmaz.
 */
@Entity(
    tableName = "diary_entries",
    foreignKeys = [
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movie_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("movie_id"), Index("watched_on")],
)
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "movie_id") val movieId: Int,
    @ColumnInfo(name = "watched_on") val watchedOn: LocalDate,
    /** Yarım yıldız sayısı: 1..10, null = puan yok. Tam sayı, ondalık yuvarlama hatası olmaz. */
    @ColumnInfo(name = "rating_half") val ratingHalf: Int?,
    val review: String?,
    @ColumnInfo(name = "is_rewatch") val isRewatch: Boolean,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

/** Kayıt + filmi + kullanıcının filmle ilişkisi. Room üç tabloyu tek nesnede toplar. */
data class DiaryEntryWithMovie(
    @Embedded val entry: DiaryEntryEntity,
    @Relation(parentColumn = "movie_id", entityColumn = "id") val movie: MovieEntity,
    @Relation(parentColumn = "movie_id", entityColumn = "movie_id") val state: UserMovieStateEntity?,
)
