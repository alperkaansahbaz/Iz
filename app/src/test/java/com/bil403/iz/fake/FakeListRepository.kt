package com.bil403.iz.fake

import com.bil403.iz.domain.model.MovieList
import com.bil403.iz.domain.repository.ListRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeListRepository(vararg initial: MovieList) : ListRepository {
    val lists = MutableStateFlow(initial.toList())

    override fun observeLists(): Flow<List<MovieList>> = lists
    override fun observeList(listId: Long): Flow<MovieList?> = lists.map { all -> all.find { it.id == listId } }

    override suspend fun create(name: String, firstMovieId: Int?) = lists.update { all ->
        all + MovieList(all.size + 1L, name, listOfNotNull(firstMovieId?.let { testMovie(it) }))
    }

    override suspend fun rename(listId: Long, name: String) = change(listId) { it.copy(name = name) }

    override suspend fun delete(listId: Long) = lists.update { all -> all.filterNot { it.id == listId } }

    override suspend fun toggleMovie(listId: Long, movieId: Int) = change(listId) { list ->
        val without = list.movies.filterNot { it.id == movieId }
        list.copy(movies = if (without.size < list.movies.size) without else without + testMovie(movieId))
    }

    override suspend fun move(listId: Long, movieId: Int, up: Boolean) = change(listId) { list ->
        val from = list.movies.indexOfFirst { it.id == movieId }
        val to = if (up) from - 1 else from + 1
        if (from < 0 || to !in list.movies.indices) list
        else list.copy(movies = list.movies.toMutableList().apply { add(to, removeAt(from)) })
    }

    private fun change(listId: Long, block: (MovieList) -> MovieList) =
        lists.update { all -> all.map { if (it.id == listId) block(it) else it } }
}
