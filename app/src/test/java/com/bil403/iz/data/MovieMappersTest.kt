package com.bil403.iz.data

import com.bil403.iz.data.local.Converters
import com.bil403.iz.data.mapper.toDomain
import com.bil403.iz.data.mapper.toEntity
import com.bil403.iz.data.remote.dto.MovieDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class MovieMappersTest {

    private val dto = MovieDto(
        id = 1, title = "Deneme", originalTitle = "Test", overview = "Özet", posterPath = "/p.jpg",
        backdropPath = null, releaseDate = "2024-02-27", voteAverage = 8.2, genreIds = listOf(878, 12),
    )

    @Test
    fun `dolu dto domain modeline eksiksiz tasinir`() {
        val movie = dto.toEntity()!!.toDomain()
        assertEquals("Deneme", movie.title)
        assertEquals(LocalDate.of(2024, 2, 27), movie.releaseDate)
        assertEquals(listOf(878, 12), movie.genreIds)
    }

    @Test
    fun `kimligi olmayan film elenir`() {
        assertNull(dto.copy(id = null).toEntity())
    }

    @Test
    fun `turkce baslik bossa orijinal baslik kullanilir`() {
        assertEquals("Test", dto.copy(title = " ").toEntity()!!.title)
    }

    @Test
    fun `hic baslik yoksa film elenir`() {
        assertNull(dto.copy(title = null, originalTitle = "").toEntity())
    }

    @Test
    fun `bos tarih ve null alanlar cokme yerine guvenli degere doner`() {
        val entity = dto.copy(releaseDate = "", voteAverage = null, genreIds = null, overview = null).toEntity()!!
        assertNull(entity.releaseDate)
        assertEquals(0.0, entity.voteAverage, 0.0)
        assertEquals(emptyList<Int>(), entity.genreIds)
        assertEquals("", entity.overview)
    }

    @Test
    fun `type converter'lar diske yazilani aynen geri okur`() {
        val converters = Converters()
        val date = LocalDate.of(2026, 11, 24)
        assertEquals(listOf(878, 12), converters.textToIds(converters.idsToText(listOf(878, 12))))
        assertEquals(emptyList<Int>(), converters.textToIds(converters.idsToText(emptyList())))
        assertEquals(date, converters.textToDate(converters.dateToText(date)))
        assertNull(converters.textToDate(converters.dateToText(null)))
    }
}
