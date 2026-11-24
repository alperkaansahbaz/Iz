package com.bil403.iz

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import com.bil403.iz.data.remote.RetrofitClient
import com.bil403.iz.di.AppContainer

/**
 * Uygulamanın ilk oluşturulan nesnesi (Manifest'teki android:name=".IzApplication").
 *
 * Activity'ler ekran döndürüldüğünde yok edilip yeniden kurulur, Application ise
 * uygulama süreci yaşadığı sürece TEK örnek olarak kalır. Bu yüzden veritabanı ve
 * Retrofit gibi "ağır" nesneleri tutan AppContainer burada oluşturulur.
 */
class IzApplication : Application(), SingletonImageLoader.Factory {

    /** Dışarıdan okunabilir, ama sadece bu sınıf atayabilir (kapsülleme). */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // Activity context'i DEĞİL, Application context'i veriyoruz:
        // Activity'yi tutan uzun ömürlü bir nesne bellek sızıntısıdır (Hafta 3, Memory Leak tuzağı).
        container = AppContainer(applicationContext)
    }

    /** Posterler de şifreli DNS'li istemciyle iner. Bu istemci token taşımaz. */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { RetrofitClient.baseHttpClient })) }
            .crossfade(true)
            .build()
}
