package com.bil403.iz.domain.repository

import kotlinx.coroutines.flow.Flow

/** DARK = "Gece Seansı" (bordo), LIGHT = "Bilet Koçanı". */
enum class ThemePreference { SYSTEM, LIGHT, DARK }

/** Hesaba değil cihaza ait tercihler: giriş ekranında da geçerlidir. */
interface SettingsRepository {
    val theme: Flow<ThemePreference>
    suspend fun setTheme(theme: ThemePreference)
}

/** Yeniden indirilebilecek geçici veriler. Günlük, beğeni ve hesaplara dokunmaz. */
interface CacheRepository {
    suspend fun sizeBytes(): Long
    suspend fun clear()
}
