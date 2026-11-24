package com.bil403.iz.data.repository

import com.bil403.iz.data.local.dao.DiaryDao
import com.bil403.iz.data.mapper.toDomain
import com.bil403.iz.data.mapper.toEntity
import com.bil403.iz.domain.model.DiaryDraft
import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.domain.repository.DiaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DiaryRepositoryImpl(private val diaryDao: DiaryDao) : DiaryRepository {

    override fun observeEntries(): Flow<List<DiaryEntry>> =
        diaryDao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override fun observeWatchCount(movieId: Int): Flow<Int> = diaryDao.observeWatchCount(movieId)

    override suspend fun findEntry(entryId: Long): DiaryEntry? = diaryDao.find(entryId)?.toDomain()

    override suspend fun save(draft: DiaryDraft) {
        if (draft.id == 0L) {
            diaryDao.addEntry(draft.toEntity(createdAt = System.currentTimeMillis()))
        } else {
            // Düzenlemede ilk oluşturulma anı korunur: aynı gündeki sıralama bozulmaz.
            val existing = diaryDao.find(draft.id) ?: return
            diaryDao.update(draft.toEntity(createdAt = existing.entry.createdAt))
        }
    }

    override suspend fun delete(entryId: Long) = diaryDao.delete(entryId)
}
