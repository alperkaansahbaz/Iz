package com.bil403.iz.ui

import com.bil403.iz.data.security.PasswordHasher
import com.bil403.iz.domain.AccountForm
import com.bil403.iz.domain.FieldError
import com.bil403.iz.domain.model.AccountResult
import com.bil403.iz.domain.normalizeUsername
import com.bil403.iz.domain.validateRegistration
import com.bil403.iz.fake.FakeAccountRepository
import com.bil403.iz.fake.FakeNetworkMonitor
import com.bil403.iz.fake.FakeSettingsRepository
import com.bil403.iz.ui.auth.AuthMode
import com.bil403.iz.ui.auth.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class AccountTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val accounts = FakeAccountRepository(user = null)
    private val hasher = PasswordHasher(iterations = 10)     // Testte hız için; gerçekte 120.000
    private val validForm = AccountForm("Deneme", "deneme_1", "gizli-sifre", "gizli-sifre")

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    // --- Şifre özeti ---

    @Test
    fun `dogru sifre kabul, yanlis sifre ret`() {
        val stored = hasher.hash("gizli-sifre")
        assertTrue(hasher.verify("gizli-sifre", stored))
        assertFalse(hasher.verify("Gizli-sifre", stored))
    }

    @Test
    fun `ayni sifrenin ozeti her seferinde farkli ve icinde sifre gecmiyor`() {
        val first = hasher.hash("gizli-sifre")
        assertNotEquals(first, hasher.hash("gizli-sifre"))
        assertFalse(first.contains("gizli"))
    }

    @Test
    fun `yineleme sayisi artirilsa da eski ozet dogrulanir`() {
        val old = PasswordHasher(iterations = 10).hash("gizli-sifre")
        assertTrue(PasswordHasher(iterations = 50).verify("gizli-sifre", old))
    }

    @Test
    fun `bozuk kayit cokmez, reddedilir`() {
        assertFalse(hasher.verify("x", ""))
        assertFalse(hasher.verify("x", "a:b"))
    }

    // --- Kurallar ---

    @Test
    fun `gecerli form hatasiz`() = assertEquals(emptySet<FieldError>(), validateRegistration(validForm))

    @Test
    fun `butun hatalar bir seferde doner`() = assertEquals(
        FieldError.entries.toSet(),
        validateRegistration(AccountForm(" ", "a", "123", "456")),
    )

    @Test
    fun `turkce harfli kullanici adi reddedilir`() =
        assertTrue(FieldError.USERNAME_INVALID in validateRegistration(AccountForm("A", "şükrü", "12345678", "12345678")))

    @Test
    fun `kullanici adi telefonun dilinden bagimsiz kucultulur`() {
        val before = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            assertEquals("irem", normalizeUsername("  IREM "))
        } finally {
            Locale.setDefault(before)
        }
    }

    @Test
    fun `formun metin hali sifreyi icermez`() = assertFalse(validForm.toString().contains("gizli"))

    // --- ViewModel ---

    @Test
    fun `hatali form depoya hic gitmez`() = runTest(dispatcher) {
        val vm = AuthViewModel(accounts, isUpgrade = false)
        vm.onModeChange(AuthMode.REGISTER)
        vm.submit(AccountForm())
        assertTrue(accounts.claims.isEmpty())
        assertTrue(vm.uiState.value.fieldErrors.isNotEmpty())
    }

    @Test
    fun `misafir kaydi yoksa aktarma istenmez, varsa secime uyulur`() = runTest(dispatcher) {
        fun register(hasData: Boolean, claim: Boolean) {
            accounts.hasGuestData = hasData
            AuthViewModel(accounts, isUpgrade = false).apply {
                onModeChange(AuthMode.REGISTER)
                onClaimChange(claim)
                submit(validForm)
            }
        }
        register(hasData = false, claim = true)
        register(hasData = true, claim = true)
        register(hasData = true, claim = false)
        assertEquals(listOf(false, true, false), accounts.claims)
    }

    @Test
    fun `misafirin hesap acmasi her zaman kayitlari aktarir`() = runTest(dispatcher) {
        AuthViewModel(accounts, isUpgrade = true).submit(validForm)
        assertEquals(listOf(true), accounts.claims)
    }

    @Test
    fun `yanlis giris hata gosterir, sonra tekrar denenebilir`() = runTest(dispatcher) {
        accounts.onLogin = { AccountResult.INVALID_CREDENTIALS }
        val vm = AuthViewModel(accounts, isUpgrade = false)
        vm.submit(validForm)
        assertEquals(AccountResult.INVALID_CREDENTIALS, vm.uiState.value.formError)
        assertFalse(vm.uiState.value.isBusy)

        accounts.onLogin = { AccountResult.SUCCESS }
        vm.submit(validForm)
        assertTrue(vm.uiState.value.isDone)
    }

    @Test
    fun `islem surerken ikinci dokunus yok sayilir`() = runTest(dispatcher) {
        accounts.onRegister = { awaitCancellation() }
        val vm = AuthViewModel(accounts, isUpgrade = true)
        vm.submit(validForm)
        vm.submit(validForm)
        assertEquals(1, accounts.claims.size)
    }

    @Test
    fun `oturum durumu hesabi izler`() = runTest(dispatcher) {
        val vm = AppViewModel(FakeNetworkMonitor(), accounts, FakeSettingsRepository())
        assertEquals(SessionState.LoggedOut, vm.session.value)
        accounts.continueAsGuest()
        assertEquals(SessionState.LoggedIn(9), vm.session.value)
        accounts.logout()
        assertEquals(SessionState.LoggedOut, vm.session.value)
    }
}
