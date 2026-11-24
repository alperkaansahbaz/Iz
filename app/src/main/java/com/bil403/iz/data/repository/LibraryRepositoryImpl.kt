package com.bil403.iz.data.repository

import com.bil403.iz.data.local.dao.LibraryDao
import com.bil403.iz.data.mapper.toDomain
import com.bil403.iz.domain.model.LibraryState
import com.bil403.iz.domain.repository.LibraryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LibraryRepositoryImpl(private val libraryDao: LibraryDao) : LibraryRepository {

    override fun observeState(movieId: Int): Flow<LibraryState> =
        libraryDao.observe(movieId).map { it.toDomain() }

    override suspend fun toggleLiked(movieId: Int) =
        libraryDao.toggleLiked(movieId, System.currentTimeMillis())

    override suspend fun toggleWatchlist(movieId: Int) =
        libraryDao.toggleWatchlist(movieId, System.currentTimeMillis())
}
