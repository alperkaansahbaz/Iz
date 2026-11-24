package com.bil403.iz.ui

import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.DataResult
import com.bil403.iz.domain.model.MovieDetail
import com.bil403.iz.fake.FakeDiaryRepository
import com.bil403.iz.fake.FakeLibraryRepository
import com.bil403.iz.fake.FakeListRepository
import com.bil403.iz.fake.FakeMovieRepository
import com.bil403.iz.fake.testMovie
import com.bil403.iz.ui.detail.DetailUiState
import com.bil403.iz.ui.detail.DetailViewModel
import com.bil403.iz.ui.detail.ExtrasState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val movies = FakeMovieRepository()
    private val detail = MovieDetail(120, emptyList(), emptyList(), null)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.startViewModel(): DetailViewModel =
        DetailViewModel(1, movies, FakeLibraryRepository(), FakeDiaryRepository(), FakeListRepository()).also { vm ->
            backgroundScope.launch(dispatcher) { vm.uiState.collect {} }
        }

    @Test
    fun `film ve ekler gelince Success`() = runTest(dispatcher) {
        movies.movie.value = testMovie(1)
        movies.onFetchDetail = { DataResult.Success(detail) }
        val state = startViewModel().uiState.value as DetailUiState.Success
        assertEquals(ExtrasState.Ready(detail), state.extras)
    }

    @Test
    fun `cevrimdisi ama film kayitliysa temel bilgi gorunur`() = runTest(dispatcher) {
        movies.movie.value = testMovie(1)
        movies.onFetchDetail = { DataResult.Failure(DataError.NO_CONNECTION) }
        val state = startViewModel().uiState.value as DetailUiState.Success
        assertEquals(ExtrasState.Failed(DataError.NO_CONNECTION), state.extras)
    }

    @Test
    fun `cevrimdisi ve film kayitli degilse Error`() = runTest(dispatcher) {
        movies.onFetchDetail = { DataResult.Failure(DataError.NO_CONNECTION) }
        assertEquals(DetailUiState.Error(DataError.NO_CONNECTION), startViewModel().uiState.value)
    }

    @Test
    fun `begeni ve izleme listesi birbirinden bagimsiz acilip kapanir`() = runTest(dispatcher) {
        movies.movie.value = testMovie(1)
        val vm = startViewModel()

        vm.onLikeClick()
        vm.onWatchlistClick()
        vm.onLikeClick()

        val library = (vm.uiState.value as DetailUiState.Success).library
        assertFalse(library.isLiked)
        assertTrue(library.inWatchlist)
    }
}
