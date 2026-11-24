package com.bil403.iz.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.bil403.iz.R
import com.bil403.iz.ui.common.PlaceholderScreen
import com.bil403.iz.ui.detail.DetailScreen
import com.bil403.iz.ui.discover.DiscoverScreen
import com.bil403.iz.ui.search.SearchScreen

/**
 * Uygulamanın "haritası": hangi rota hangi ekranı çizer.
 * Kalan yer tutucular kendi adımlarında gerçek ekranla değişecek.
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
            // Ekran NavController'ı tanımaz: "şu filme dokunuldu" der, nereye gidileceğine harita karar verir.
            DiscoverScreen(onMovieClick = { movieId -> navController.navigate(DetailRoute(movieId)) })
        }
        composable<SearchRoute> {
            SearchScreen(onMovieClick = { movieId -> navController.navigate(DetailRoute(movieId)) })
        }
        composable<DiaryRoute> {
            PlaceholderScreen(stringResource(R.string.tab_diary), stringResource(R.string.placeholder_diary), step = 5)
        }
        composable<ProfileRoute> {
            PlaceholderScreen(stringResource(R.string.tab_profile), stringResource(R.string.placeholder_profile), step = 6)
        }
        composable<DetailRoute> {
            // Film kimliğini DetailViewModel'in Factory'si, SavedStateHandle.toRoute() ile okur.
            DetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
