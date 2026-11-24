package com.bil403.iz.domain.repository

import com.bil403.iz.domain.model.Feed
import com.bil403.iz.domain.model.Genre
import com.bil403.iz.domain.model.Movie
import com.bil403.iz.domain.model.RefreshResult
import kotlinx.coroutines.flow.Flow

/**
 * Film verisinin sözleşmesi (Hafta 4: Design by Contract, Dependency Inversion).
 * ViewModel bu arayüzü tanır; arkasında Room mu Retrofit mi olduğunu bilmez.
 */
interface MovieRepository {
    fun observeFeed(feed: Feed): Flow<List<Movie>>
    fun observeGenres(): Flow<List<Genre>>

    /** Ağdan çeker, Room'a yazar. Veri döndürmez: ekran veriyi sadece Room'dan okur (SSOT). */
    suspend fun refreshDiscover(): RefreshResult
}
