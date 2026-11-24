package com.bil403.iz.ui

import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.DataResult
import com.bil403.iz.fake.FakeMovieRepository
import com.bil403.iz.fake.FakeSearchHistoryRepository
import com.bil403.iz.fake.testMovie
import com.bil403.iz.ui.search.SearchUiState
import com.bil403.iz.ui.search.SearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

/** Sanal saat: advanceTimeBy(400) gerçekte beklemez, testler milisaniyelerde biter. */
@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeMovieRepository()
    private val history = FakeSearchHistoryRepository()

    @Test
    fun `yazmak gecmise eklemez, onaylamak ekler`() = runTest(dispatcher) {
        val vm = startViewModel()
        vm.onQueryChange("matrix")
        wait(1_000)
        assertEquals(emptyList<String>(), history.items.value)

        vm.saveToHistory("matrix")
        vm.saveToHistory("m")           // Tek harf aranmaz, geçmişe de girmez
        wait(1)
        assertEquals(listOf("matrix"), history.items.value)
    }

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.startViewModel(): SearchViewModel =
        SearchViewModel(repository, history).also { vm ->
            backgroundScope.launch { vm.uiState.collect {} }
            runCurrent()
        }

    private fun TestScope.wait(ms: Long) {
        advanceTimeBy(ms)
        runCurrent()
    }

    @Test
    fun `hizli yazarken sadece son metin icin istek atilir`() = runTest(dispatcher) {
        val vm = startViewModel()
        listOf("du", "dun", "dune").forEach { text ->
            vm.onQueryChange(text)
            wait(100)
        }
        wait(400)
        assertEquals(listOf("dune"), repository.searchedQueries)
    }

    @Test
    fun `tek harf ve bosluk arama baslatmaz`() = runTest(dispatcher) {
        val vm = startViewModel()
        vm.onQueryChange("d")
        wait(1_000)
        vm.onQueryChange("   ")
        wait(1_000)
        assertEquals(emptyList<String>(), repository.searchedQueries)
        assertEquals(SearchUiState.Idle, vm.uiState.value)
    }

    @Test
    fun `gec gelen eski yanit yeni sonucun uzerine yazmaz`() = runTest(dispatcher) {
        repository.onSearch = { query ->
            if (query == "eski") delay(5_000)
            DataResult.Success(listOf(testMovie(if (query == "eski") 1 else 2)))
        }
        val vm = startViewModel()
        vm.onQueryChange("eski")
        wait(500)
        vm.onQueryChange("yeni")
        wait(10_000)
        assertEquals(listOf(2), (vm.uiState.value as SearchUiState.Success).movies.map { it.id })
    }

    @Test
    fun `sonuc yoksa Empty, metin silinince Idle`() = runTest(dispatcher) {
        val vm = startViewModel()
        vm.onQueryChange("qqqq")
        wait(500)
        assertEquals(SearchUiState.Empty("qqqq"), vm.uiState.value)
        vm.onQueryChange("")
        wait(1)
        assertEquals(SearchUiState.Idle, vm.uiState.value)
    }

    @Test
    fun `hata sonrasi tekrar dene ayni metni yeniden arar`() = runTest(dispatcher) {
        repository.onSearch = { DataResult.Failure(DataError.NO_CONNECTION) }
        val vm = startViewModel()
        vm.onQueryChange("dune")
        wait(500)
        assertEquals(SearchUiState.Error(DataError.NO_CONNECTION), vm.uiState.value)

        repository.onSearch = { DataResult.Success(listOf(testMovie(1))) }
        vm.retry()
        wait(1)
        assertEquals(1, (vm.uiState.value as SearchUiState.Success).movies.size)
        assertEquals(listOf("dune", "dune"), repository.searchedQueries)
    }
}
