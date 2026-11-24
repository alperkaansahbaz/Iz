package com.bil403.iz.domain.repository

import com.bil403.iz.domain.model.DataResult
import com.bil403.iz.domain.model.Feed
import com.bil403.iz.domain.model.Genre
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.model.MovieDetail
import com.bil403.iz.domain.model.RefreshResult
import kotlinx.coroutines.flow.Flow

/**
 * Film verisinin sözleşmesi (Hafta 4: Design by Contract, Dependency Inversion).
 * ViewModel bu arayüzü tanır; arkasında Room mu Retrofit mi olduğunu bilmez.
 */
interface MovieRepository {
    fun observeFeed(feed: Feed): Flow<List<Movie>>
    fun observeGenres(): Flow<List<Genre>>
    fun observeMovie(movieId: Int): Flow<Movie?>

    /** Ağdan çeker, Room'a yazar. Veri döndürmez: ekran veriyi sadece Room'dan okur (SSOT). */
    suspend fun refreshDiscover(): RefreshResult

    /**
     * Temel bilgiyi Room'a yazar; süre, oyuncular ve fragman gibi önbelleğe alınmayan ekleri döndürür.
     */
    suspend fun fetchDetail(movieId: Int): DataResult<MovieDetail>

    /** SSOT'nin bilinçli istisnası: her harfte değişen geçici sonuçlar diske yazılmaz. */
    suspend fun search(query: String): DataResult<List<Movie>>
}
