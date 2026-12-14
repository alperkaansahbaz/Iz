package com.bil403.iz.ui

import com.bil403.iz.data.mapper.toEntity
import com.bil403.iz.domain.model.DiaryDraft
import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.fake.FakeDiaryRepository
import com.bil403.iz.fake.FakeMovieRepository
import com.bil403.iz.fake.testMovie
import com.bil403.iz.ui.components.formatStars
import com.bil403.iz.ui.diary.DiaryEditorViewModel
import com.bil403.iz.ui.diary.DiaryUiState
import com.bil403.iz.ui.diary.DiaryViewModel
import com.bil403.iz.domain.model.RemovedEntry
import com.bil403.iz.ui.diary.DiaryMessage
import com.bil403.iz.ui.diary.EditorEvent
import com.bil403.iz.ui.diary.EditorResult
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class DiaryViewModelsTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val diary = FakeDiaryRepository()
    private val movies = FakeMovieRepository().apply { movie.value = testMovie(1) }
    private val today = LocalDate.of(2026, 11, 24)

    private fun entry(id: Long, date: LocalDate) =
        DiaryEntry(id, testMovie(1), date, 8, "Güzel", isRewatch = false, isLiked = false)

    private fun editor(entryId: Long = 0) = DiaryEditorViewModel(1, entryId, movies, diary, today)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `kayitlar aylara gore gruplanir`() = runTest(dispatcher) {
        diary.entries.value = listOf(
            entry(3, LocalDate.of(2026, 11, 20)),
            entry(2, LocalDate.of(2026, 11, 2)),
            entry(1, LocalDate.of(2026, 10, 30)),
        )
        val vm = DiaryViewModel(diary)
        backgroundScope.launch(dispatcher) { vm.uiState.collect {} }
        val months = (vm.uiState.value as DiaryUiState.Success).months
        assertEquals(listOf(YearMonth.of(2026, 11), YearMonth.of(2026, 10)), months.map { it.month })
        assertEquals(listOf(3L, 2L), months.first().entries.map { it.id })
    }

    @Test
    fun `kayit yoksa Empty`() = runTest(dispatcher) {
        val vm = DiaryViewModel(diary)
        backgroundScope.launch(dispatcher) { vm.uiState.collect {} }
        assertEquals(DiaryUiState.Empty, vm.uiState.value)
    }

    @Test
    fun `gelecek tarih bugune cekilir`() = runTest(dispatcher) {
        val vm = editor()
        vm.onDateChange(today.plusDays(3))
        assertEquals(today, vm.uiState.value.watchedOn)
    }

    @Test
    fun `daha once izlenen filmde tekrar isareti hazir gelir`() = runTest(dispatcher) {
        assertFalse(editor().uiState.value.isRewatch)
        diary.entries.value = listOf(entry(1, today))
        assertTrue(editor().uiState.value.isRewatch)
    }

    @Test
    fun `cift dokunus tek kayit olusturur`() = runTest(dispatcher) {
        val vm = editor()
        vm.onRatingChange(9)
        vm.save("  İyiydi ")
        vm.save("  İyiydi ")
        assertEquals(1, diary.saved.size)
        assertEquals(9, diary.saved.single().ratingHalf)
        assertEquals(9, vm.uiState.value.stamped?.ratingHalf)
    }

    @Test
    fun `var olan kayit formu doldurur, kaydedince guncellenir`() = runTest(dispatcher) {
        diary.entries.value = listOf(entry(7, LocalDate.of(2026, 11, 1)))
        val vm = editor(entryId = 7)
        assertEquals("Güzel", vm.uiState.value.initialReview)
        assertEquals(LocalDate.of(2026, 11, 1), vm.uiState.value.watchedOn)
        val events = mutableListOf<EditorEvent>()
        backgroundScope.launch(dispatcher) { vm.events.collect { events += it } }
        vm.save("Yeni")
        assertEquals(7L, diary.saved.single().id)
        assertEquals(listOf<EditorEvent>(EditorEvent.Updated), events)
        assertNull(vm.uiState.value.stamped)      // Güncellemede damga yok, ekran kapanır
    }

    @Test
    fun `degisiklik yoksa soru sorulmaz, puan ya da metin degisince sorulur`() = runTest(dispatcher) {
        diary.entries.value = listOf(entry(7, LocalDate.of(2026, 11, 1)))
        val vm = editor(entryId = 7)
        assertFalse(vm.uiState.value.hasChanges("Güzel"))
        assertFalse(vm.uiState.value.hasChanges("Güzel  "))  // Sondaki boşluk değişiklik sayılmaz
        assertTrue(vm.uiState.value.hasChanges("Güzel değilmiş"))
        vm.onRatingChange(3)
        assertTrue(vm.uiState.value.hasChanges("Güzel"))
        vm.onRatingChange(8)
        assertFalse(vm.uiState.value.hasChanges("Güzel"))     // Eski puana dönünce değişiklik kalmaz
    }

    @Test
    fun `silinince ekrani kapatma olayi bir kez gelir ve kaydin kopyasini tasir`() = runTest(dispatcher) {
        diary.entries.value = listOf(entry(7, today))
        val vm = editor(entryId = 7)
        val events = mutableListOf<EditorEvent>()
        backgroundScope.launch(dispatcher) { vm.events.collect { events += it } }
        vm.delete()
        vm.delete()
        val deleted = events.single() as EditorEvent.Deleted
        assertEquals("Film 1", deleted.movieTitle)
        assertEquals(7L, deleted.removed?.draft?.id)            // "Geri al" için kopya geldi
    }

    @Test
    fun `form sonucu JSON'a cevrilip aynen geri okunur`() {
        val removed = RemovedEntry(DiaryDraft(7, 603, today, 9, "Efsane", isRewatch = true), createdAt = 100)
        val result = EditorResult.from(EditorEvent.Deleted("Matrix", removed))!!
        val back = EditorResult.decode(result.encode())
        assertEquals(result, back)
        assertEquals(removed, (back as EditorResult.Deleted).toRemovedEntry())
        assertEquals(EditorResult.Updated, EditorResult.decode(EditorResult.Updated.encode()))
        assertNull(EditorResult.from(EditorEvent.Deleted("Matrix", removed = null)))   // Geri alınacak bir şey yok
    }

    @Test
    fun `silinen kayit bildirimi gelir, geri al denince kayit geri yazilir`() = runTest(dispatcher) {
        val vm = DiaryViewModel(diary)
        val messages = mutableListOf<DiaryMessage>()
        backgroundScope.launch(dispatcher) { vm.messages.collect { messages += it } }
        val removed = RemovedEntry(DiaryDraft(7, 603, today, 9, "Efsane"), createdAt = 100)

        vm.onEditorResult(EditorResult.from(EditorEvent.Deleted("Matrix", removed))!!)
        val message = messages.single() as DiaryMessage.Deleted
        assertEquals("Matrix", message.movieTitle)

        vm.undoDelete(message.removed)
        assertEquals(listOf(removed), diary.restored)
    }

    @Test
    fun `geri yazilamazsa kullaniciya soylenir`() = runTest(dispatcher) {
        diary.restoreSucceeds = false
        val vm = DiaryViewModel(diary)
        val messages = mutableListOf<DiaryMessage>()
        backgroundScope.launch(dispatcher) { vm.messages.collect { messages += it } }
        vm.undoDelete(RemovedEntry(DiaryDraft(7, 603, today), createdAt = 100))
        assertEquals(listOf<DiaryMessage>(DiaryMessage.RestoreFailed), messages)
    }

    @Test
    fun `silme sadece var olan kayitta calisir`() = runTest(dispatcher) {
        editor().delete()
        assertTrue(diary.deleted.isEmpty())
        diary.entries.value = listOf(entry(7, today))
        editor(entryId = 7).delete()
        assertEquals(listOf(7L), diary.deleted)
    }

    @Test
    fun `bos inceleme ve gecersiz puan null olarak yazilir`() {
        val row = DiaryDraft(movieId = 1, watchedOn = today, ratingHalf = 11, review = "   ").toEntity(userId = 1, createdAt = 1)
        assertNull(row.review)
        assertNull(row.ratingHalf)
    }

    @Test
    fun `yarim yildiz metni`() {
        assertEquals(listOf("½", "1", "3½", "5"), listOf(1, 2, 7, 10).map(::formatStars))
    }
}
