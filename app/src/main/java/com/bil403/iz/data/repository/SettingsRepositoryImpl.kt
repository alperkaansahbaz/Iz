package com.bil403.iz.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bil403.iz.domain.repository.SettingsRepository
import com.bil403.iz.domain.repository.ThemePreference
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** Property delegation (Hafta 3): aynı dosya için tek DataStore nesnesi üretilmesini garanti eder. */
private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Tercihler DataStore'da. Eski SharedPreferences'tan farkı: okuma Flow'dur, yazma suspend'dir,
 * yani Main Thread'de disk beklenmez. Tablo gerektirmeyen tek bir değer için Room fazla olurdu.
 */
@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : SettingsRepository {

    override val theme: Flow<ThemePreference> = context.settingsStore.data
        // Dosya okunamazsa uygulama çökmesin, varsayılan temayla açılsın.
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { preferences -> preferences[ThemeKey].toThemePreference() }
        .distinctUntilChanged()

    override suspend fun setTheme(theme: ThemePreference) {
        context.settingsStore.edit { preferences -> preferences[ThemeKey] = theme.name }
    }

    private companion object {
        val ThemeKey = stringPreferencesKey("theme")
    }
}

/** Tanınmayan ya da hiç yazılmamış değer: sistemi takip et. */
internal fun String?.toThemePreference(): ThemePreference =
    ThemePreference.entries.firstOrNull { it.name == this } ?: ThemePreference.SYSTEM
