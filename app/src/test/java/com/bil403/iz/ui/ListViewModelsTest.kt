package com.bil403.iz.ui

import com.bil403.iz.domain.model.MovieList
import com.bil403.iz.domain.model.isValidListName
import com.bil403.iz.fake.FakeDiaryRepository
import com.bil403.iz.fake.FakeLibraryRepository
import com.bil403.iz.fake.FakeListRepository
import com.bil403.iz.fake.FakeMovieRepository
import com.bil403.iz.fake.testMovie
import com.bil403.iz.ui.detail.DetailViewModel
import com.bil403.iz.ui.lists.ListDetailUiState
import com.bil403.iz.ui.lists.ListDetailViewModel
import com.bil403.iz.ui.lists.ListsViewModel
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
class ListViewModelsTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakeListRepository(
        MovieList(1, "Korku", listOf(testMovie(10), testMovie(11), testMovie(12))),
        MovieList(2, "Dram", emptyList()),
    )

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.startDetail(listId: Long) = ListDetailViewModel(listId, repository).also { vm ->
        backgroundScope.launch(dispatcher) { vm.uiState.collect {} }
    }

    private fun ListDetailViewModel.ids() =
        (uiState.value as ListDetailUiState.Success).list.movies.map { it.id }

    @Test
    fun `liste adi kurallari`() {
        assertTrue(isValidListName("En iyi korku filmlerim"))
        assertFalse(isValidListName("   "))
        assertFalse(isValidListName("a".repeat(41)))
    }

    @Test
    fun `gecersiz adla liste acilmaz`() = runTest(dispatcher) {
        val vm = ListsViewModel(repository)
        vm.create("  ")
        assertEquals(2, repository.lists.value.size)
        vm.create("Bilim kurgu")
        assertEquals("Bilim kurgu", repository.lists.value.last().name)
    }

    @Test
    fun `film asagi tasininca yeni sira ekrana gelir`() = runTest(dispatcher) {
        val vm = startDetail(1)
        vm.move(10, up = false)
        assertEquals(listOf(11, 10, 12), vm.ids())
        vm.remove(10)
        assertEquals(listOf(11, 12), vm.ids())
    }

    @Test
    fun `liste silinince ekran kapanma durumuna gecer`() = runTest(dispatcher) {
        val vm = startDetail(2)
        vm.delete()
        assertEquals(ListDetailUiState.Gone, vm.uiState.value)
    }

    @Test
    fun `detayda filmin hangi listelerde oldugu gorunur ve degistirilebilir`() = runTest(dispatcher) {
        val vm = DetailViewModel(10, FakeMovieRepository(), FakeLibraryRepository(), FakeDiaryRepository(), repository)
        backgroundScope.launch(dispatcher) { vm.listChoices.collect {} }
        assertEquals(listOf(true, false), vm.listChoices.value.map { it.containsMovie })

        vm.onListToggle(2)
        assertEquals(listOf(true, true), vm.listChoices.value.map { it.containsMovie })

        vm.onListCreate("Yeni")
        assertEquals(listOf(10), repository.lists.value.last().movies.map { it.id })
    }
}
