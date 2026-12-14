package com.bil403.iz.ui

import com.bil403.iz.fake.testMovie
import com.bil403.iz.ui.detail.titleWithYear
import com.bil403.iz.ui.detail.tmdbMovieUrl
import com.bil403.iz.ui.navigation.filmDeepLink
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ShareMovieTest {

    @Test
    fun `paylasim basligina yil eklenir, tarih yoksa yalnizca ad`() {
        val movie = testMovie(603).copy(title = "Matrix", releaseDate = LocalDate.of(1999, 3, 31))
        assertEquals("Matrix (1999)", movie.titleWithYear())
        assertEquals("Matrix", movie.copy(releaseDate = null).titleWithYear())
    }

    @Test
    fun `baglantilar film kimliginden uretilir`() {
        // Manifest'teki intent-filter ve navDeepLink ile aynı adres olmalı.
        assertEquals("iz://film/603", filmDeepLink(603))
        assertEquals("https://www.themoviedb.org/movie/603", tmdbMovieUrl(603))
    }
}
