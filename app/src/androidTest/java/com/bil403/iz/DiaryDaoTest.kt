package com.bil403.iz

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.bil403.iz.data.local.IzDatabase
import com.bil403.iz.data.local.entity.DiaryEntryEntity
import com.bil403.iz.data.local.entity.MovieEntity
import com.bil403.iz.data.local.entity.UserEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

private const val ALI = 1L
private const val AYSE = 2L

/** Gerçek SQLite üzerinde, bellekte kurulan geçici veritabanı: uygulamanın verisine dokunmaz. */
@RunWith(AndroidJUnit4::class)
class DiaryDaoTest {

    private lateinit var db: IzDatabase
    private val movie = MovieEntity(1, "Film", "", "", null, null, null, 7.0, emptyList())

    private fun user(id: Long, username: String?) = UserEntity(
        id = id, username = username, displayName = "Ad", passwordHash = username?.let { "x" },
        isGuest = username == null, createdAt = 1,
    )

    private fun entry(userId: Long = ALI) = DiaryEntryEntity(
        userId = userId, movieId = 1, watchedOn = LocalDate.of(2026, 11, 24), ratingHalf = 8,
        review = null, isRewatch = false, createdAt = 1,
    )

    @Before
    fun setUp() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, IzDatabase::class.java).build()
        db.movieDao().upsertMovies(listOf(movie))
        db.userDao().insert(user(ALI, "ali"))
        db.userDao().insert(user(AYSE, "ayse"))
        Unit
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun gunlugeEklenenFilmIzlemeListesindenDuserAmaBegeniKalir() = runBlocking {
        db.libraryDao().toggleWatchlist(ALI, 1, now = 1)
        db.libraryDao().toggleLiked(ALI, 1, now = 1)

        db.diaryDao().addEntry(entry())

        val state = db.libraryDao().find(ALI, 1)!!
        assertFalse(state.inWatchlist)
        assertTrue(state.isLiked)
    }

    @Test
    fun ayniFilmIkiKezKaydedilebilir() = runBlocking {
        db.diaryDao().addEntry(entry())
        db.diaryDao().addEntry(entry())
        assertEquals(2, db.diaryDao().observeWatchCount(ALI, 1).first())
    }

    /** REPLACE kullansaydık CASCADE yüzünden bu test düşerdi. */
    @Test
    fun onbellekYenilenincaGunlukSilinmez() = runBlocking {
        db.diaryDao().addEntry(entry())
        db.movieDao().upsertMovies(listOf(movie.copy(title = "Yeni ad")))
        val saved = db.diaryDao().observeAll(ALI).first().single()
        assertEquals("Yeni ad", saved.movie.title)
    }

    @Test
    fun filmSilinirseKayitlariDaSilinir() = runBlocking {
        db.diaryDao().addEntry(entry())
        db.openHelper.writableDatabase.execSQL("DELETE FROM movies WHERE id = 1")
        assertEquals(0, db.diaryDao().observeWatchCount(ALI, 1).first())
    }

    @Test
    fun birHesapDigerininGunlugunuGoremezVeSilemez() = runBlocking {
        val aliEntry = db.diaryDao().addEntry(entry(ALI))
        db.libraryDao().toggleLiked(ALI, 1, now = 1)
        db.diaryDao().addEntry(entry(AYSE))

        assertFalse(db.diaryDao().observeAll(AYSE).first().single().isLiked)     // Beğeni Ali'nin
        assertNull(db.diaryDao().find(AYSE, aliEntry))
        db.diaryDao().delete(AYSE, aliEntry)
        assertNotNull(db.diaryDao().find(ALI, aliEntry))
    }

    @Test
    fun misafirHesabaDonusunceKayitlariKalir() = runBlocking {
        db.userDao().continueAsGuest(user(0, null))
        val guestId = db.userDao().observeUserId().first()!!
        db.diaryDao().addEntry(entry(guestId))
        assertTrue(db.userDao().guestHasData())

        assertTrue(db.userDao().register(user(0, "yeni"), claimGuest = true))

        assertEquals(guestId, db.userDao().observeUserId().first())
        assertEquals(1, db.diaryDao().observeAll(guestId).first().size)
        assertNull(db.userDao().findGuest())
        assertEquals("yeni", db.userDao().observeCurrentUser().first()?.username)
    }

    @Test
    fun alinmisKullaniciAdiReddedilirVeOturumAcilmaz() = runBlocking {
        assertFalse(db.userDao().register(user(0, "ali"), claimGuest = false))
        assertNull(db.userDao().observeUserId().first())
    }

    @Test
    fun onbellekTemizligiKullanilanFilmeDokunmaz() = runBlocking {
        db.movieDao().upsertMovies(listOf(movie.copy(id = 2), movie.copy(id = 3)))
        db.diaryDao().addEntry(entry(ALI))                       // 1: günlükte
        db.libraryDao().toggleLiked(AYSE, 2, now = 1)            // 2: beğenide
        db.movieDao().deleteUnreferenced()                       // 3: hiçbir yerde
        assertNotNull(db.movieDao().observeMovie(1).first())
        assertNotNull(db.movieDao().observeMovie(2).first())
        assertNull(db.movieDao().observeMovie(3).first())
    }

    @Test
    fun hesapSilinirseGunluguVeOturumuDaSilinir() = runBlocking {
        db.diaryDao().addEntry(entry(ALI))
        db.diaryDao().addEntry(entry(AYSE))
        db.openHelper.writableDatabase.execSQL("DELETE FROM users WHERE id = $ALI")
        assertEquals(0, db.diaryDao().observeAll(ALI).first().size)
        assertEquals(1, db.diaryDao().observeAll(AYSE).first().size)
    }

    /** "Geri al": silinen satır aynı kimlik ve oluşturulma anıyla geri yazılabilir. */
    @Test
    fun silinenKayitAyniKimlikleGeriGelir() = runBlocking {
        val id = db.diaryDao().insert(entry().copy(createdAt = 5))
        val copy = db.diaryDao().find(ALI, id)!!.entry
        db.diaryDao().delete(ALI, id)
        assertNull(db.diaryDao().find(ALI, id))

        db.diaryDao().insert(copy)
        val back = db.diaryDao().find(ALI, id)!!.entry
        assertEquals(copy, back)
    }

    /** Film bu arada silindiyse yabancı anahtar yazmayı reddeder; depo bunu yakalayıp false döner. */
    @Test(expected = SQLiteConstraintException::class)
    fun filmYoksaKayitGeriYazilamaz() {
        runBlocking {
            val id = db.diaryDao().insert(entry())
            val copy = db.diaryDao().find(ALI, id)!!.entry
            db.openHelper.writableDatabase.execSQL("DELETE FROM movies WHERE id = 1")
            db.diaryDao().insert(copy)
        }
    }
}
