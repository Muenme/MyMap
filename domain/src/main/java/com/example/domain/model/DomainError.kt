package com.example.domain.model

/** Ошибки, которые понимает domain. Сетевые коды и тексты сюда не попадают. */
sealed interface DomainError {
    /** Нет сети или сервер недоступен. */
    data object NoNetwork : DomainError

    /** Превышено время ожидания. */
    data object Timeout : DomainError

    /** Токен не принят или не удалось обновить сессию. */
    data object Unauthorized : DomainError

    /** Ошибка ввода: VALIDATION_ERROR или RADIUS_TOO_LARGE. */
    data class InvalidInput(
        val message: String,
    ) : DomainError

    /** Ошибка на стороне сервера. [requestId] нужен для поиска в логах. */
    data class Server(
        val httpCode: Int,
        val requestId: String?,
    ) : DomainError

    /** Объект не найден. */
    data object NotFound : DomainError

    /** Все остальное. */
    data object Unknown : DomainError

    /** Нет доступа к геопозиции: разрешение не выдано или GPS выключен. */
    data object LocationUnavailable : DomainError
}
