package com.bil403.iz.data.repository

import android.content.Context
import coil3.SingletonImageLoader
import com.bil403.iz.data.local.dao.MovieDao
import com.bil403.iz.domain.repository.CacheRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CacheRepositoryImpl(
    private val context: Context,
    private val movieDao: MovieDao,
) : CacheRepository {

    private val imageLoader get() = SingletonImageLoader.get(context)

    override suspend fun sizeBytes(): Long = withContext(Dispatchers.IO) { imageLoader.diskCache?.size ?: 0L }

    override suspend fun clear() {
        withContext(Dispatchers.IO) { imageLoader.diskCache?.clear() }
        imageLoader.memoryCache?.clear()
        movieDao.deleteUnreferenced()
    }
}
