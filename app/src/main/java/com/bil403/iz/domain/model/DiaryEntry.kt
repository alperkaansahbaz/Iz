package com.bil403.iz.domain.model

import androidx.compose.runtime.Immutable
import java.time.LocalDate

/** Bir izleme kaydı: ekranda bir bilet koçanı. */
@Immutable
data class DiaryEntry(
    val id: Long,
    val movie: Movie,
    val watchedOn: LocalDate,
    /** 1..10 yarım yıldız, null = puan verilmedi. */
    val ratingHalf: Int?,
    val review: String?,
    val isRewatch: Boolean,
    val isLiked: Boolean,
)

/** Henüz kaydedilmemiş form verisi. [id] 0 ise yeni kayıttır. */
data class DiaryDraft(
    val id: Long = 0,
    val movieId: Int,
    val watchedOn: LocalDate,
    val ratingHalf: Int? = null,
    val review: String? = null,
    val isRewatch: Boolean = false,
)

/**
 * Silinen kaydın geri alınabilir tam kopyası ("Geri al" için).
 * Kimlik ve oluşturulma anı da saklanır: geri gelen kayıt listede eski yerine oturur.
 */
data class RemovedEntry(val draft: DiaryDraft, val createdAt: Long)
