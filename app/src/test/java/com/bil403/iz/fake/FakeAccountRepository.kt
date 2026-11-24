package com.bil403.iz.fake

import com.bil403.iz.domain.AccountForm
import com.bil403.iz.domain.model.AccountResult
import com.bil403.iz.domain.model.User
import com.bil403.iz.domain.repository.AccountRepository
import com.bil403.iz.domain.repository.CacheRepository
import com.bil403.iz.domain.repository.SettingsRepository
import com.bil403.iz.domain.repository.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeAccountRepository(
    user: User? = User(1, "deneme", "Deneme", isGuest = false),
    private val password: String = "gizli-sifre",
) : AccountRepository {
    override val currentUser = MutableStateFlow(user)

    var hasGuestData = false
    var onRegister: suspend () -> AccountResult = { AccountResult.SUCCESS }
    var onLogin: suspend () -> AccountResult = { AccountResult.SUCCESS }
    val claims = mutableListOf<Boolean>()

    override suspend fun guestHasData() = hasGuestData

    override suspend fun register(form: AccountForm, claimGuest: Boolean): AccountResult {
        claims += claimGuest
        return onRegister()
    }

    override suspend fun login(username: String, password: String) = onLogin()

    override suspend fun continueAsGuest() {
        currentUser.value = User(9, null, "Misafir", isGuest = true)
    }

    override suspend fun logout() {
        currentUser.value = null
    }

    override suspend fun updateName(name: String) = currentUser.update { it?.copy(displayName = name.trim()) }

    override suspend fun changePassword(current: String, new: String) =
        if (current == password) AccountResult.SUCCESS else AccountResult.INVALID_CREDENTIALS

    override suspend fun deleteAccount(password: String): AccountResult {
        val isGuest = currentUser.value?.isGuest == true
        if (!isGuest && password != this.password) return AccountResult.INVALID_CREDENTIALS
        currentUser.value = null
        return AccountResult.SUCCESS
    }
}

class FakeSettingsRepository : SettingsRepository {
    override val theme = MutableStateFlow(ThemePreference.SYSTEM)

    override suspend fun setTheme(theme: ThemePreference) {
        this.theme.value = theme
    }
}

class FakeCacheRepository(var bytes: Long = 5_000_000) : CacheRepository {
    override suspend fun sizeBytes() = bytes

    override suspend fun clear() {
        bytes = 0
    }
}
