package com.bil403.iz.domain.repository

import kotlinx.coroutines.flow.Flow

interface SearchHistoryRepository {
    /** En yeni arama en başta. */
    fun observe(): Flow<List<String>>
    suspend fun add(query: String)
    suspend fun remove(query: String)
    suspend fun clear()
}
