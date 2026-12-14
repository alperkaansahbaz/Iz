package com.bil403.iz.di

import com.bil403.iz.BuildConfig
import com.bil403.iz.data.remote.AuthInterceptor
import com.bil403.iz.data.remote.SecureDns
import com.bil403.iz.data.remote.TmdbApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Ağ katmanı (Hafta 6, slayt 28: @Provides ile Retrofit ve OkHttp).
 * Bu sınıfların kaynak koduna dokunamayız, başlarına @Inject yazamayız: Builder ile kurulurlar.
 * O yüzden nasıl kurulacaklarını burada tarif ediyoruz. Bir fonksiyon parametre olarak başka
 * bir nesne isterse Hilt onu üreten diğer @Provides'ı bulup bağlar (zincirleme enjeksiyon).
 *
 * Eskiden bu iş RetrofitClient adlı bir object'teydi (Hafta 5: Singleton). Artık tekliği @Singleton sağlıyor.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /** Şifreli DNS'li temel istemci. TMDB Türkiye'de DNS'te engelli, DoH ile adres güvenli sorulur. */
    @Provides
    @Singleton
    @ImageClient
    fun provideImageClient(): OkHttpClient {
        val bootstrap = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .build()
        return bootstrap.newBuilder()
            .dns(SecureDns(bootstrap))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    /** Temel istemcinin kopyası + token. newBuilder: bağlantı havuzu ve DNS ayarı paylaşılır. */
    @Provides
    @Singleton
    @ApiClient
    fun provideApiClient(@ImageClient base: OkHttpClient): OkHttpClient =
        base.newBuilder()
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

    /** retrofit.create(...) arayüzü çalışma anında üretir: bunun da başına @Inject yazılamaz. */
    @Provides
    @Singleton
    fun provideTmdbApi(@ApiClient client: OkHttpClient): TmdbApiService =
        Retrofit.Builder()
            .baseUrl(TmdbApiService.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmdbApiService::class.java)
}
