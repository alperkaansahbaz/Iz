package com.bil403.iz.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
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

/** Veritabanının tek örneği (Hafta 4: Singleton Database). Şema app/schemas altına yazılır. */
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

    companion object {
        @Volatile
        private var instance: IzDatabase? = null   // Her thread güncel değeri görür

        /** İki thread aynı anda istese bile synchronized sayesinde veritabanı bir kez kurulur. */
        fun getInstance(context: Context): IzDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    IzDatabase::class.java,
                    "iz.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                    .also { instance = it }
            }
    }
}
