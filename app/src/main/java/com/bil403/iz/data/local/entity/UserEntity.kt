package com.bil403.iz.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Yerel hesap. Şifrenin kendisi hiçbir yerde tutulmaz, yalnızca tuzlanmış özeti (hash) vardır.
 * Misafirin kullanıcı adı ve şifresi yoktur (null).
 */
@Entity(tableName = "users", indices = [Index("username", unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String?,
    @ColumnInfo(name = "display_name") val displayName: String,
    @ColumnInfo(name = "password_hash") val passwordHash: String?,
    @ColumnInfo(name = "is_guest") val isGuest: Boolean,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

/**
 * Açık oturum: tabloda en fazla bir satır olur (id hep 0), satır yoksa oturum kapalıdır.
 * Oturum da Room'da olduğu için Flow ile dinlenir: çıkış yapılınca bütün ekranlar haberdar olur (SSOT).
 */
@Entity(
    tableName = "app_session",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE,      // Hesap silinirse oturum da kapanır
        ),
    ],
    indices = [Index("user_id")],
)
data class SessionEntity(
    @PrimaryKey val id: Int = 0,
    @ColumnInfo(name = "user_id") val userId: Long,
)
