package com.bil403.iz

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.bil403.iz.data.local.IzDatabase
import com.bil403.iz.data.local.entity.MovieEntity
import com.bil403.iz.data.local.entity.UserEntity
import com.bil403.iz.data.local.entity.UserListEntity
import com.bil403.iz.data.mapper.toDomain
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

private const val ALI = 1L
private const val AYSE = 2L

/** Gerçek SQLite üzerinde, bellekte kurulan geçici veritabanı: uygulamanın verisine dokunmaz. */
@RunWith(AndroidJUnit4::class)
class ListDaoTest {

    private lateinit var db: IzDatabase
    private val dao get() = db.listDao()

    @Before
    fun setUp() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, IzDatabase::class.java).build()
        db.movieDao().upsertMovies((1..3).map { MovieEntity(it, "Film $it", "", "", null, null, null, 7.0, emptyList()) })
        listOf(ALI to "ali", AYSE to "ayse").forEach { (id, name) ->
            db.userDao().insert(UserEntity(id, name, "Ad", "x", isGuest = false, createdAt = 1))
        }
    }

    @After
    fun tearDown() = db.close()

    private suspend fun newList(userId: Long = ALI, firstMovie: Int? = null) =
        dao.create(UserListEntity(userId = userId, name = "Liste", createdAt = 1), firstMovie)

    private suspend fun ids(listId: Long, userId: Long = ALI) =
        dao.observe(userId, listId).first()!!.toDomain().movies.map { it.id }

    @Test
    fun filmEklenirCikarilirVeSirasiKorunur() = runBlocking {
        val list = newList(firstMovie = 1)
        dao.toggleMovie(ALI, list, 2)
        dao.toggleMovie(ALI, list, 3)
        assertEquals(listOf(1, 2, 3), ids(list))

        dao.toggleMovie(ALI, list, 2)
        assertEquals(listOf(1, 3), ids(list))
        dao.toggleMovie(ALI, list, 2)                 // Geri eklenen film sona gider
        assertEquals(listOf(1, 3, 2), ids(list))
    }

    @Test
    fun filmTasinirVeUctaBirSeyOlmaz() = runBlocking {
        val list = newList(firstMovie = 1)
        dao.toggleMovie(ALI, list, 2)
        dao.toggleMovie(ALI, list, 3)
        dao.toggleMovie(ALI, list, 2)                 // Sıra 1, 3: arada boşluk var
        dao.move(ALI, list, 3, up = true)
        assertEquals(listOf(3, 1), ids(list))
        dao.move(ALI, list, 3, up = true)
        assertEquals(listOf(3, 1), ids(list))
    }

    @Test
    fun ayniFilmBirdenCokListedeOlabilir() = runBlocking {
        val first = newList(firstMovie = 1)
        val second = newList(firstMovie = 1)
        assertEquals(listOf(1), ids(first))
        assertEquals(listOf(1), ids(second))
    }

    @Test
    fun baskasininListesineDokunulamaz() = runBlocking {
        val list = newList(ALI, firstMovie = 1)
        dao.toggleMovie(AYSE, list, 2)
        dao.rename(AYSE, list, "Ele geçirildi")
        dao.deleteList(AYSE, list)
        assertNull(dao.observe(AYSE, list).first())
        assertEquals(listOf(1), ids(list))
        assertEquals("Liste", dao.observe(ALI, list).first()!!.list.name)
    }

    @Test
    fun listeSilinirseFilmKalirHesapSilinirseListeGider() = runBlocking {
        val first = newList(firstMovie = 1)
        dao.deleteList(ALI, first)
        assertNotNull(db.movieDao().observeMovie(1).first())

        newList(firstMovie = 1)
        db.userDao().delete(ALI)
        assertTrue(dao.observeAll(ALI).first().isEmpty())
    }

    @Test
    fun onbellekTemizligiListedekiFilmeDokunmaz() = runBlocking {
        val list = newList(firstMovie = 1)
        db.movieDao().deleteUnreferenced()
        assertEquals(listOf(1), ids(list))
        assertNull(db.movieDao().observeMovie(2).first())
    }

    @Test
    fun yalnizListesiOlanMisafirinDeVerisiVardir() = runBlocking {
        val guest = db.userDao().insert(UserEntity(0, null, "Misafir", null, isGuest = true, createdAt = 1))
        assertEquals(false, db.userDao().guestHasData())
        newList(guest)
        assertTrue(db.userDao().guestHasData())
    }
}
