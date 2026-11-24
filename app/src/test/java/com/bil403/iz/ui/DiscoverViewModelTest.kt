package com.bil403.iz.ui

import com.bil403.iz.domain.model.DataError
import com.bil403.iz.domain.model.Genre
import com.bil403.iz.domain.model.RefreshResult
import com.bil403.iz.fake.FakeMovieRepository
import com.bil403.iz.fake.FakeNetworkMonitor
import com.bil403.iz.fake.testMovie
import com.bil403.iz.ui.discover.DiscoverUiState
import com.bil403.iz.ui.discover.DiscoverViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** Emülatör yok, internet yok: ViewModel JVM'de test ediliyor (Hafta 3: test edilebilirlik). */
@OptIn(ExperimentalCoroutinesApi::class)
class DiscoverViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakeMovieRepository()
    private val network = FakeNetworkMonitor()

    @Test
    fun `baglanti geri gelince basarisiz yenileme kendiliginden tekrarlanir`() = runTest(dispatcher) {
        network.isOnline.value = false
        repository.popular.value = listOf(testMovie(1))
        repository.onRefresh = { RefreshResult.Failure(DataError.NO_CONNECTION) }
        val vm = startViewModel()
        // Çevrimdışı bandı zaten var: aynı bilgiyi ikinci kez söyleyen uyarı gizli.
        assertNull((vm.uiState.value as DiscoverUiState.Success).refreshError)

        var refreshCount = 0
        repository.onRefresh = { refreshCount++; RefreshResult.Success }
        network.isOnline.value = true
        assertEquals(1, refreshCount)
    }

    @Test
    fun `yenileme basariliysa baglanti gidip gelince bosuna istek atilmaz`() = runTest(dispatcher) {
        var refreshCount = 0
        repository.onRefresh = { refreshCount++; RefreshResult.Success }
        startViewModel()
        network.isOnline.value = false
        network.isOnline.value = true
        assertEquals(1, refreshCount)
    }

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    /** stateIn(WhileSubscribed) dinleyen yoksa çalışmaz; testte ekranın yerine biz dinliyoruz. */
    private fun TestScope.startViewModel(): DiscoverViewModel =
        DiscoverViewModel(repository, network).also { vm ->
            backgroundScope.launch(dispatcher) { vm.uiState.collect {} }
        }

    @Test
    fun `onbellek bos ve istek suruyorsa Loading`() = runTest(dispatcher) {
        repository.onRefresh = { awaitCancellation() }
        assertEquals(DiscoverUiState.Loading, startViewModel().uiState.value)
    }

    @Test
    fun `veri yazilinca Success`() = runTest(dispatcher) {
        repository.onRefresh = {
            repository.popular.value = listOf(testMovie(1))
            RefreshResult.Success
        }
        val state = startViewModel().uiState.value as DiscoverUiState.Success
        assertEquals(listOf(1), state.popular.map { it.id })
        assertNull(state.refreshError)
    }

    @Test
    fun `onbellek bos ve ag yoksa Error`() = runTest(dispatcher) {
        repository.onRefresh = { RefreshResult.Failure(DataError.NO_CONNECTION) }
        assertEquals(DiscoverUiState.Error(DataError.NO_CONNECTION), startViewModel().uiState.value)
    }

    @Test
    fun `ag yoksa ama onbellek varsa liste gorunmeye devam eder`() = runTest(dispatcher) {
        repository.popular.value = listOf(testMovie(1))
        repository.onRefresh = { RefreshResult.Failure(DataError.NO_CONNECTION) }
        val state = startViewModel().uiState.value as DiscoverUiState.Success
        assertEquals(1, state.popular.size)
        assertEquals(DataError.NO_CONNECTION, state.refreshError)
    }

    @Test
    fun `tur secilince listeler suzulur ve tekrar secilince filtre kalkar`() = runTest(dispatcher) {
        repository.popular.value = listOf(testMovie(1, 27), testMovie(2, 18))
        repository.genres.value = listOf(Genre(27, "Korku"), Genre(18, "Dram"), Genre(99, "Belgesel"))
        val vm = startViewModel()

        vm.onGenreSelected(27)
        val filtered = vm.uiState.value as DiscoverUiState.Success
        assertEquals(listOf(1), filtered.popular.map { it.id })
        assertEquals(listOf(27, 18), filtered.genres.map { it.id })   // Karşılığı olmayan Belgesel gizli

        vm.onGenreSelected(27)
        assertEquals(2, (vm.uiState.value as DiscoverUiState.Success).popular.size)
    }

    @Test
    fun `vitrin trendin gorselli ilk filmleridir ve film iki kez gorunmez`() = runTest(dispatcher) {
        val movies = (1..8).map { testMovie(it).copy(backdropPath = "/b$it.jpg") }
        repository.trending.value = listOf(movies[0], movies[1].copy(backdropPath = null)) + movies.drop(2)
        val state = startViewModel().uiState.value as DiscoverUiState.Success
        assertEquals(listOf(1, 3, 4, 5, 6), state.featured.map { it.id })
        assertEquals(listOf(2, 7, 8), state.trending.map { it.id })
    }

    @Test
    fun `tur secilince vitrin de suzulur`() = runTest(dispatcher) {
        repository.trending.value = listOf(
            testMovie(1, 27).copy(backdropPath = "/a.jpg"),
            testMovie(2, 18).copy(backdropPath = "/b.jpg"),
        )
        repository.genres.value = listOf(Genre(27, "Korku"), Genre(18, "Dram"))
        val vm = startViewModel()
        vm.onGenreSelected(18)
        val state = vm.uiState.value as DiscoverUiState.Success
        assertEquals(listOf(2), state.featured.map { it.id })
        assertEquals(0, state.trending.size)
    }
}
