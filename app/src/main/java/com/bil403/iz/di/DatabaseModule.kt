package com.bil403.iz.di

import android.content.Context
import androidx.room.Room
import com.bil403.iz.data.local.IzDatabase
import com.bil403.iz.data.local.MIGRATION_1_2
import com.bil403.iz.data.local.MIGRATION_2_3
import com.bil403.iz.data.local.MIGRATION_3_4
import com.bil403.iz.data.local.MIGRATION_4_5
import com.bil403.iz.data.local.MIGRATION_5_6
import com.bil403.iz.data.local.dao.DemoDao
import com.bil403.iz.data.local.dao.DiaryDao
import com.bil403.iz.data.local.dao.LibraryDao
import com.bil403.iz.data.local.dao.ListDao
import com.bil403.iz.data.local.dao.MovieDao
import com.bil403.iz.data.local.dao.SearchHistoryDao
import com.bil403.iz.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Yerel veritabanı (Hafta 6, slayt 30).
 * Hafta 4'te tekliği elle sağlıyorduk (@Volatile + synchronized ile getInstance). Artık @Singleton
 * sayesinde Hilt veritabanını bir kez kurar ve herkese aynı örneği verir.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /** @ApplicationContext: yanlışlıkla Activity verilip bellek sızıntısı olmasın diye Hilt'in niteleyicisi. */
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): IzDatabase =
        Room.databaseBuilder(context, IzDatabase::class.java, "iz.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
            .build()

    // DAO'larda @Singleton yok: veritabanı zaten tek, db.movieDao() her seferinde aynı DAO'yu döner.
    @Provides fun provideMovieDao(db: IzDatabase): MovieDao = db.movieDao()
    @Provides fun provideLibraryDao(db: IzDatabase): LibraryDao = db.libraryDao()
    @Provides fun provideDiaryDao(db: IzDatabase): DiaryDao = db.diaryDao()
    @Provides fun provideDemoDao(db: IzDatabase): DemoDao = db.demoDao()
    @Provides fun provideSearchHistoryDao(db: IzDatabase): SearchHistoryDao = db.searchHistoryDao()
    @Provides fun provideUserDao(db: IzDatabase): UserDao = db.userDao()
    @Provides fun provideListDao(db: IzDatabase): ListDao = db.listDao()
}
