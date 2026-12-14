package com.bil403.iz.data.repository

import android.content.Context
import coil3.SingletonImageLoader
import com.bil403.iz.data.local.dao.MovieDao
import com.bil403.iz.di.IoDispatcher
import com.bil403.iz.domain.repository.CacheRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CacheRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val movieDao: MovieDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : CacheRepository {

    private val imageLoader get() = SingletonImageLoader.get(context)

    override suspend fun sizeBytes(): Long = withContext(ioDispatcher) { imageLoader.diskCache?.size ?: 0L }

    override suspend fun clear() {
        withContext(ioDispatcher) { imageLoader.diskCache?.clear() }
        imageLoader.memoryCache?.clear()
        movieDao.deleteUnreferenced()
    }
}
