package com.bil403.iz.fake

import com.bil403.iz.domain.model.DiaryDraft
import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.domain.repository.DiaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeDiaryRepository : DiaryRepository {
    val entries = MutableStateFlow<List<DiaryEntry>>(emptyList())
    val saved = mutableListOf<DiaryDraft>()
    val deleted = mutableListOf<Long>()

    override fun observeEntries(): Flow<List<DiaryEntry>> = entries

    override fun observeWatchCount(movieId: Int): Flow<Int> =
        entries.map { list -> list.count { it.movie.id == movieId } }

    override suspend fun findEntry(entryId: Long): DiaryEntry? = entries.value.find { it.id == entryId }

    override suspend fun save(draft: DiaryDraft) {
        saved += draft
    }

    override suspend fun delete(entryId: Long) {
        deleted += entryId
    }
}
