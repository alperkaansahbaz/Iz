package com.bil403.iz.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Hafta 6, slayt 38: CoroutineDispatcher enjeksiyonu.
 * Kodun içine Dispatchers.IO yazılırsa test gerçek arka plan thread'ine geçer ve zamanlaması
 * tutarsızlaşır. Dışarıdan verilince testte yerine test dispatcher'ı takılır.
 */
@Module
@InstallIn(SingletonComponent::class)
object DispatcherModule {

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @DefaultDispatcher
    fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default
}
