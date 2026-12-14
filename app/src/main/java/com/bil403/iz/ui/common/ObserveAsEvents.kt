package com.bil403.iz.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Tek seferlik olayları (bildirim göster, ekranı kapat) dinler (Hafta 7: Channel ile olaylar).
 *
 * Durum (StateFlow) ile olay farkı: durum "şu an ne görünüyor"dur, ekran dönünce yeniden çizilir.
 * Olay "bir kez olan şey"dir; durumda tutulsaydı ekran dönünce bildirim ikinci kez çıkardı.
 *
 * - repeatOnLifecycle(STARTED): uygulama arka plandayken toplamaz. Bu sırada gelen olay
 *   Channel'ın tamponunda bekler, ekran görünür olunca teslim edilir; kaybolmaz.
 * - Dispatchers.Main.immediate: olay gelir gelmez aynı karede işlenir. Arada bir kare kayması
 *   olsaydı, o anda yapılandırma değişirse olay iki toplayıcının arasında kaybolabilirdi.
 * - rememberUpdatedState: her yeniden çizimde gelen en güncel [onEvent] çağrılır, ama dinleme
 *   bu yüzden baştan başlatılmaz.
 */
@Composable
fun <T> ObserveAsEvents(events: Flow<T>, onEvent: (T) -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(events, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.Main.immediate) {
                events.collect { currentOnEvent(it) }
            }
        }
    }
}
