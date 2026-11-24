package com.bil403.iz.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.bil403.iz.R
import com.bil403.iz.ui.common.PlaceholderScreen

/** Örnek film: Dune: Çöl Gezegeni Bölüm İki'nin TMDB kimliği. Adım 2'de silinecek. */
private const val SAMPLE_MOVIE_ID = 693134

/**
 * Uygulamanın "haritası": hangi rota hangi ekranı çizer.
 * Şimdilik her sekme bir yer tutucu. Her adımda bir satır gerçek ekranla değişecek.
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
            PlaceholderScreen(
                title = stringResource(R.string.tab_discover),
                description = stringResource(R.string.placeholder_discover),
                step = 2,
                actionLabel = stringResource(R.string.placeholder_try_detail),
                onAction = { navController.navigate(DetailRoute(movieId = SAMPLE_MOVIE_ID)) },
            )
        }
        composable<SearchRoute> {
            PlaceholderScreen(stringResource(R.string.tab_search), stringResource(R.string.placeholder_search), step = 4)
        }
        composable<DiaryRoute> {
            PlaceholderScreen(stringResource(R.string.tab_diary), stringResource(R.string.placeholder_diary), step = 5)
        }
        composable<ProfileRoute> {
            PlaceholderScreen(stringResource(R.string.tab_profile), stringResource(R.string.placeholder_profile), step = 6)
        }
        composable<DetailRoute> { backStackEntry ->
            // toRoute(): Gelen argümanlar tipli DetailRoute nesnesine geri dönüştürülür.
            val route = backStackEntry.toRoute<DetailRoute>()
            PlaceholderScreen(
                title = "Detay",
                description = stringResource(R.string.placeholder_detail, route.movieId),
                step = 3,
            )
        }
    }
}
