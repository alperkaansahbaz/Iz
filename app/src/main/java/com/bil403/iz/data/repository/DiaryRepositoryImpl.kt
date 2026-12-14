package com.bil403.iz.data.repository

import android.database.sqlite.SQLiteConstraintException
import com.bil403.iz.data.local.dao.DiaryDao
import com.bil403.iz.data.mapper.toDomain
import com.bil403.iz.data.mapper.toDraft
import com.bil403.iz.data.mapper.toEntity
import com.bil403.iz.domain.model.DiaryDraft
import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.domain.model.RemovedEntry
import com.bil403.iz.domain.repository.DiaryRepository
import com.bil403.iz.domain.repository.SessionProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiaryRepositoryImpl @Inject constructor(
    private val diaryDao: DiaryDao,
    private val session: SessionProvider,
) : DiaryRepository {

    override fun observeEntries(): Flow<List<DiaryEntry>> =
        session.scoped(emptyList()) { userId ->
            diaryDao.observeAll(userId).map { rows -> rows.map { it.toDomain() } }
        }

    override fun observeWatchCount(movieId: Int): Flow<Int> =
        session.scoped(0) { userId -> diaryDao.observeWatchCount(userId, movieId) }

    override suspend fun findEntry(entryId: Long): DiaryEntry? {
        val userId = session.userId.first() ?: return null
        return diaryDao.find(userId, entryId)?.toDomain()
    }

    override suspend fun save(draft: DiaryDraft) = session.withUser { userId ->
        if (draft.id == 0L) {
            diaryDao.addEntry(draft.toEntity(userId, createdAt = System.currentTimeMillis()))
        } else {
            // Düzenlemede ilk oluşturulma anı korunur: aynı gündeki sıralama bozulmaz.
            // find kullanıcıya göre arar: başka hesabın kaydı güncellenemez.
            diaryDao.find(userId, draft.id)?.let { existing ->
                diaryDao.update(draft.toEntity(userId, createdAt = existing.entry.createdAt))
            }
        }
    }

    override suspend fun delete(entryId: Long): RemovedEntry? {
        val userId = session.userId.first() ?: return null
        // Önce kopyasını al, sonra sil. find kullanıcıya göre arar: başkasının kaydı silinemez.
        val row = diaryDao.find(userId, entryId)?.entry ?: return null
        diaryDao.delete(userId, entryId)
        return RemovedEntry(row.toDraft(), row.createdAt)
    }

    override suspend fun restore(removed: RemovedEntry): Boolean {
        val userId = session.userId.first() ?: return false
        return try {
            // Kimlik dolu verildiği için Room yeni numara üretmez: kayıt eski kimliğiyle döner.
            diaryDao.insert(removed.draft.toEntity(userId, removed.createdAt))
            true
        } catch (e: SQLiteConstraintException) {
            // Bu arada film önbellekten temizlendiyse yabancı anahtar kuralı yazmayı reddeder.
            false
        }
    }
}
