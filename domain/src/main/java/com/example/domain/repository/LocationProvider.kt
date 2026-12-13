package com.example.domain.repository

import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint

/** Текущая позиция пользователя. Реализация появится на шаге с GPS. */
interface LocationProvider {
    /** Возвращает [com.example.domain.model.DomainError.LocationUnavailable], если позиции нет. */
    suspend fun currentLocation(): DomainResult<GeoPoint>
}
