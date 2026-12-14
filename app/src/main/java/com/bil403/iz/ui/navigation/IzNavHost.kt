package com.bil403.iz.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import com.bil403.iz.domain.model.BrowseKind
import com.bil403.iz.ui.auth.AuthScreen
import com.bil403.iz.ui.browse.BrowseListScreen
import com.bil403.iz.ui.browse.BrowsePickerScreen
import com.bil403.iz.ui.browse.titleRes
import com.bil403.iz.ui.detail.DetailScreen
import com.bil403.iz.ui.diary.DiaryEditorScreen
import com.bil403.iz.ui.diary.DiaryScreen
import com.bil403.iz.ui.diary.EditorResult
import com.bil403.iz.ui.discover.DiscoverScreen
import com.bil403.iz.ui.lists.ListDetailScreen
import com.bil403.iz.ui.profile.ProfileScreen
import com.bil403.iz.ui.search.SearchScreen
import com.bil403.iz.ui.settings.SettingsScreen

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
        enterTransition = { izEnter() },
        exitTransition = { izExit() },
        popEnterTransition = { izPopEnter() },
        popExitTransition = { izPopExit() },
    ) {
        composable<DiscoverRoute> {
            DiscoverScreen(onMovieClick = { movieId -> navController.navigate(DetailRoute(movieId)) })
        }
        composable<SearchRoute> {
            val resources = LocalResources.current
            SearchScreen(
                onMovieClick = { movieId -> navController.navigate(DetailRoute(movieId)) },
                onBrowse = { kind ->
                    if (kind.needsOption) navController.navigate(BrowsePickerRoute(kind.name))
                    else navController.navigate(BrowseListRoute(kind.name, "", resources.getString(kind.titleRes())))
                },
            )
        }
        composable<BrowsePickerRoute> { entry ->
            val kind = BrowseKind.valueOf(entry.toRoute<BrowsePickerRoute>().kind)
            BrowsePickerScreen(
                kind = kind,
                onBack = { navController.popBackStack() },
                onOptionClick = { option ->
                    navController.navigate(BrowseListRoute(kind.name, option.value, option.label))
                },
            )
        }
        composable<BrowseListRoute> { entry ->
            BrowseListScreen(
                title = entry.toRoute<BrowseListRoute>().title,
                onBack = { navController.popBackStack() },
                onMovieClick = { movieId -> navController.navigate(DetailRoute(movieId)) },
            )
        }
        composable<DiaryRoute> { backStackEntry ->
            // Hafta 7: Formun bu ekrana bıraktığı sonuç. getStateFlow: değer gelince ekran haberdar olur.
            val handle = backStackEntry.savedStateHandle
            val editorResult by handle.getStateFlow<String?>(EditorResult.KEY, null).collectAsStateWithLifecycle()
            DiaryScreen(
                editorResult = editorResult,
                // Okununca silinir: sekmeler arasında gidip gelince bildirim tekrar çıkmaz.
                onEditorResultHandled = { handle.remove<String>(EditorResult.KEY) },
                onEntryClick = { entry -> navController.navigate(DiaryEditorRoute(entry.movie.id, entry.id)) },
                onAddClick = { navController.navigateToTab(TopLevelDestination.SEARCH) },
            )
        }
        composable<ProfileRoute> {
            ProfileScreen(
                onMovieClick = { movieId -> navController.navigate(DetailRoute(movieId)) },
                onUpgradeClick = { navController.navigate(UpgradeAccountRoute) },
                onSettingsClick = { navController.navigate(SettingsRoute) },
                onListClick = { listId -> navController.navigate(ListRoute(listId)) },
            )
        }
        composable<ListRoute> {
            ListDetailScreen(
                onBack = { navController.popBackStack() },
                onMovieClick = { movieId -> navController.navigate(DetailRoute(movieId)) },
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onUpgradeClick = { navController.navigate(UpgradeAccountRoute) },
            )
        }
        composable<UpgradeAccountRoute> {
            AuthScreen(isUpgrade = true, onDone = { navController.popBackStack() })
        }
        composable<DetailRoute>(
            // Hafta 7: Deep link. "iz://film/603" bağlantısı doğrudan bu ekranı açar.
            // Tipli sürüm adresi rotadan üretir: iz://film/{movieId}. movieId yine Int olarak gelir.
            // Geri yığını Navigation kurar: geri tuşu uygulamadan çıkmaz, başlangıç ekranına (Keşfet) döner.
            deepLinks = listOf(navDeepLink<DetailRoute>(basePath = DEEP_LINK_FILM)),
        ) {
            // Film kimliğini DetailViewModel, SavedStateHandle.toRoute() ile okur (deep link'ten gelse de).
            DetailScreen(
                onBack = { navController.popBackStack() },
                onAddToDiary = { movieId -> navController.navigate(DiaryEditorRoute(movieId)) },
            )
        }
        composable<DiaryEditorRoute>(
            enterTransition = { sheetEnter() },
            popExitTransition = { sheetExit() },
        ) {
            DiaryEditorScreen(
                onClose = { navController.popBackStack() },
                onFinished = { result ->
                    // Hafta 7: Sonucu alttaki ekranın (Günlük) çantasına bırak, sonra kapan.
                    navController.previousBackStackEntry?.savedStateHandle?.set(EditorResult.KEY, result.encode())
                    navController.popBackStack()
                },
                onAdded = {
                    // Önce düzenleyiciyi kapat: Keşfet'e dönünce film detayı açık kalsın, form değil.
                    navController.popBackStack()
                    navController.navigateToTab(TopLevelDestination.DIARY)
                },
            )
        }
    }
}

/** Manifest'teki intent-filter ile aynı şema ve adres: iz://film */
const val DEEP_LINK_FILM = "iz://film"

/** Bir filmin bağlantısı: iz://film/603. Paylaşım metni de bunu kullanır, adres tek yerden üretilir. */
fun filmDeepLink(movieId: Int): String = "$DEEP_LINK_FILM/$movieId"

/** Sekmeler arası geçiş kuralı tek yerde: hem alt menü hem ekran içi geçişler bunu kullanır. */
fun NavController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        // Geri yığını şişmesin: başlangıç ekranına kadar temizle, ama sekmelerin durumunu sakla.
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true   // Aynı sekmeye tekrar basınca kopyası açılmasın
        restoreState = true      // Sekmeye geri dönünce kaldığı yerden devam etsin
    }
}
