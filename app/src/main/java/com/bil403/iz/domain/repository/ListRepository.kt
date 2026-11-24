package com.bil403.iz.domain.repository

import com.bil403.iz.domain.model.MovieList
import kotlinx.coroutines.flow.Flow

/** Kullanıcının kendi listeleri. Tamamen yerel, internet gerektirmez. */
interface ListRepository {
    /** En son açılan liste en üstte. */
    fun observeLists(): Flow<List<MovieList>>

    /** Liste silinmişse ya da bu kullanıcının değilse null. */
    fun observeList(listId: Long): Flow<MovieList?>

    suspend fun create(name: String, firstMovieId: Int? = null)
    suspend fun rename(listId: Long, name: String)
    suspend fun delete(listId: Long)
    suspend fun toggleMovie(listId: Long, movieId: Int)
    suspend fun move(listId: Long, movieId: Int, up: Boolean)
}
