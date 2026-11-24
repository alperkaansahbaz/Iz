package com.bil403.iz.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bil403.iz.ui.navigation.IzBottomBar
import com.bil403.iz.ui.navigation.IzNavHost
import com.bil403.iz.ui.navigation.TopLevelDestination

/**
 * Uygulamanın kök Composable'ı: alt menü + o an açık olan ekran.
 * Bu fonksiyon STATEFUL kapsayıcıdır: gezinme durumunu (NavController) o tutar
 * ve alt menü gibi stateless bileşenlere parametre olarak dağıtır (State Hoisting).
 */
@Composable
fun IzApp() {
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
                IzBottomBar(
                    selected = selectedTab,
                    onSelect = { tab ->
                        navController.navigate(tab.route) {
                            // Sekmeler arasında gidip gelirken geri yığını şişmesin:
                            // başlangıç ekranına kadar temizle, ama sekmelerin durumunu sakla.
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true   // Aynı sekmeye tekrar basınca kopyası açılmasın
                            restoreState = true      // Sekmeye geri dönünce kaldığı yerden devam etsin
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        IzNavHost(
            navController = navController,
            modifier = Modifier
                .padding(innerPadding)
                // "Bu boşluk zaten verildi" bilgisi: yoksa klavye açılınca alt menünün boşluğu
                // imePadding ile üst üste toplanır ve arada boş bir şerit kalır.
                .consumeWindowInsets(innerPadding),
        )
    }
}
