package com.bil403.iz.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey

/** Son aramalar. Kullanıcı + metin birlikte anahtar: aynı arama ikinci kez eklenmez, zamanı güncellenir. */
@Entity(
    tableName = "recent_searches",
    primaryKeys = ["user_id", "query"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class RecentSearchEntity(
    @ColumnInfo(name = "user_id") val userId: Long,
    val query: String,
    @ColumnInfo(name = "searched_at") val searchedAt: Long,
)
