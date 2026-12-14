package com.bil403.iz.di

import javax.inject.Qualifier

// =============================================================================
// Niteleyiciler (Hafta 6: @Qualifier). Hilt nesneleri TİPİNE göre eşleştirir. Aynı tipten
// iki sağlayıcı olunca (iki OkHttpClient, iki CoroutineDispatcher) hangisinin istendiğini
// bu etiketler söyler. Etiket yoksa derleme DuplicateBindings hatasıyla durur.
// =============================================================================

/** Disk ve ağ işleri için iş parçacığı havuzu (Dispatchers.IO). */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

/** İşlemciyi yoran hesaplar için havuz (Dispatchers.Default): istatistik, şifre özeti. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DefaultDispatcher

/** Token TAŞIMAYAN istemci. Posterler bununla iner: kimlik bilgisi görsel sunucusuna gitmez. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ImageClient

/** TMDB API istemcisi: her isteğe token ekler. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApiClient
