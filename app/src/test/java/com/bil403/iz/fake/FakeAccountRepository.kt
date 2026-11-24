package com.bil403.iz.fake

import com.bil403.iz.domain.AccountForm
import com.bil403.iz.domain.model.AccountResult
import com.bil403.iz.domain.model.User
import com.bil403.iz.domain.repository.AccountRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAccountRepository(user: User? = User(1, "deneme", "Deneme", isGuest = false)) : AccountRepository {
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
}
