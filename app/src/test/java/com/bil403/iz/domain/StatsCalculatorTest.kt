package com.bil403.iz.domain

import com.bil403.iz.domain.model.DiaryEntry
import com.bil403.iz.domain.model.Genre
import com.bil403.iz.fake.testMovie
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class StatsCalculatorTest {

    private val today = LocalDate.of(2026, 11, 24)
    private val genres = listOf(Genre(18, "Dram"), Genre(27, "Korku"))

    private fun entry(movieId: Int, date: LocalDate, rating: Int? = null, vararg genreIds: Int) =
        DiaryEntry(0, testMovie(movieId, *genreIds), date, rating, null, isRewatch = false, isLiked = false)

    @Test
    fun `bos gunluk cokmez`() {
        val stats = calculateStats(emptyList(), genres, today)
        assertEquals(0, stats.totalWatches)
        assertNull(stats.averageStars)
        assertNull(stats.topGenre)
        assertEquals(List(10) { 0 }, stats.ratingDistribution)
        assertEquals(12, stats.monthly.size)
    }

    @Test
    fun `tekrar izleme toplama girer ama farkli film sayisini artirmaz`() {
        val stats = calculateStats(listOf(entry(1, today), entry(1, today), entry(2, today)), genres, today)
        assertEquals(3, stats.totalWatches)
        assertEquals(2, stats.distinctFilms)
    }

    @Test
    fun `ortalama sadece puan verilenlerden hesaplanir`() {
        val stats = calculateStats(listOf(entry(1, today, 10), entry(2, today, 7), entry(3, today)), genres, today)
        assertEquals(4.25, stats.averageStars!!, 0.001)      // (5 + 3,5) / 2
        assertEquals(1, stats.ratingDistribution[9])
        assertEquals(1, stats.ratingDistribution[6])
        assertEquals(2, stats.ratingDistribution.sum())
    }

    @Test
    fun `gecen yilin kaydi bu yila sayilmaz`() {
        val stats = calculateStats(listOf(entry(1, today), entry(2, LocalDate.of(2025, 12, 31))), genres, today)
        assertEquals(1, stats.watchesThisYear)
    }

    @Test
    fun `son 12 ay eskiden yeniye dizilir, daha eskisi girmez`() {
        val stats = calculateStats(
            listOf(entry(1, today), entry(2, LocalDate.of(2025, 12, 1)), entry(3, LocalDate.of(2025, 11, 30))),
            genres, today,
        )
        assertEquals(YearMonth.of(2025, 12), stats.monthly.first().month)
        assertEquals(1, stats.monthly.first().count)
        assertEquals(YearMonth.of(2026, 11), stats.monthly.last().month)
        assertEquals(2, stats.monthly.sumOf { it.count })
    }

    @Test
    fun `en cok izlenen tur, esitlikte alfabetik ilk`() {
        val korku = calculateStats(
            listOf(entry(1, today, null, 27), entry(2, today, null, 27), entry(3, today, null, 18)), genres, today,
        )
        assertEquals("Korku", korku.topGenre)
        val esit = calculateStats(listOf(entry(1, today, null, 27), entry(2, today, null, 18)), genres, today)
        assertEquals("Dram", esit.topGenre)
    }

    @Test
    fun `adi bilinmeyen tur yok sayilir`() {
        assertNull(calculateStats(listOf(entry(1, today, null, 999)), genres, today).topGenre)
    }
}
