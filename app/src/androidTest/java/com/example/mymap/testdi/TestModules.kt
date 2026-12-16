package com.example.mymap.testdi

import com.example.di.LocationModule
import com.example.di.NetworkModule
import com.example.domain.repository.LocationProvider
import com.example.domain.repository.PointRepository
import com.example.domain.repository.SearchRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn

/** Вместо GPS: позиция и ошибки задаются через [UiTestState]. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [LocationModule::class])
object FakeLocationModule {
    @Provides
    fun provideLocationProvider(): LocationProvider = UiFakeLocationProvider()
}

/** Вместо сети и Supabase: репозитории отдают ответы из [UiTestState]. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [NetworkModule::class])
object FakeNetworkModule {
    @Provides
    fun providePointRepository(): PointRepository = UiFakePointRepository()

    @Provides
    fun provideSearchRepository(): SearchRepository = UiFakeSearchRepository()
}
