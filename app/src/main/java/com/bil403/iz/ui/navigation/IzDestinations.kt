package com.bil403.iz.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.bil403.iz.R
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

// =============================================================================
// Rotalar (ekran adresleri). Eski yöntemde rotalar "detail/{id}" gibi String'lerdi:
// bir harf hatası ancak çalışma anında çökme olarak ortaya çıkardı.
// Burada her rota bir Kotlin tipi: yanlış yazılırsa kod DERLENMEZ
// (Hafta 1: Statik tipli dil, derleme zamanı güvenliği).
// =============================================================================

@Serializable data object DiscoverRoute
@Serializable data object SearchRoute
@Serializable data object DiaryRoute
@Serializable data object ProfileRoute

/** Parametreli rota: hangi filmin açılacağı tipli bir alan olarak taşınır. */
@Serializable data class DetailRoute(val movieId: Int)

/** entryId = 0: yeni kayıt. Doluysa var olan kaydın düzenlenmesi. */
@Serializable data class DiaryEditorRoute(val movieId: Int, val entryId: Long = 0)

/** Kullanıcının bir listesi. */
@Serializable data class ListRoute(val listId: Long)

@Serializable data object SettingsRoute

/** Misafirin kendi hesabını açması. */
@Serializable data object UpgradeAccountRoute

/** Göz at: seçenek listesi (hangi tür, hangi yıl). kind = BrowseKind adı. */
@Serializable data class BrowsePickerRoute(val kind: String)

/** Göz at: film listesi. Başlık da rotada taşınır, ekran hemen çizilir. */
@Serializable data class BrowseListRoute(val kind: String, val value: String, val title: String)

/**
 * Alt menüdeki 4 sekme. enum: sekme sayısı sabit ve derleyici tamamını bilir.
 * Yeni bir sekme eklemek = buraya bir satır eklemek.
 */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @param:DrawableRes val icon: Int,
    @param:StringRes val label: Int,
) {
    DISCOVER(DiscoverRoute, DiscoverRoute::class, R.drawable.ic_tab_discover, R.string.tab_discover),
    SEARCH(SearchRoute, SearchRoute::class, R.drawable.ic_tab_search, R.string.tab_search),
    DIARY(DiaryRoute, DiaryRoute::class, R.drawable.ic_tab_diary, R.string.tab_diary),
    PROFILE(ProfileRoute, ProfileRoute::class, R.drawable.ic_tab_profile, R.string.tab_profile),
}
