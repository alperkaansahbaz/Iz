package com.bil403.iz.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.bil403.iz.R
import com.bil403.iz.ui.common.PlaceholderScreen
import com.bil403.iz.ui.detail.DetailScreen
import com.bil403.iz.ui.diary.DiaryEditorScreen
import com.bil403.iz.ui.diary.DiaryScreen
import com.bil403.iz.ui.discover.DiscoverScreen
import com.bil403.iz.ui.search.SearchScreen

/**
 * Uygulamanın "haritası": hangi rota hangi ekranı çizer.
 * Ekranlar NavController'ı tanımaz: "şu filme dokunuldu" der, nereye gidileceğine harita karar verir.
 */
@Composable
fun IzNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = DiscoverRoute,
        modifier = modifier,
    ) {
        composable<DiscoverRoute> {
            DiscoverScreen(onMovieClick = { movieId -> navController.navigate(DetailRoute(movieId)) })
        }
        composable<SearchRoute> {
            SearchScreen(onMovieClick = { movieId -> navController.navigate(DetailRoute(movieId)) })
        }
        composable<DiaryRoute> {
            DiaryScreen(
                onEntryClick = { entry -> navController.navigate(DiaryEditorRoute(entry.movie.id, entry.id)) },
                onAddClick = { navController.navigateToTab(TopLevelDestination.SEARCH) },
            )
        }
        composable<ProfileRoute> {
            PlaceholderScreen(stringResource(R.string.tab_profile), stringResource(R.string.placeholder_profile), step = 6)
        }
        composable<DetailRoute> {
            // Film kimliğini DetailViewModel'in Factory'si, SavedStateHandle.toRoute() ile okur.
            DetailScreen(
                onBack = { navController.popBackStack() },
                onAddToDiary = { movieId -> navController.navigate(DiaryEditorRoute(movieId)) },
            )
        }
        composable<DiaryEditorRoute> {
            DiaryEditorScreen(
                onClose = { navController.popBackStack() },
                onAdded = {
                    // Önce düzenleyiciyi kapat: Keşfet'e dönünce film detayı açık kalsın, form değil.
                    navController.popBackStack()
                    navController.navigateToTab(TopLevelDestination.DIARY)
                },
            )
        }
    }
}

/** Sekmeler arası geçiş kuralı tek yerde: hem alt menü hem ekran içi geçişler bunu kullanır. */
fun NavController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        // Geri yığını şişmesin: başlangıç ekranına kadar temizle, ama sekmelerin durumunu sakla.
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true   // Aynı sekmeye tekrar basınca kopyası açılmasın
        restoreState = true      // Sekmeye geri dönünce kaldığı yerden devam etsin
    }
}
