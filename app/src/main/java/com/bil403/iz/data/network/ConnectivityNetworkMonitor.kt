package com.bil403.iz.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import com.bil403.iz.domain.repository.NetworkMonitor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Ağ durumu dedektörü (Hafta 5: ConnectivityManager).
 * Android bu bilgiyi "geri çağırma" (callback) ile verir; callbackFlow onu bir Flow'a çevirir.
 */
@Singleton
class ConnectivityNetworkMonitor @Inject constructor(
    @ApplicationContext context: Context,
) : NetworkMonitor {

    private val manager = context.getSystemService(ConnectivityManager::class.java)

    override val isOnline: Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }

            override fun onLost(network: Network) {
                trySend(false)
            }
        }
        // İlk değer: hiç ağ yoksa callback hiç çağrılmaz, bu yüzden mevcut durumu elle gönderiyoruz.
        trySend(manager.activeNetwork != null)
        manager.registerDefaultNetworkCallback(callback)

        // Dinleyen kalmayınca kayıt silinir. Silinmezse bellek sızıntısı olur (Hafta 3).
        awaitClose { manager.unregisterNetworkCallback(callback) }
    }
        .distinctUntilChanged()
        .conflate()     // Hızlı gidip gelmelerde sadece en son durum önemli (Hafta 4: Backpressure)
}
