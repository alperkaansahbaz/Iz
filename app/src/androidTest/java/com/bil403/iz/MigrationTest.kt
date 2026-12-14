package com.bil403.iz

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.bil403.iz.data.local.ALL_MIGRATIONS
import com.bil403.iz.data.local.IzDatabase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val TEST_DB = "migration-test"
private const val LATEST = 6

/**
 * Veritabanı geçişlerinin testi (Hafta 4: sıfır veri kaybı).
 *
 * MigrationTestHelper, app/schemas altındaki JSON dosyalarından ESKİ bir sürümün tablolarını kurar.
 * İçine eski biçimde veri yazarız, sonra uygulamanın gerçek geçişlerini çalıştırırız. Helper en sonda
 * oluşan tabloyu 6.json ile sütun sütun karşılaştırır: tek bir sütun eksikse ya da fazlaysa test kırılır.
 * Ayrı bir dosya ("migration-test") kullanılır: uygulamanın kendi verisine dokunulmaz.
 */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), IzDatabase::class.java)

    private fun migrateToLatest(): SupportSQLiteDatabase =
        helper.runMigrationsAndValidate(TEST_DB, LATEST, true, *ALL_MIGRATIONS)

    private fun SupportSQLiteDatabase.insertMovie(id: Int, title: String) = execSQL(
        "INSERT INTO movies (id, title, original_title, overview, poster_path, backdrop_path, release_date, " +
            "vote_average, genre_ids, cached_at) VALUES ($id, '$title', '$title', '', NULL, NULL, '1999-03-31', 8.2, '878', 1)",
    )

    private fun SupportSQLiteDatabase.count(sql: String): Int =
        query(sql).use { cursor -> cursor.moveToFirst(); cursor.getInt(0) }

    @Test
    fun ilkSurumdenSonSurumeFilmlerKaybolmaz() {
        helper.createDatabase(TEST_DB, 1).apply {
            insertMovie(603, "Matrix")
            close()
        }
        val db = migrateToLatest()
        db.query("SELECT title FROM movies WHERE id = 603").use { cursor ->
            cursor.moveToFirst()
            assertEquals("Matrix", cursor.getString(0))
        }
    }

    @Test
    fun hesaplardanOnceykiKayitlarMisafireBaglanir() {
        // Sürüm 4: henüz hesap yok. Günlük, beğeni ve son arama sahipsiz.
        helper.createDatabase(TEST_DB, 4).apply {
            insertMovie(603, "Matrix")
            execSQL(
                "INSERT INTO diary_entries (id, movie_id, watched_on, rating_half, review, is_rewatch, created_at) " +
                    "VALUES (7, 603, '2026-11-24', 9, 'Efsane', 0, 100)",
            )
            execSQL("INSERT INTO user_movie_state VALUES (603, 1, 0, 100, NULL)")
            execSQL("INSERT INTO recent_searches VALUES ('matrix', 100)")
            close()
        }

        val db = migrateToLatest()

        // Kimliği 1 olan misafir kuruldu ve eski kayıtların hepsi ona bağlandı.
        assertEquals(1, db.count("SELECT COUNT(*) FROM users WHERE id = 1 AND is_guest = 1"))
        db.query("SELECT user_id, rating_half, review, created_at FROM diary_entries WHERE id = 7").use { cursor ->
            cursor.moveToFirst()
            assertEquals(1L, cursor.getLong(0))
            assertEquals(9, cursor.getInt(1))
            assertEquals("Efsane", cursor.getString(2))
            assertEquals(100L, cursor.getLong(3))
        }
        assertEquals(1, db.count("SELECT COUNT(*) FROM user_movie_state WHERE user_id = 1 AND is_liked = 1"))
        assertEquals(1, db.count("SELECT COUNT(*) FROM recent_searches WHERE user_id = 1 AND `query` = 'matrix'"))
        // Sürüm 6'nın yeni tabloları boş başlar.
        assertEquals(0, db.count("SELECT COUNT(*) FROM user_lists"))
    }

    @Test
    fun hicKayitYoksaMisafirDeOlusmaz() {
        helper.createDatabase(TEST_DB, 4).apply {
            insertMovie(603, "Matrix")     // Önbellekte film var ama kullanıcıya ait hiçbir şey yok
            close()
        }
        val db = migrateToLatest()
        assertEquals(0, db.count("SELECT COUNT(*) FROM users"))
    }
}
