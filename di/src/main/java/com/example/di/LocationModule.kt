package com.example.di

import android.content.Context
import com.example.data.location.FusedLocationProvider
import com.example.domain.repository.LocationProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Привязка геопозиции: реальный GPS через Fused Location Provider. */
@Module
@InstallIn(SingletonComponent::class)
object LocationModule {
    @Provides
    @Singleton
    fun provideLocationProvider(
        @ApplicationContext context: Context,
    ): LocationProvider = FusedLocationProvider(context)
}
