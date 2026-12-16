package com.example.di

import com.example.domain.repository.LocationProvider
import com.example.domain.repository.PointRepository
import com.example.domain.repository.SearchRepository
import com.example.domain.usecase.EmergencyToiletUseCase
import com.example.domain.usecase.LoadMapPointsUseCase
import com.example.domain.usecase.SearchPointsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Собирает use cases из интерфейсов репозиториев. */
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Provides
    fun provideSearchPointsUseCase(
        searchRepository: SearchRepository,
        pointRepository: PointRepository,
    ): SearchPointsUseCase = SearchPointsUseCase(searchRepository, pointRepository)

    @Provides
    fun provideEmergencyToiletUseCase(
        locationProvider: LocationProvider,
        pointRepository: PointRepository,
    ): EmergencyToiletUseCase = EmergencyToiletUseCase(locationProvider, pointRepository)

    @Provides
    fun provideLoadMapPointsUseCase(
        pointRepository: PointRepository,
    ): LoadMapPointsUseCase = LoadMapPointsUseCase(pointRepository)
}
