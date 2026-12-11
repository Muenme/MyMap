package com.example.domain.usecase

import com.example.domain.model.DomainResult
import com.example.domain.model.NearbyPoints
import com.example.domain.model.PointType
import com.example.domain.model.SearchRadius
import com.example.domain.repository.LocationProvider
import com.example.domain.repository.PointRepository

/** Режим отчаяния: ближайшие туалеты в радиусе 500 м от текущей позиции. */
class EmergencyToiletUseCase(
    private val locationProvider: LocationProvider,
    private val pointRepository: PointRepository,
) {
    suspend operator fun invoke(): DomainResult<NearbyPoints> {
        val location =
            when (val result = locationProvider.currentLocation()) {
                is DomainResult.Failure -> return result
                is DomainResult.Success -> result.data
            }

        return when (val result = pointRepository.nearby(location, SearchRadius(SearchRadius.DEFAULT))) {
            is DomainResult.Failure -> result
            is DomainResult.Success ->
                DomainResult.Success(
                    NearbyPoints(
                        points =
                            result.data.points
                                .filter { it.type == PointType.TOILET }
                                .sortedBy { it.distanceMeters },
                        isFromCache = result.data.isFromCache,
                    ),
                )
        }
    }
}
