package com.bil403.iz.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Sürüm 1 → 2: user_movie_state tablosu eklendi (Hafta 4: Sıfır veri kaybı garantisi).
 * fallbackToDestructiveMigration kullansaydık kullanıcının bütün kayıtları silinirdi.
 * SQL, Room'un ürettiği app/schemas dosyasındakiyle birebir aynı olmak zorunda.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `user_movie_state` (
                `movie_id` INTEGER NOT NULL,
                `is_liked` INTEGER NOT NULL,
                `in_watchlist` INTEGER NOT NULL,
                `liked_at` INTEGER,
                `watchlisted_at` INTEGER,
                PRIMARY KEY(`movie_id`),
                FOREIGN KEY(`movie_id`) REFERENCES `movies`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_movie_state_is_liked` ON `user_movie_state` (`is_liked`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_movie_state_in_watchlist` ON `user_movie_state` (`in_watchlist`)")
    }
}

/** Sürüm 3 → 4: son aramalar tablosu eklendi. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `recent_searches` " +
                "(`query` TEXT NOT NULL, `searched_at` INTEGER NOT NULL, PRIMARY KEY(`query`))",
        )
    }
}

/** Sürüm 2 → 3: günlük tablosu eklendi. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `diary_entries` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `movie_id` INTEGER NOT NULL,
                `watched_on` TEXT NOT NULL,
                `rating_half` INTEGER,
                `review` TEXT,
                `is_rewatch` INTEGER NOT NULL,
                `created_at` INTEGER NOT NULL,
                FOREIGN KEY(`movie_id`) REFERENCES `movies`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_diary_entries_movie_id` ON `diary_entries` (`movie_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_diary_entries_watched_on` ON `diary_entries` (`watched_on`)")
    }
}
