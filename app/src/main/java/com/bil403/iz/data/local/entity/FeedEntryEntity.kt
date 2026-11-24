package com.bil403.iz.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.bil403.iz.domain.model.Feed

/**
 * "Hangi film hangi listede kaçıncı sırada?" Aynı film hem trend hem popüler olabilir;
 * film bilgisi bir kez saklanır, listeler sadece kimliğine işaret eder (Hafta 4: ForeignKey).
 */
@Entity(
    tableName = "feed_entries",
    primaryKeys = ["feed", "position"],
    foreignKeys = [
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movie_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("movie_id")],
)
data class FeedEntryEntity(
    val feed: Feed,
    val position: Int,
    @ColumnInfo(name = "movie_id") val movieId: Int,
)
