package com.bil403.iz.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bil403.iz.domain.FieldError
import com.bil403.iz.domain.model.AccountResult
import com.bil403.iz.domain.model.User
import com.bil403.iz.domain.repository.AccountRepository
import com.bil403.iz.domain.repository.CacheRepository
import com.bil403.iz.domain.repository.SearchHistoryRepository
import com.bil403.iz.domain.repository.SettingsRepository
import com.bil403.iz.domain.repository.ThemePreference
import com.bil403.iz.domain.validateName
import com.bil403.iz.domain.validateNewPassword
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SettingsDialog { NAME, PASSWORD, DELETE }

/** Tek seferlik bildirimler: durumda değil Channel'da taşınır (Hafta 7). */
enum class SettingsMessage { NAME_SAVED, PASSWORD_CHANGED, CACHE_CLEARED, HISTORY_CLEARED }

data class SettingsUiState(
    val user: User? = null,
    val theme: ThemePreference = ThemePreference.SYSTEM,
    val cacheBytes: Long? = null,
    val dialog: SettingsDialog? = null,
    val fieldErrors: Set<FieldError> = emptySet(),
    val wrongPassword: Boolean = false,
    val isBusy: Boolean = false,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val accounts: AccountRepository,
    private val settings: SettingsRepository,
    private val cache: CacheRepository,
    private val history: SearchHistoryRepository,
) : ViewModel() {

    /** Ekranın kendi geçici durumu. Kullanıcı ve tema ise depolardan akar. */
    private val local = MutableStateFlow(SettingsUiState())

    val uiState: StateFlow<SettingsUiState> =
        combine(accounts.currentUser, settings.theme, local) { user, theme, state ->
            state.copy(user = user, theme = theme)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    /**
     * Channel: her bildirim tam bir kez, tek alıcıya teslim edilir. BUFFERED: ekran o an
     * dinlemiyorsa (arka planda) bildirim kaybolmaz, tamponda bekler.
     * Dışarıya yalnızca okunabilir Flow açılır; bildirimi yalnızca ViewModel gönderebilir.
     */
    private val _messages = Channel<SettingsMessage>(Channel.BUFFERED)
    val messages: Flow<SettingsMessage> = _messages.receiveAsFlow()

    init {
        refreshCacheSize()
    }

    fun onThemeChange(theme: ThemePreference) {
        viewModelScope.launch { settings.setTheme(theme) }
    }

    fun openDialog(dialog: SettingsDialog) =
        local.update { it.copy(dialog = dialog, fieldErrors = emptySet(), wrongPassword = false) }

    fun closeDialog() {
        if (!local.value.isBusy) local.update { it.copy(dialog = null) }
    }

    fun saveName(name: String) {
        val errors = validateName(name)
        if (errors.isNotEmpty()) {
            local.update { it.copy(fieldErrors = errors) }
            return
        }
        runAction {
            accounts.updateName(name)
            finish(SettingsMessage.NAME_SAVED)
        }
    }

    fun changePassword(current: String, new: String, repeat: String) {
        val errors = validateNewPassword(new, repeat)
        if (errors.isNotEmpty()) {
            local.update { it.copy(fieldErrors = errors, wrongPassword = false) }
            return
        }
        runAction {
            when (accounts.changePassword(current, new)) {
                AccountResult.SUCCESS -> finish(SettingsMessage.PASSWORD_CHANGED)
                else -> local.update { it.copy(fieldErrors = emptySet(), wrongPassword = true) }
            }
        }
    }

    /** Başarılıysa oturum satırı da silinir; AppViewModel bunu görüp giriş ekranını açar. */
    fun deleteAccount(password: String) = runAction {
        when (accounts.deleteAccount(password)) {
            AccountResult.SUCCESS -> finish(message = null)
            else -> local.update { it.copy(wrongPassword = true) }
        }
    }

    fun logout() = runAction { accounts.logout() }

    fun clearCache() = runAction {
        cache.clear()
        finish(SettingsMessage.CACHE_CLEARED)
        refreshCacheSize()
    }

    fun clearHistory() = runAction {
        history.clear()
        finish(SettingsMessage.HISTORY_CLEARED)
    }

    private fun refreshCacheSize() {
        viewModelScope.launch {
            val size = cache.sizeBytes()
            local.update { it.copy(cacheBytes = size) }
        }
    }

    private suspend fun finish(message: SettingsMessage?) {
        local.update { it.copy(dialog = null) }
        message?.let { _messages.send(it) }
    }

    /** Ortak kalıp: iş sürerken ikinci dokunuş yok sayılır, iş bitince düğmeler yeniden açılır. */
    private fun runAction(action: suspend () -> Unit) {
        if (local.value.isBusy) return
        local.update { it.copy(isBusy = true) }
        viewModelScope.launch {
            try {
                action()
            } finally {
                local.update { it.copy(isBusy = false) }
            }
        }
    }
}
