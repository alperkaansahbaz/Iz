package com.bil403.iz

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import com.bil403.iz.di.ImageClient
import dagger.hilt.android.HiltAndroidApp
import okhttp3.OkHttpClient
import javax.inject.Inject

/**
 * Uygulamanın ilk oluşturulan nesnesi (Manifest'teki android:name=".IzApplication").
 *
 * @HiltAndroidApp (Hafta 6): uygulama açıldığı an, henüz hiçbir ekran yokken Hilt'in
 * SingletonComponent'ini kurar. Veritabanı, Retrofit ve depolar oradan dağıtılır.
 */
@HiltAndroidApp
class IzApplication : Application(), SingletonImageLoader.Factory {

    /**
     * Field injection (Hafta 6, slayt 8): Application'ın kurucusunu biz değil Android çağırır,
     * o yüzden bağımlılık kurucuya değil alana verilir. super.onCreate() içinde doldurulur.
     */
    @Inject
    @field:ImageClient
    lateinit var imageHttpClient: OkHttpClient

    /** Posterler de şifreli DNS'li istemciyle iner. Bu istemci token taşımaz. */
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { imageHttpClient })) }
            .crossfade(true)
            .build()
}
