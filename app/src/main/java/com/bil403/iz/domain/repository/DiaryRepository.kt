package com.bil403.iz.domain.repository

import com.bil403.iz.domain.model.DiaryDraft
import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.domain.model.RemovedEntry
import kotlinx.coroutines.flow.Flow

/** Günlüğün sözleşmesi. Tamamen yerel, internet gerektirmez. */
interface DiaryRepository {
    fun observeEntries(): Flow<List<DiaryEntry>>
    fun observeWatchCount(movieId: Int): Flow<Int>
    suspend fun findEntry(entryId: Long): DiaryEntry?

    /** Yeni kaydı ekler (ve filmi izleme listesinden çıkarır) ya da var olanı günceller. */
    suspend fun save(draft: DiaryDraft)

    /** Kaydı siler ve geri alınabilsin diye kopyasını döndürür. Kayıt yoksa ya da başkasınınsa null. */
    suspend fun delete(entryId: Long): RemovedEntry?

    /** "Geri al": silinen kaydı aynı kimlikle geri yazar. Yazılamazsa (ör. film önbellekten silindiyse) false. */
    suspend fun restore(removed: RemovedEntry): Boolean
}
