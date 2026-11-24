package com.bil403.iz.domain.repository

/** Sunum için örnek günlük. Sadece debug derlemesinde bulunur. */
interface DemoRepository {
    suspend fun load()

    /** Yalnızca demo kayıtlarını siler, kullanıcının kendi kayıtlarına dokunmaz. */
    suspend fun clear()
}
