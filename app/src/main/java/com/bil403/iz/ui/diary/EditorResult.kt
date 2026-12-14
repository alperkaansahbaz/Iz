package com.bil403.iz.ui.diary

import com.bil403.iz.domain.model.DiaryDraft
import com.bil403.iz.domain.model.RemovedEntry
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate

/**
 * Form kapanırken altındaki ekrana (Günlük) bıraktığı sonuç (Hafta 7: önceki ekrana sonuç döndürme).
 *
 * Taşıyıcı, alttaki ekranın `previousBackStackEntry.savedStateHandle`'ıdır. SavedStateHandle yalnızca
 * Bundle'a sığan tipleri (String, Int, Parcelable...) saklar; süreç ölse bile korunur. Bu yüzden sonuç
 * JSON metnine çevrilip öyle bırakılır. Tip güvenli rotalar da aynı kütüphaneyi (kotlinx.serialization) kullanır.
 */
@Serializable
sealed interface EditorResult {

    @Serializable
    @SerialName("updated")
    data object Updated : EditorResult

    /** Silinen kaydın bütün alanları: Günlük ekranı "Geri al" denince kaydı aynen geri yazabilsin. */
    @Serializable
    @SerialName("deleted")
    data class Deleted(
        val movieTitle: String,
        val entryId: Long,
        val movieId: Int,
        /** LocalDate'in hazır serileştiricisi yok: ISO metni olarak taşınır (2026-12-14). */
        val watchedOn: String,
        val ratingHalf: Int?,
        val review: String?,
        val isRewatch: Boolean,
        val createdAt: Long,
    ) : EditorResult {
        fun toRemovedEntry() = RemovedEntry(
            DiaryDraft(entryId, movieId, LocalDate.parse(watchedOn), ratingHalf, review, isRewatch),
            createdAt,
        )
    }

    fun encode(): String = Json.encodeToString(serializer(), this)

    companion object {
        /** Alttaki ekranın SavedStateHandle'ındaki anahtar. İki taraf da bu sabiti kullanır. */
        const val KEY = "diary_editor_result"

        fun decode(json: String): EditorResult = Json.decodeFromString(serializer(), json)

        /** ViewModel olayından sonuca. Silinecek kayıt zaten yoksa geri alınacak bir şey de yoktur: null. */
        fun from(event: EditorEvent): EditorResult? = when (event) {
            EditorEvent.Updated -> Updated
            is EditorEvent.Deleted -> event.removed?.let { removed ->
                val draft = removed.draft
                Deleted(
                    movieTitle = event.movieTitle,
                    entryId = draft.id,
                    movieId = draft.movieId,
                    watchedOn = draft.watchedOn.toString(),
                    ratingHalf = draft.ratingHalf,
                    review = draft.review,
                    isRewatch = draft.isRewatch,
                    createdAt = removed.createdAt,
                )
            }
        }
    }
}
