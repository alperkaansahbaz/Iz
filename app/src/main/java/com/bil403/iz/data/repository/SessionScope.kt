package com.bil403.iz.data.repository

import com.bil403.iz.domain.repository.SessionProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/**
 * Oturumdaki kullanıcının verisini dinler. Kullanıcı değişince eski sorgu bırakılır, yenisine geçilir:
 * çıkış yapan kişinin verisi bir an bile yeni kullanıcıya görünmez.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun <T> SessionProvider.scoped(empty: T, query: (Long) -> Flow<T>): Flow<T> =
    userId.flatMapLatest { id -> if (id == null) flowOf(empty) else query(id) }

/** Oturum açıksa yazma işlemini yapar, kapalıysa sessizce vazgeçer. */
internal suspend fun SessionProvider.withUser(action: suspend (Long) -> Unit) {
    userId.first()?.let { action(it) }
}
