package com.bil403.iz.data.repository

import com.bil403.iz.data.local.dao.ListDao
import com.bil403.iz.data.local.entity.UserListEntity
import com.bil403.iz.data.mapper.toDomain
import com.bil403.iz.domain.model.MovieList
import com.bil403.iz.domain.model.isValidListName
import com.bil403.iz.domain.repository.ListRepository
import com.bil403.iz.domain.repository.SessionProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ListRepositoryImpl @Inject constructor(
    private val listDao: ListDao,
    private val session: SessionProvider,
) : ListRepository {

    override fun observeLists(): Flow<List<MovieList>> =
        session.scoped(emptyList()) { userId ->
            listDao.observeAll(userId).map { rows -> rows.map { it.toDomain() } }
        }

    override fun observeList(listId: Long): Flow<MovieList?> =
        session.scoped(null) { userId -> listDao.observe(userId, listId).map { it?.toDomain() } }

    override suspend fun create(name: String, firstMovieId: Int?) = session.withUser { userId ->
        if (isValidListName(name)) {
            val list = UserListEntity(userId = userId, name = name.trim(), createdAt = System.currentTimeMillis())
            listDao.create(list, firstMovieId)
        }
    }

    override suspend fun rename(listId: Long, name: String) = session.withUser { userId ->
        if (isValidListName(name)) listDao.rename(userId, listId, name.trim())
    }

    override suspend fun delete(listId: Long) = session.withUser { userId -> listDao.deleteList(userId, listId) }

    override suspend fun toggleMovie(listId: Long, movieId: Int) =
        session.withUser { userId -> listDao.toggleMovie(userId, listId, movieId) }

    override suspend fun move(listId: Long, movieId: Int, up: Boolean) =
        session.withUser { userId -> listDao.move(userId, listId, movieId, up) }
}
