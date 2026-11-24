package com.bil403.iz.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Son aramalar. Metnin kendisi birincil anahtar: aynı arama ikinci kez eklenmez, zamanı güncellenir. */
@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val query: String,
    @ColumnInfo(name = "searched_at") val searchedAt: Long,
)
