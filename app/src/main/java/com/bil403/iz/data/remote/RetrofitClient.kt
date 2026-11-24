package com.bil403.iz.data.remote

import com.bil403.iz.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Ağ istemcileri (Hafta 5: Singleton Pattern).
 *  - object : thread-safe tek örnek.
 *  - by lazy: nesne uygulama açılırken değil, ilk ihtiyaç anında kurulur.
 */
object RetrofitClient {

    /**
     * Token TAŞIMAYAN temel istemci. Posterler de bununla iner:
     * kimlik bilgisi sadece API'ye gitmeli, görsel sunucusuna değil.
     */
    val baseHttpClient: OkHttpClient by lazy {
        val bootstrap = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .build()
        bootstrap.newBuilder()
            .dns(SecureDns(bootstrap))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val apiHttpClient: OkHttpClient by lazy {
        baseHttpClient.newBuilder()
            .addInterceptor(AuthInterceptor(BuildConfig.TMDB_TOKEN))
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BASIC
                            redactHeader("Authorization")   // Token Logcat'te asla görünmez
                        },
                    )
                }
            }
            .build()
    }

    val api: TmdbApiService by lazy {
        Retrofit.Builder()
            .baseUrl(TmdbApiService.BASE_URL)
            .client(apiHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmdbApiService::class.java)
    }
}
