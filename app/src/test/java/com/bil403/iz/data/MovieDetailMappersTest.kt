package com.bil403.iz.data

import com.bil403.iz.data.mapper.pickTrailer
import com.bil403.iz.data.mapper.toDomain
import com.bil403.iz.data.remote.dto.MovieDetailDto
import com.bil403.iz.data.remote.dto.VideoDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MovieDetailMappersTest {

    private fun video(
        key: String?,
        language: String = "en",
        official: Boolean = true,
        type: String = "Trailer",
        site: String = "YouTube",
    ) = VideoDto(key, "Ad", site, type, official, language)

    @Test
    fun `turkce fragman ingilizce resmi fragmandan once gelir`() {
        val picked = listOf(video("en"), video("tr", language = "tr", official = false)).pickTrailer()
        assertEquals("tr", picked?.youtubeKey)
    }

    @Test
    fun `ayni dilde resmi fragman tercih edilir`() {
        val picked = listOf(video("fan", official = false), video("resmi")).pickTrailer()
        assertEquals("resmi", picked?.youtubeKey)
    }

    @Test
    fun `fragman olmayan ya da baska sitedeki videolar sayilmaz`() {
        val videos = listOf(video("a", type = "Teaser"), video("b", site = "Vimeo"), video(null))
        assertNull(videos.pickTrailer())
    }

    @Test
    fun `eksik yanit cokmeden bos detaya doner`() {
        val dto = MovieDetailDto(1, "Ad", null, null, null, null, null, null, 0, null, null, null)
        val detail = dto.toDomain()
        assertNull(detail.runtimeMinutes)
        assertNull(detail.trailer)
        assertTrue(detail.cast.isEmpty())
    }
}
