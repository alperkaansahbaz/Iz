package com.bil403.iz

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.bil403.iz.data.local.IzDatabase
import com.bil403.iz.data.local.entity.DiaryEntryEntity
import com.bil403.iz.data.local.entity.MovieEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Gerçek SQLite üzerinde, bellekte kurulan geçici veritabanı: uygulamanın verisine dokunmaz. */
@RunWith(AndroidJUnit4::class)
class DiaryDaoTest {

    private lateinit var db: IzDatabase
    private val movie = MovieEntity(1, "Film", "", "", null, null, null, 7.0, emptyList())

    private fun entry(rating: Int? = 8) = DiaryEntryEntity(
        movieId = 1, watchedOn = LocalDate.of(2026, 11, 24), ratingHalf = rating,
        review = null, isRewatch = false, createdAt = 1,
    )

    @Before
    fun setUp() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, IzDatabase::class.java).build()
        db.movieDao().upsertMovies(listOf(movie))
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun gunlugeEklenenFilmIzlemeListesindenDuserAmaBegeniKalir() = runBlocking {
        db.libraryDao().toggleWatchlist(1, now = 1)
        db.libraryDao().toggleLiked(1, now = 1)

        db.diaryDao().addEntry(entry())

        val state = db.libraryDao().find(1)!!
        assertFalse(state.inWatchlist)
        assertTrue(state.isLiked)
    }

    @Test
    fun ayniFilmIkiKezKaydedilebilir() = runBlocking {
        db.diaryDao().addEntry(entry())
        db.diaryDao().addEntry(entry())
        assertEquals(2, db.diaryDao().observeWatchCount(1).first())
    }

    /** REPLACE kullansaydık CASCADE yüzünden bu test düşerdi. */
    @Test
    fun onbellekYenilenincaGunlukSilinmez() = runBlocking {
        db.diaryDao().addEntry(entry())
        db.movieDao().upsertMovies(listOf(movie.copy(title = "Yeni ad")))
        val saved = db.diaryDao().observeAll().first().single()
        assertEquals("Yeni ad", saved.movie.title)
    }

    @Test
    fun filmSilinirseKayitlariDaSilinir() = runBlocking {
        db.diaryDao().addEntry(entry())
        db.openHelper.writableDatabase.execSQL("DELETE FROM movies WHERE id = 1")
        assertEquals(0, db.diaryDao().observeWatchCount(1).first())
    }
}
