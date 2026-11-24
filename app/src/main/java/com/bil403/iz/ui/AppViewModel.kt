package com.bil403.iz.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bil403.iz.IzApplication
import com.bil403.iz.domain.repository.AccountRepository
import com.bil403.iz.domain.repository.NetworkMonitor
import com.bil403.iz.domain.repository.SettingsRepository
import com.bil403.iz.domain.repository.ThemePreference
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Uygulama hangi kapıdan açılacak? Loading ayrı durum: giriş ekranı bir an görünüp kaybolmasın. */
sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val userId: Long) : SessionState
}

/** Tek bir ekrana değil uygulamanın tamamına ait durumlar. */
class AppViewModel(
    networkMonitor: NetworkMonitor,
    accountRepository: AccountRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val isOffline: StateFlow<Boolean> = networkMonitor.isOnline
        .map { online -> !online }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    val session: StateFlow<SessionState> = accountRepository.currentUser
        .map { user -> if (user == null) SessionState.LoggedOut else SessionState.LoggedIn(user.id) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Loading)

    /** null = tercih henüz diskten okunmadı. O an ekran çizilmez ki yanlış tema bir an görünmesin. */
    val theme: StateFlow<ThemePreference?> = settingsRepository.theme
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as IzApplication).container
                AppViewModel(
                    networkMonitor = container.networkMonitor,
                    accountRepository = container.accountRepository,
                    settingsRepository = container.settingsRepository,
                )
            }
        }
    }
}
