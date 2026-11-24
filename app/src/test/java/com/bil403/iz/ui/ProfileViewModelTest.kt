package com.bil403.iz.ui

import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.fake.FakeAccountRepository
import com.bil403.iz.fake.FakeDiaryRepository
import com.bil403.iz.fake.FakeLibraryRepository
import com.bil403.iz.fake.FakeMovieRepository
import com.bil403.iz.fake.testMovie
import com.bil403.iz.ui.profile.ProfileUiState
import com.bil403.iz.ui.profile.ProfileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val diary = FakeDiaryRepository()
    private val library = FakeLibraryRepository()
    private val today = LocalDate.of(2026, 11, 24)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `gunluge kayit eklenince istatistik kendiliginden guncellenir`() = runTest(dispatcher) {
        val vm = ProfileViewModel(diary, library, FakeMovieRepository(), FakeAccountRepository(), null, { today }, dispatcher)
        assertFalse(vm.isDemoAvailable)     // Yayın derlemesindeki durum: demo deposu yok
        backgroundScope.launch(dispatcher) { vm.uiState.collect {} }
        assertEquals(0, (vm.uiState.value as ProfileUiState.Success).stats.totalWatches)

        diary.entries.value = listOf(DiaryEntry(1, testMovie(1), today, 8, null, isRewatch = false, isLiked = false))
        library.liked.value = listOf(testMovie(1))

        val state = vm.uiState.value as ProfileUiState.Success
        assertEquals(1, state.stats.totalWatches)
        assertEquals(1, state.liked.size)
    }
}
