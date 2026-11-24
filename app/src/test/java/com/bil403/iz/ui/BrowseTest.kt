package com.bil403.iz.ui

import com.bil403.iz.data.mapper.toQueryParams
import com.bil403.iz.domain.model.BrowseFilter
import com.bil403.iz.domain.model.BrowseKind
import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.DataResult
import com.bil403.iz.domain.model.MoviePage
import com.bil403.iz.fake.FakeBrowseRepository
import com.bil403.iz.fake.testMovie
import com.bil403.iz.ui.browse.BrowseListViewModel
import com.bil403.iz.ui.browse.languageOptions
import com.bil403.iz.ui.browse.yearOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class BrowseTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeBrowseRepository()
    private val today = LocalDate.of(2026, 11, 24)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = BrowseListViewModel(BrowseFilter(BrowseKind.POPULAR), repository)

    @Test
    fun `sayfalar sirayla eklenir ve son sayfada durur`() = runTest(dispatcher) {
        repository.onMovies = { page -> DataResult.Success(MoviePage(listOf(testMovie(page)), page, 2)) }
        val vm = viewModel()
        advanceUntilIdle()
        vm.loadMore()
        advanceUntilIdle()
        vm.loadMore()
        advanceUntilIdle()
        assertEquals(listOf(1, 2), repository.requestedPages)
        assertEquals(listOf(1, 2), vm.uiState.value.movies.map { it.id })
        assertTrue(vm.uiState.value.endReached)
    }

    @Test
    fun `yukleme surerken ayni sayfa ikinci kez istenmez`() = runTest(dispatcher) {
        repository.onMovies = { page -> delay(1_000); DataResult.Success(MoviePage(listOf(testMovie(page)), page, 5)) }
        val vm = viewModel()
        runCurrent()
        repeat(5) { vm.loadMore() }
        advanceUntilIdle()
        assertEquals(listOf(1), repository.requestedPages)
    }

    @Test
    fun `iki sayfada da gelen film listede bir kez gorunur`() = runTest(dispatcher) {
        repository.onMovies = { page -> DataResult.Success(MoviePage(listOf(testMovie(1), testMovie(page + 1)), page, 3)) }
        val vm = viewModel()
        advanceUntilIdle()
        vm.loadMore()
        advanceUntilIdle()
        assertEquals(listOf(1, 2, 3), vm.uiState.value.movies.map { it.id })
    }

    @Test
    fun `hata gelince eldeki filmler kalir ve ayni sayfa yeniden denenir`() = runTest(dispatcher) {
        repository.onMovies = { page -> DataResult.Success(MoviePage(listOf(testMovie(page)), page, 3)) }
        val vm = viewModel()
        advanceUntilIdle()
        repository.onMovies = { DataResult.Failure(DataError.NO_CONNECTION) }
        vm.loadMore()
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.movies.size)
        assertEquals(DataError.NO_CONNECTION, vm.uiState.value.error)

        repository.onMovies = { page -> DataResult.Success(MoviePage(listOf(testMovie(page)), page, 3)) }
        vm.loadMore()
        advanceUntilIdle()
        assertEquals(listOf(1, 2, 2), repository.requestedPages)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `yil dilimleri bosluk birakmaz ve cakismaz`() {
        val ranges = yearOptions(2026).map { option -> option.value.split("-").map(String::toInt) }
        assertEquals(2026, ranges.first().last())
        assertEquals(1920, ranges.last().first())
        ranges.zipWithNext { newer, older -> assertEquals(newer.first() - 1, older.last()) }
    }

    @Test
    fun `dil adlari turkce`() {
        assertEquals("Türkçe", languageOptions().first { it.value == "tr" }.label)
        assertEquals("Japonca", languageOptions().first { it.value == "ja" }.label)
    }

    @Test
    fun `suzgecler dogru parametreye cevrilir`() {
        fun params(kind: BrowseKind, value: String = "") = BrowseFilter(kind, value).toQueryParams(today)

        assertEquals("27", params(BrowseKind.GENRE, "27")["with_genres"])
        assertEquals("ko", params(BrowseKind.LANGUAGE, "ko")["with_original_language"])
        assertEquals("TR", params(BrowseKind.PROVIDER, "8")["watch_region"])
        assertEquals("1990-01-01", params(BrowseKind.YEARS, "1990-1999")["primary_release_date.gte"])
        assertEquals("1999-12-31", params(BrowseKind.YEARS, "1990-1999")["primary_release_date.lte"])
        assertEquals("2026-11-25", params(BrowseKind.UPCOMING)["release_date.gte"])
        assertEquals("2026-11-24", params(BrowseKind.NOW_PLAYING)["release_date.lte"])
        assertEquals("vote_average.desc", params(BrowseKind.TOP_RATED)["sort_by"])
    }
}
