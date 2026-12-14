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

/**
 * Sürüm 4 → 5: hesaplar. Üç tabloya user_id eklenir ve yabancı anahtar olur.
 *
 * SQLite var olan bir tabloya yabancı anahtar ekleyemez. Yol: yeni tabloyu kur, eski satırları
 * kopyala, eskiyi sil, yeninin adını değiştir. Hesaplardan önceki kayıtlar bir misafire bağlanır;
 * kullanıcı kaydolurken bu misafiri kendi hesabına çevirebilir.
 */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `users` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`username` TEXT, `display_name` TEXT NOT NULL, `password_hash` TEXT, " +
                "`is_guest` INTEGER NOT NULL, `created_at` INTEGER NOT NULL)",
        )
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_username` ON `users` (`username`)")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `app_session` (`id` INTEGER NOT NULL, `user_id` INTEGER NOT NULL, " +
                "PRIMARY KEY(`id`), FOREIGN KEY(`user_id`) REFERENCES `users`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_app_session_user_id` ON `app_session` (`user_id`)")

        // Eski kayıt varsa sahibi olacak misafir (kimliği 1). Hiç kayıt yoksa misafir de oluşmaz.
        db.execSQL(
            "INSERT INTO `users` (`id`, `username`, `display_name`, `password_hash`, `is_guest`, `created_at`) " +
                "SELECT 1, NULL, 'Misafir', NULL, 1, CAST(strftime('%s','now') AS INTEGER) * 1000 " +
                "WHERE EXISTS(SELECT 1 FROM `diary_entries`) OR EXISTS(SELECT 1 FROM `user_movie_state`) " +
                "OR EXISTS(SELECT 1 FROM `recent_searches`)",
        )

        db.execSQL(
            "CREATE TABLE `user_movie_state_new` (`user_id` INTEGER NOT NULL, `movie_id` INTEGER NOT NULL, " +
                "`is_liked` INTEGER NOT NULL, `in_watchlist` INTEGER NOT NULL, `liked_at` INTEGER, " +
                "`watchlisted_at` INTEGER, PRIMARY KEY(`user_id`, `movie_id`), " +
                "FOREIGN KEY(`user_id`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , " +
                "FOREIGN KEY(`movie_id`) REFERENCES `movies`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL(
            "INSERT INTO `user_movie_state_new` SELECT 1, `movie_id`, `is_liked`, `in_watchlist`, " +
                "`liked_at`, `watchlisted_at` FROM `user_movie_state`",
        )
        db.execSQL("DROP TABLE `user_movie_state`")
        db.execSQL("ALTER TABLE `user_movie_state_new` RENAME TO `user_movie_state`")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_movie_state_movie_id` ON `user_movie_state` (`movie_id`)")
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_user_movie_state_user_id_is_liked` " +
                "ON `user_movie_state` (`user_id`, `is_liked`)",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_user_movie_state_user_id_in_watchlist` " +
                "ON `user_movie_state` (`user_id`, `in_watchlist`)",
        )

        db.execSQL(
            "CREATE TABLE `diary_entries_new` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`user_id` INTEGER NOT NULL, `movie_id` INTEGER NOT NULL, `watched_on` TEXT NOT NULL, " +
                "`rating_half` INTEGER, `review` TEXT, `is_rewatch` INTEGER NOT NULL, `created_at` INTEGER NOT NULL, " +
                "FOREIGN KEY(`user_id`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , " +
                "FOREIGN KEY(`movie_id`) REFERENCES `movies`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL(
            "INSERT INTO `diary_entries_new` SELECT `id`, 1, `movie_id`, `watched_on`, `rating_half`, " +
                "`review`, `is_rewatch`, `created_at` FROM `diary_entries`",
        )
        db.execSQL("DROP TABLE `diary_entries`")
        db.execSQL("ALTER TABLE `diary_entries_new` RENAME TO `diary_entries`")
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_diary_entries_user_id_watched_on` " +
                "ON `diary_entries` (`user_id`, `watched_on`)",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_diary_entries_movie_id` ON `diary_entries` (`movie_id`)")

        db.execSQL(
            "CREATE TABLE `recent_searches_new` (`user_id` INTEGER NOT NULL, `query` TEXT NOT NULL, " +
                "`searched_at` INTEGER NOT NULL, PRIMARY KEY(`user_id`, `query`), " +
                "FOREIGN KEY(`user_id`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL("INSERT INTO `recent_searches_new` SELECT 1, `query`, `searched_at` FROM `recent_searches`")
        db.execSQL("DROP TABLE `recent_searches`")
        db.execSQL("ALTER TABLE `recent_searches_new` RENAME TO `recent_searches`")
    }
}

/** Sürüm 5 → 6: listeler ve köprü tablo. Yalnızca yeni tablo: var olan hiçbir satıra dokunulmaz. */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `user_lists` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`user_id` INTEGER NOT NULL, `name` TEXT NOT NULL, `created_at` INTEGER NOT NULL, " +
                "FOREIGN KEY(`user_id`) REFERENCES `users`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_lists_user_id` ON `user_lists` (`user_id`)")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `list_items` (`list_id` INTEGER NOT NULL, `movie_id` INTEGER NOT NULL, " +
                "`position` INTEGER NOT NULL, PRIMARY KEY(`list_id`, `movie_id`), " +
                "FOREIGN KEY(`list_id`) REFERENCES `user_lists`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , " +
                "FOREIGN KEY(`movie_id`) REFERENCES `movies`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_list_items_movie_id` ON `list_items` (`movie_id`)")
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

/**
 * Uygulamanın kullandığı bütün geçişler, sırayla. Hem veritabanı kurulurken hem MigrationTest'te bu
 * liste kullanılır: test, uygulamanın gerçekten çalıştırdığı geçişleri dener.
 */
val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
