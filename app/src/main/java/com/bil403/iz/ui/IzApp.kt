package com.bil403.iz.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bil403.iz.ui.auth.AuthScreen
import com.bil403.iz.ui.components.OfflineBanner
import com.bil403.iz.ui.navigation.IzBottomBar
import com.bil403.iz.ui.navigation.IzNavHost
import com.bil403.iz.ui.navigation.TopLevelDestination
import com.bil403.iz.ui.navigation.navigateToTab

/** Kök: oturum durumuna göre giriş ekranı ya da uygulamanın kendisi (UI = f(State)). */
@Composable
fun IzApp(appViewModel: AppViewModel = viewModel(factory = AppViewModel.Factory)) {
    val session by appViewModel.session.collectAsStateWithLifecycle()
    val isOffline by appViewModel.isOffline.collectAsStateWithLifecycle()

    when (val current = session) {
        SessionState.Loading ->
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {}
        SessionState.LoggedOut -> AuthScreen()
        // key: kullanıcı değişince gezinme geçmişi ve ekran durumları sıfırdan kurulur,
        // önceki hesabın açık bıraktığı ekran yeni hesaba kalmaz.
        is SessionState.LoggedIn -> key(current.userId) { MainScreen(isOffline) }
    }
}

/**
 * Alt menü + o an açık olan ekran. STATEFUL kapsayıcıdır: gezinme durumunu (NavController) tutar
 * ve alt menü gibi stateless bileşenlere parametre olarak dağıtır (State Hoisting).
 */
@Composable
private fun MainScreen(isOffline: Boolean) {
    // remember: Recomposition'larda NavController yeniden yaratılmaz (Hafta 2: remember).
    val navController = rememberNavController()

    // Geri yığınının en üstü bir State: değiştiğinde (ekran değişince) burası yeniden çizilir.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // Şu an hangi sekmedeyiz? Detay ekranındaysak null döner ve alt menü gizlenir.
    val selectedTab = TopLevelDestination.entries.firstOrNull { tab ->
        currentDestination?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (selectedTab != null) {
                IzBottomBar(selected = selectedTab, onSelect = navController::navigateToTab)
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                // "Bu boşluk zaten verildi" bilgisi: yoksa klavye açılınca alt menünün boşluğu
                // imePadding ile üst üste toplanır ve arada boş bir şerit kalır.
                .consumeWindowInsets(innerPadding),
        ) {
            OfflineBanner(visible = isOffline)
            IzNavHost(navController = navController, modifier = Modifier.weight(1f))
        }
    }
}
