package com.bil403.iz.domain.repository

import com.bil403.iz.domain.model.BrowseFilter
import com.bil403.iz.domain.model.BrowseOption
import com.bil403.iz.domain.model.DataResult
import com.bil403.iz.domain.model.MoviePage

/** Göz at listeleri. Arama gibi geçicidir: sayfalar diske yazılmaz (SSOT'nin bilinçli istisnası). */
interface BrowseRepository {
    suspend fun movies(filter: BrowseFilter, page: Int): DataResult<MoviePage>
    suspend fun providers(): DataResult<List<BrowseOption>>
}
