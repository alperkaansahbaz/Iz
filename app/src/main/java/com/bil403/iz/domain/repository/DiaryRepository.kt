package com.bil403.iz.domain.repository

import com.bil403.iz.domain.model.DiaryDraft
import com.bil403.iz.domain.model.DiaryEntry
import kotlinx.coroutines.flow.Flow

/** Günlüğün sözleşmesi. Tamamen yerel, internet gerektirmez. */
interface DiaryRepository {
    fun observeEntries(): Flow<List<DiaryEntry>>
    fun observeWatchCount(movieId: Int): Flow<Int>
    suspend fun findEntry(entryId: Long): DiaryEntry?

    /** Yeni kaydı ekler (ve filmi izleme listesinden çıkarır) ya da var olanı günceller. */
    suspend fun save(draft: DiaryDraft)
    suspend fun delete(entryId: Long)
}
