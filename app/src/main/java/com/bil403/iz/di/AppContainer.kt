package com.bil403.iz.di

import android.content.Context
import com.bil403.iz.BuildConfig
import com.bil403.iz.data.local.IzDatabase
import com.bil403.iz.data.network.ConnectivityNetworkMonitor
import com.bil403.iz.data.remote.RetrofitClient
import com.bil403.iz.data.repository.AccountRepositoryImpl
import com.bil403.iz.data.repository.BrowseRepositoryImpl
import com.bil403.iz.data.repository.CacheRepositoryImpl
import com.bil403.iz.data.repository.DemoRepositoryImpl
import com.bil403.iz.data.repository.DiaryRepositoryImpl
import com.bil403.iz.data.repository.LibraryRepositoryImpl
import com.bil403.iz.data.repository.ListRepositoryImpl
import com.bil403.iz.data.repository.MovieRepositoryImpl
import com.bil403.iz.data.repository.SearchHistoryRepositoryImpl
import com.bil403.iz.data.repository.SettingsRepositoryImpl
import com.bil403.iz.domain.repository.AccountRepository
import com.bil403.iz.domain.repository.BrowseRepository
import com.bil403.iz.domain.repository.CacheRepository
import com.bil403.iz.domain.repository.DemoRepository
import com.bil403.iz.domain.repository.DiaryRepository
import com.bil403.iz.domain.repository.LibraryRepository
import com.bil403.iz.domain.repository.ListRepository
import com.bil403.iz.domain.repository.MovieRepository
import com.bil403.iz.domain.repository.NetworkMonitor
import com.bil403.iz.domain.repository.SearchHistoryRepository
import com.bil403.iz.domain.repository.SettingsRepository

/**
 * Elle bağımlılık enjeksiyonu (Hafta 3: "Bağımlılıkların Yönetimi ve Enjeksiyon Temeli").
 *
 * Sınıflar bağımlılıklarını kendileri yaratmaz. Hepsi burada bir kez üretilir ve
 * ihtiyaç duyanlara dışarıdan verilir. Dışarı açılan tip somut Impl değil, arayüzdür.
 */
class AppContainer(context: Context) {

    private val database by lazy { IzDatabase.getInstance(context) }

    /** Tek nesne, iki rol: ekranlara hesap işlemleri, diğer depolara oturum bilgisi. */
    private val accounts by lazy { AccountRepositoryImpl(database.userDao()) }

    val accountRepository: AccountRepository get() = accounts

    val networkMonitor: NetworkMonitor by lazy { ConnectivityNetworkMonitor(context) }

    val movieRepository: MovieRepository by lazy {
        MovieRepositoryImpl(api = RetrofitClient.api, movieDao = database.movieDao())
    }

    val libraryRepository: LibraryRepository by lazy {
        LibraryRepositoryImpl(libraryDao = database.libraryDao(), session = accounts)
    }

    val diaryRepository: DiaryRepository by lazy {
        DiaryRepositoryImpl(diaryDao = database.diaryDao(), session = accounts)
    }

    val listRepository: ListRepository by lazy {
        ListRepositoryImpl(listDao = database.listDao(), session = accounts)
    }

    val browseRepository: BrowseRepository by lazy { BrowseRepositoryImpl(RetrofitClient.api) }

    val searchHistoryRepository: SearchHistoryRepository by lazy {
        SearchHistoryRepositoryImpl(dao = database.searchHistoryDao(), session = accounts)
    }

    val settingsRepository: SettingsRepository by lazy { SettingsRepositoryImpl(context) }

    val cacheRepository: CacheRepository by lazy { CacheRepositoryImpl(context, database.movieDao()) }

    /** Yayın derlemesinde null: demo menüsü hiç görünmez. */
    val demoRepository: DemoRepository? by lazy {
        if (BuildConfig.DEBUG) DemoRepositoryImpl(context.assets, database.demoDao(), accounts) else null
    }
}
