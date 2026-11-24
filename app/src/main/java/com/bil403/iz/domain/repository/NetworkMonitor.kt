package com.bil403.iz.domain.repository

import kotlinx.coroutines.flow.Flow

/** Cihaz bir ağa bağlı mı? Arayüz olduğu için ViewModel testlerinde sahtesi takılabilir. */
interface NetworkMonitor {
    val isOnline: Flow<Boolean>
}
