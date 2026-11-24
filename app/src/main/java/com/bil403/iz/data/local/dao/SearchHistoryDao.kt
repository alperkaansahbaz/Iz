package com.bil403.iz.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.bil403.iz.data.local.entity.RecentSearchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchHistoryDao {

    @Query("SELECT `query` FROM recent_searches WHERE user_id = :userId ORDER BY searched_at DESC")
    fun observe(userId: Long): Flow<List<String>>

    @Upsert
    suspend fun upsert(search: RecentSearchEntity)

    /** Kullanıcının en yeni [limit] araması dışındakileri siler: tablo sonsuza kadar büyümez. */
    @Query(
        """
        DELETE FROM recent_searches WHERE user_id = :userId AND `query` NOT IN (
            SELECT `query` FROM recent_searches WHERE user_id = :userId
            ORDER BY searched_at DESC LIMIT :limit
        )
        """,
    )
    suspend fun trim(userId: Long, limit: Int)

    @Transaction
    suspend fun add(search: RecentSearchEntity, limit: Int) {
        upsert(search)
        trim(search.userId, limit)
    }

    @Query("DELETE FROM recent_searches WHERE user_id = :userId AND `query` = :query")
    suspend fun delete(userId: Long, query: String)

    @Query("DELETE FROM recent_searches WHERE user_id = :userId")
    suspend fun clear(userId: Long)
}
