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
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE,      // Hesap silinince günlüğü de silinir
        ),
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movie_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("user_id", "watched_on"), Index("movie_id")],
)
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "user_id") val userId: Long,
    @ColumnInfo(name = "movie_id") val movieId: Int,
    @ColumnInfo(name = "watched_on") val watchedOn: LocalDate,
    /** Yarım yıldız sayısı: 1..10, null = puan yok. Tam sayı, ondalık yuvarlama hatası olmaz. */
    @ColumnInfo(name = "rating_half") val ratingHalf: Int?,
    val review: String?,
    @ColumnInfo(name = "is_rewatch") val isRewatch: Boolean,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

/** Kayıt + filmi + o kullanıcının beğenisi. Beğeni sorgudaki LEFT JOIN'den gelir. */
data class DiaryEntryWithMovie(
    @Embedded val entry: DiaryEntryEntity,
    @ColumnInfo(name = "is_liked") val isLiked: Boolean,
    @Relation(parentColumn = "movie_id", entityColumn = "id") val movie: MovieEntity,
)
