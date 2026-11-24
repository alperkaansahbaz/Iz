package com.bil403.iz.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/** Kullanıcının kendi listesi: "En iyi korku filmlerim". */
@Entity(
    tableName = "user_lists",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("user_id")],
)
data class UserListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "user_id") val userId: Long,
    val name: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

/**
 * KÖPRÜ TABLO (çoka-çok): bir listede çok film, bir film çok listede olabilir.
 * Birincil anahtar iki sütun birden: aynı film aynı listeye ikinci kez giremez, bunu veritabanı engeller.
 */
@Entity(
    tableName = "list_items",
    primaryKeys = ["list_id", "movie_id"],
    foreignKeys = [
        ForeignKey(
            entity = UserListEntity::class,
            parentColumns = ["id"],
            childColumns = ["list_id"],
            onDelete = ForeignKey.CASCADE,      // Liste silinince satırları da gider, filmler kalır
        ),
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movie_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("movie_id")],
)
data class ListItemEntity(
    @ColumnInfo(name = "list_id") val listId: Long,
    @ColumnInfo(name = "movie_id") val movieId: Int,
    /** Listedeki sıra. Aradan film çıkınca boşluk kalabilir, önemli olan büyüklük sırası. */
    val position: Int,
)

data class ListItemWithMovie(
    @Embedded val item: ListItemEntity,
    @Relation(parentColumn = "movie_id", entityColumn = "id") val movie: MovieEntity,
)

/**
 * Liste + satırları + filmleri: iç içe iki @Relation. Room'un @Junction'ı daha kısa olurdu ama
 * köprü tablodaki ek sütunu (position) okuyamaz, bizim sıraya ihtiyacımız var.
 */
data class ListWithItems(
    @Embedded val list: UserListEntity,
    @Relation(entity = ListItemEntity::class, parentColumn = "id", entityColumn = "list_id")
    val items: List<ListItemWithMovie>,
)
