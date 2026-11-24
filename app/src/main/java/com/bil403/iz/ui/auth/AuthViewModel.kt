package com.bil403.iz.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bil403.iz.IzApplication
import com.bil403.iz.domain.AccountForm
import com.bil403.iz.domain.FieldError
import com.bil403.iz.domain.model.AccountResult
import com.bil403.iz.domain.repository.AccountRepository
import com.bil403.iz.domain.validateRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode { LOGIN, REGISTER }

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val fieldErrors: Set<FieldError> = emptySet(),
    val formError: AccountResult? = null,
    val isBusy: Boolean = false,
    /** Hesapsız tutulmuş kayıt varsa "bu hesaba aktar" seçeneği görünür. */
    val canClaimGuest: Boolean = false,
    val claimGuest: Boolean = true,
    val isDone: Boolean = false,
)

/**
 * Giriş ve kayıt. Şifreler bu sınıfta DURUM olarak tutulmaz, yalnızca [submit] anında geçer.
 * [isUpgrade]: misafir kendi hesabını açıyor; kayıtları her zaman yeni hesaba geçer.
 */
class AuthViewModel(
    private val accounts: AccountRepository,
    private val isUpgrade: Boolean,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        reset()
    }

    /** Ekran her açıldığında temiz başlar: önceki oturumdan kalan hata görünmesin. */
    fun reset() {
        _uiState.value = AuthUiState(mode = if (isUpgrade) AuthMode.REGISTER else AuthMode.LOGIN)
        viewModelScope.launch {
            val hasData = !isUpgrade && accounts.guestHasData()
            _uiState.update { it.copy(canClaimGuest = hasData) }
        }
    }

    fun onModeChange(mode: AuthMode) =
        _uiState.update { it.copy(mode = mode, fieldErrors = emptySet(), formError = null) }

    fun onClaimChange(claim: Boolean) = _uiState.update { it.copy(claimGuest = claim) }

    fun submit(form: AccountForm) {
        val state = _uiState.value
        if (state.isBusy) return

        val errors = if (state.mode == AuthMode.REGISTER) validateRegistration(form) else emptySet()
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors, formError = null) }
            return
        }
        _uiState.update { it.copy(isBusy = true, fieldErrors = emptySet(), formError = null) }

        viewModelScope.launch {
            val result = when (state.mode) {
                AuthMode.LOGIN -> accounts.login(form.username, form.password)
                AuthMode.REGISTER ->
                    accounts.register(form, claimGuest = isUpgrade || (state.canClaimGuest && state.claimGuest))
            }
            _uiState.update {
                it.copy(
                    isBusy = false,
                    formError = result.takeIf { r -> r != AccountResult.SUCCESS },
                    isDone = result == AccountResult.SUCCESS,
                )
            }
        }
    }

    fun continueAsGuest() {
        if (_uiState.value.isBusy) return
        viewModelScope.launch { accounts.continueAsGuest() }
    }

    companion object {
        fun factory(isUpgrade: Boolean): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as IzApplication
                AuthViewModel(app.container.accountRepository, isUpgrade)
            }
        }
    }
}
