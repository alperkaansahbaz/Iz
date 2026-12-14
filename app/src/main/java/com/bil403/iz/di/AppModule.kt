package com.bil403.iz.di

import android.content.Context
import android.content.res.AssetManager
import com.bil403.iz.BuildConfig
import com.bil403.iz.data.repository.DemoRepositoryImpl
import com.bil403.iz.data.security.PasswordHasher
import com.bil403.iz.domain.repository.DemoRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Provider

/** Kalan küçük tarifler: kurucusu ayar alan ya da koşula bağlı nesneler. */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /** Gerçek uygulamada 120.000 yineleme. Testler kendi PasswordHasher'ını daha az yinelemeyle kurar. */
    @Provides
    fun providePasswordHasher(): PasswordHasher = PasswordHasher()

    /** Demo verisi uygulamanın içindeki JSON'dan okunur. */
    @Provides
    fun provideAssets(@ApplicationContext context: Context): AssetManager = context.assets

    /**
     * Yayın derlemesinde null: demo menüsü hiç görünmez.
     * Provider: nesne yalnızca gerçekten istenirse (debug'da) üretilir.
     */
    @Provides
    fun provideDemoRepository(impl: Provider<DemoRepositoryImpl>): DemoRepository? =
        if (BuildConfig.DEBUG) impl.get() else null
}
