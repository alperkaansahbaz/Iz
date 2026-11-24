package com.bil403.iz.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import com.bil403.iz.data.local.entity.SessionEntity
import com.bil403.iz.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT u.* FROM users AS u INNER JOIN app_session AS s ON s.user_id = u.id")
    fun observeCurrentUser(): Flow<UserEntity?>

    @Query("SELECT user_id FROM app_session")
    fun observeUserId(): Flow<Long?>

    @Query("SELECT * FROM users WHERE username = :username")
    suspend fun findByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE is_guest = 1 ORDER BY id LIMIT 1")
    suspend fun findGuest(): UserEntity?

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM users AS u WHERE u.is_guest = 1 AND (
                EXISTS(SELECT 1 FROM diary_entries AS d WHERE d.user_id = u.id)
                OR EXISTS(SELECT 1 FROM user_movie_state AS s WHERE s.user_id = u.id)
                OR EXISTS(SELECT 1 FROM user_lists AS l WHERE l.user_id = u.id)
            )
        )
        """,
    )
    suspend fun guestHasData(): Boolean

    @Query("SELECT u.* FROM users AS u INNER JOIN app_session AS s ON s.user_id = u.id")
    suspend fun findCurrentUser(): UserEntity?

    @Query("UPDATE users SET display_name = :name WHERE id = :userId")
    suspend fun updateName(userId: Long, name: String)

    @Query("UPDATE users SET password_hash = :hash WHERE id = :userId")
    suspend fun updatePassword(userId: Long, hash: String)

    /** Günlük, beğeniler, listeler, aramalar ve oturum CASCADE ile birlikte silinir. */
    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun delete(userId: Long)

    @Insert
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)

    @Upsert
    suspend fun setSession(session: SessionEntity)

    @Query("DELETE FROM app_session")
    suspend fun clearSession()

    /**
     * Kayıt ve oturum açma tek işlem (ACID). [claimGuest] ise misafir satırı hesaba dönüşür:
     * kimliği aynı kaldığı için günlük ve beğeniler taşınmadan yeni hesabın olur.
     * @return kullanıcı adı doluysa false
     */
    @Transaction
    suspend fun register(user: UserEntity, claimGuest: Boolean): Boolean {
        if (user.username == null || findByUsername(user.username) != null) return false
        val guest = if (claimGuest) findGuest() else null
        val id = if (guest != null) {
            update(user.copy(id = guest.id, createdAt = guest.createdAt))
            guest.id
        } else {
            insert(user)
        }
        setSession(SessionEntity(userId = id))
        return true
    }

    /** Tek bir misafir satırı vardır: misafir çıkıp geri gelirse kayıtlarını bulur. */
    @Transaction
    suspend fun continueAsGuest(newGuest: UserEntity) {
        val id = findGuest()?.id ?: insert(newGuest)
        setSession(SessionEntity(userId = id))
    }
}
