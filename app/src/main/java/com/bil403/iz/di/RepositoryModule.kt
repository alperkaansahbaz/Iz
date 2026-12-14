package com.bil403.iz.di

import com.bil403.iz.data.network.ConnectivityNetworkMonitor
import com.bil403.iz.data.repository.AccountRepositoryImpl
import com.bil403.iz.data.repository.BrowseRepositoryImpl
import com.bil403.iz.data.repository.CacheRepositoryImpl
import com.bil403.iz.data.repository.DiaryRepositoryImpl
import com.bil403.iz.data.repository.LibraryRepositoryImpl
import com.bil403.iz.data.repository.ListRepositoryImpl
import com.bil403.iz.data.repository.MovieRepositoryImpl
import com.bil403.iz.data.repository.SearchHistoryRepositoryImpl
import com.bil403.iz.data.repository.SettingsRepositoryImpl
import com.bil403.iz.domain.repository.AccountRepository
import com.bil403.iz.domain.repository.BrowseRepository
import com.bil403.iz.domain.repository.CacheRepository
import com.bil403.iz.domain.repository.DiaryRepository
import com.bil403.iz.domain.repository.LibraryRepository
import com.bil403.iz.domain.repository.ListRepository
import com.bil403.iz.domain.repository.MovieRepository
import com.bil403.iz.domain.repository.NetworkMonitor
import com.bil403.iz.domain.repository.SearchHistoryRepository
import com.bil403.iz.domain.repository.SessionProvider
import com.bil403.iz.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Arayüz → somut sınıf eşleşmeleri (Hafta 6, slayt 32: @Binds).
 * ViewModel MovieRepository ister; Hilt ona MovieRepositoryImpl verir (DIP: üst katman yalnızca
 * arayüzü tanır). Somut sınıflar kendi kurucularında @Inject taşıdığı için burada gövde yok:
 * @Binds soyuttur, @Provides gibi ekstra fabrika kodu üretmez.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds abstract fun bindMovieRepository(impl: MovieRepositoryImpl): MovieRepository
    @Binds abstract fun bindLibraryRepository(impl: LibraryRepositoryImpl): LibraryRepository
    @Binds abstract fun bindDiaryRepository(impl: DiaryRepositoryImpl): DiaryRepository
    @Binds abstract fun bindListRepository(impl: ListRepositoryImpl): ListRepository
    @Binds abstract fun bindBrowseRepository(impl: BrowseRepositoryImpl): BrowseRepository
    @Binds abstract fun bindSearchHistoryRepository(impl: SearchHistoryRepositoryImpl): SearchHistoryRepository
    @Binds abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
    @Binds abstract fun bindCacheRepository(impl: CacheRepositoryImpl): CacheRepository
    @Binds abstract fun bindNetworkMonitor(impl: ConnectivityNetworkMonitor): NetworkMonitor

    // Tek nesne, iki rol: ekranlara hesap işlemleri, diğer depolara oturum bilgisi.
    // AccountRepositoryImpl @Singleton olduğu için ikisi de AYNI örneği alır.
    @Binds abstract fun bindAccountRepository(impl: AccountRepositoryImpl): AccountRepository
    @Binds abstract fun bindSessionProvider(impl: AccountRepositoryImpl): SessionProvider
}
