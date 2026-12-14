package com.bil403.iz.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.bil403.iz.data.local.dao.DemoDao
import com.bil403.iz.data.local.dao.DiaryDao
import com.bil403.iz.data.local.dao.LibraryDao
import com.bil403.iz.data.local.dao.ListDao
import com.bil403.iz.data.local.dao.MovieDao
import com.bil403.iz.data.local.dao.SearchHistoryDao
import com.bil403.iz.data.local.dao.UserDao
import com.bil403.iz.data.local.entity.DiaryEntryEntity
import com.bil403.iz.data.local.entity.FeedEntryEntity
import com.bil403.iz.data.local.entity.GenreEntity
import com.bil403.iz.data.local.entity.ListItemEntity
import com.bil403.iz.data.local.entity.MovieEntity
import com.bil403.iz.data.local.entity.RecentSearchEntity
import com.bil403.iz.data.local.entity.SessionEntity
import com.bil403.iz.data.local.entity.UserEntity
import com.bil403.iz.data.local.entity.UserListEntity
import com.bil403.iz.data.local.entity.UserMovieStateEntity

/**
 * Veritabanı tanımı. Şema app/schemas altına yazılır.
 * Tek örnek olmasını artık Hilt sağlıyor (di/DatabaseModule, @Singleton).
 */
@Database(
    entities = [
        MovieEntity::class,
        FeedEntryEntity::class,
        GenreEntity::class,
        UserMovieStateEntity::class,
        DiaryEntryEntity::class,
        RecentSearchEntity::class,
        UserEntity::class,
        SessionEntity::class,
        UserListEntity::class,
        ListItemEntity::class,
    ],
    version = 6,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class IzDatabase : RoomDatabase() {

    abstract fun movieDao(): MovieDao
    abstract fun libraryDao(): LibraryDao
    abstract fun diaryDao(): DiaryDao
    abstract fun demoDao(): DemoDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun userDao(): UserDao
    abstract fun listDao(): ListDao

}
