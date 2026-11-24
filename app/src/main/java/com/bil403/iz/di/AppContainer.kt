package com.bil403.iz.di

import android.content.Context

/**
 * Elle bağımlılık enjeksiyonu (Hafta 3: "Bağımlılıkların Yönetimi ve Enjeksiyon Temeli").
 *
 * Sınıflar bağımlılıklarını kendileri yaratmaz (ör. ViewModel içinde `Room.databaseBuilder()`
 * çağırmak YASAK). Hepsi burada bir kez üretilir ve ihtiyaç duyanlara dışarıdan verilir.
 *
 * Adım 2'de doldurulacak:
 *  - IzDatabase (Singleton, Hafta 4)
 *  - TmdbApiService / Retrofit (Singleton, Hafta 5)
 *  - MovieRepository (arayüz → Impl, Hafta 4)
 *
 * Hilt haftası geldiğinde bu sınıfın görevini Hilt modülleri devralacak.
 */
class AppContainer(private val context: Context)
