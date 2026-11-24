package com.bil403.iz.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.bil403.iz.data.local.entity.RecentSearchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchHistoryDao {

    @Query("SELECT `query` FROM recent_searches ORDER BY searched_at DESC")
    fun observe(): Flow<List<String>>

    @Upsert
    suspend fun upsert(search: RecentSearchEntity)

    /** En yeni [limit] arama dışındakileri siler: tablo sonsuza kadar büyümez. */
    @Query(
        """
        DELETE FROM recent_searches WHERE `query` NOT IN (
            SELECT `query` FROM recent_searches ORDER BY searched_at DESC LIMIT :limit
        )
        """,
    )
    suspend fun trim(limit: Int)

    @Transaction
    suspend fun add(search: RecentSearchEntity, limit: Int) {
        upsert(search)
        trim(limit)
    }

    @Query("DELETE FROM recent_searches WHERE `query` = :query")
    suspend fun delete(query: String)

    @Query("DELETE FROM recent_searches")
    suspend fun clear()
}
