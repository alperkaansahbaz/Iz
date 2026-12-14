package com.bil403.iz.ui

import com.bil403.iz.domain.FieldError
import com.bil403.iz.domain.model.User
import com.bil403.iz.domain.repository.ThemePreference
import com.bil403.iz.fake.FakeAccountRepository
import com.bil403.iz.fake.FakeCacheRepository
import com.bil403.iz.fake.FakeSearchHistoryRepository
import com.bil403.iz.fake.FakeSettingsRepository
import com.bil403.iz.ui.settings.SettingsDialog
import com.bil403.iz.ui.settings.SettingsMessage
import com.bil403.iz.ui.settings.SettingsViewModel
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val settings = FakeSettingsRepository()
    private val cache = FakeCacheRepository()
    private val history = FakeSearchHistoryRepository()

    /** Channel'dan gelen bildirimler: ekranın göreceği sırayla birikir. */
    private val messages = mutableListOf<SettingsMessage>()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.start(accounts: FakeAccountRepository = FakeAccountRepository()) =
        SettingsViewModel(accounts, settings, cache, history).also { vm ->
            backgroundScope.launch(dispatcher) { vm.uiState.collect {} }
            backgroundScope.launch(dispatcher) { vm.messages.collect { messages += it } }
        }

    @Test
    fun `tema secimi kaydedilir ve ekrana yansir`() = runTest(dispatcher) {
        val vm = start()
        vm.onThemeChange(ThemePreference.DARK)
        assertEquals(ThemePreference.DARK, settings.theme.value)
        assertEquals(ThemePreference.DARK, vm.uiState.value.theme)
    }

    @Test
    fun `bos ad kaydedilmez, gecerli ad kaydedilip pencere kapanir`() = runTest(dispatcher) {
        val vm = start()
        vm.openDialog(SettingsDialog.NAME)
        vm.saveName("   ")
        assertEquals(setOf(FieldError.NAME_INVALID), vm.uiState.value.fieldErrors)
        assertEquals(SettingsDialog.NAME, vm.uiState.value.dialog)

        vm.saveName(" Yeni ad ")
        assertEquals("Yeni ad", vm.uiState.value.user?.displayName)
        assertNull(vm.uiState.value.dialog)
        assertEquals(listOf(SettingsMessage.NAME_SAVED), messages)
    }

    @Test
    fun `mevcut sifre yanlissa degismez, dogruysa degisir`() = runTest(dispatcher) {
        val vm = start()
        vm.openDialog(SettingsDialog.PASSWORD)
        vm.changePassword("yanlis", "yeni-sifre", "yeni-sifre")
        assertTrue(vm.uiState.value.wrongPassword)
        assertNotNull(vm.uiState.value.dialog)

        vm.changePassword("gizli-sifre", "yeni-sifre", "yeni-sifre")
        assertEquals(listOf(SettingsMessage.PASSWORD_CHANGED), messages)
    }

    @Test
    fun `yeni sifre kurala uymazsa depoya gidilmez`() = runTest(dispatcher) {
        val vm = start()
        vm.changePassword("gizli-sifre", "kisa", "baska")
        assertEquals(setOf(FieldError.PASSWORD_SHORT, FieldError.PASSWORD_MISMATCH), vm.uiState.value.fieldErrors)
        assertTrue(messages.isEmpty())
    }

    @Test
    fun `hesap yalnizca dogru sifreyle silinir`() = runTest(dispatcher) {
        val accounts = FakeAccountRepository()
        val vm = start(accounts)
        vm.openDialog(SettingsDialog.DELETE)
        vm.deleteAccount("yanlis")
        assertNotNull(accounts.currentUser.value)
        assertTrue(vm.uiState.value.wrongPassword)

        vm.deleteAccount("gizli-sifre")
        assertNull(accounts.currentUser.value)
    }

    @Test
    fun `misafir kayitlari sifresiz silinir`() = runTest(dispatcher) {
        val accounts = FakeAccountRepository(User(9, null, "Misafir", isGuest = true))
        start(accounts).deleteAccount("")
        assertNull(accounts.currentUser.value)
    }

    @Test
    fun `onbellek temizlenince boyut yenilenir`() = runTest(dispatcher) {
        val vm = start()
        assertEquals(5_000_000L, vm.uiState.value.cacheBytes)
        vm.clearCache()
        assertEquals(0L, vm.uiState.value.cacheBytes)
        assertFalse(vm.uiState.value.isBusy)
    }

    @Test
    fun `arama gecmisi temizlenir ve bildirim bir kez gosterilir`() = runTest(dispatcher) {
        history.items.value = listOf("matrix")
        val vm = start()
        vm.clearHistory()
        assertTrue(history.items.value.isEmpty())
        // Bildirim durumda değil: tam bir kez gelir, geri alınması gerekmez.
        assertEquals(listOf(SettingsMessage.HISTORY_CLEARED), messages)
    }
}
