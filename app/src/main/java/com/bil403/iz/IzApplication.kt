package com.bil403.iz

import android.app.Application
import com.bil403.iz.di.AppContainer

/**
 * Uygulamanın ilk oluşturulan nesnesi (Manifest'teki android:name=".IzApplication").
 *
 * Activity'ler ekran döndürüldüğünde yok edilip yeniden kurulur, Application ise
 * uygulama süreci yaşadığı sürece TEK örnek olarak kalır. Bu yüzden veritabanı ve
 * Retrofit gibi "ağır" nesneleri tutan AppContainer burada oluşturulur.
 */
class IzApplication : Application() {

    /** Dışarıdan okunabilir, ama sadece bu sınıf atayabilir (kapsülleme). */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // Activity context'i DEĞİL, Application context'i veriyoruz:
        // Activity'yi tutan uzun ömürlü bir nesne bellek sızıntısıdır (Hafta 3, Memory Leak tuzağı).
        container = AppContainer(applicationContext)
    }
}
