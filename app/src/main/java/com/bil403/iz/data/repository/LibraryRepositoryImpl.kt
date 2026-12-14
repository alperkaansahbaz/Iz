package com.bil403.iz.data.repository

import com.bil403.iz.data.local.dao.LibraryDao
import com.bil403.iz.data.mapper.toDomain
import com.bil403.iz.domain.model.LibraryState
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.repository.LibraryRepository
import com.bil403.iz.domain.repository.SessionProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LibraryRepositoryImpl @Inject constructor(
    private val libraryDao: LibraryDao,
    private val session: SessionProvider,
) : LibraryRepository {

    override fun observeState(movieId: Int): Flow<LibraryState> =
        session.scoped(LibraryState()) { userId -> libraryDao.observe(userId, movieId).map { it.toDomain() } }

    override fun observeLiked(): Flow<List<Movie>> =
        session.scoped(emptyList()) { userId ->
            libraryDao.observeLiked(userId).map { rows -> rows.map { it.toDomain() } }
        }

    override fun observeWatchlist(): Flow<List<Movie>> =
        session.scoped(emptyList()) { userId ->
            libraryDao.observeWatchlist(userId).map { rows -> rows.map { it.toDomain() } }
        }

    override suspend fun toggleLiked(movieId: Int) = session.withUser { userId ->
        libraryDao.toggleLiked(userId, movieId, System.currentTimeMillis())
    }

    override suspend fun toggleWatchlist(movieId: Int) = session.withUser { userId ->
        libraryDao.toggleWatchlist(userId, movieId, System.currentTimeMillis())
    }
}
