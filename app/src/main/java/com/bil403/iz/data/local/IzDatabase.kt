package com.bil403.iz.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.bil403.iz.data.local.dao.MovieDao
import com.bil403.iz.data.local.entity.FeedEntryEntity
import com.bil403.iz.data.local.entity.GenreEntity
import com.bil403.iz.data.local.entity.MovieEntity

/** Veritabanının tek örneği (Hafta 4: Singleton Database). Şema app/schemas altına yazılır. */
@Database(
    entities = [MovieEntity::class, FeedEntryEntity::class, GenreEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class IzDatabase : RoomDatabase() {

    abstract fun movieDao(): MovieDao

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
                ).build().also { instance = it }
            }
    }
}
