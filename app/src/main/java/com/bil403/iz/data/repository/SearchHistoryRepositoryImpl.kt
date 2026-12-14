package com.bil403.iz.data.repository

import com.bil403.iz.data.local.dao.SearchHistoryDao
import com.bil403.iz.data.local.entity.RecentSearchEntity
import com.bil403.iz.domain.repository.SearchHistoryRepository
import com.bil403.iz.domain.repository.SessionProvider
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

private const val HISTORY_LIMIT = 8

@Singleton
class SearchHistoryRepositoryImpl @Inject constructor(
    private val dao: SearchHistoryDao,
    private val session: SessionProvider,
) : SearchHistoryRepository {

    override fun observe(): Flow<List<String>> = session.scoped(emptyList()) { userId -> dao.observe(userId) }

    override suspend fun add(query: String) = session.withUser { userId ->
        val text = query.trim()
        if (text.isNotEmpty()) dao.add(RecentSearchEntity(userId, text, System.currentTimeMillis()), HISTORY_LIMIT)
    }

    override suspend fun remove(query: String) = session.withUser { userId -> dao.delete(userId, query) }

    override suspend fun clear() = session.withUser { userId -> dao.clear(userId) }
}
