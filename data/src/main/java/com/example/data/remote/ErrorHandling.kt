package com.example.data.remote

import com.example.data.auth.UnauthorizedException
import com.example.data.remote.dto.ErrorEnvelope
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

private val gson = Gson()

/** Единое преобразование исключений в ошибки домена. */
fun Throwable.toDomainError(): DomainError =
    when (this) {
        is UnauthorizedException -> DomainError.Unauthorized
        is SocketTimeoutException -> DomainError.Timeout
        is IOException -> DomainError.NoNetwork
        is HttpException -> mapHttp(code(), response()?.errorBody()?.string())
        else -> DomainError.Unknown
    }

/** Выполняет запрос и возвращает [DomainResult] вместо исключения. */
suspend fun <T> safeCall(block: suspend () -> T): DomainResult<T> =
    try {
        DomainResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        DomainResult.Failure(e.toDomainError())
    }

private fun mapHttp(
    status: Int,
    body: String?,
): DomainError {
    val apiError = runCatching { gson.fromJson(body, ErrorEnvelope::class.java)?.error }.getOrNull()
    return when {
        status == 401 -> DomainError.Unauthorized
        status == 404 -> DomainError.NotFound
        apiError?.code == "RADIUS_TOO_LARGE" -> DomainError.InvalidInput("Радиус поиска слишком большой")
        apiError?.code == "VALIDATION_ERROR" ->
            DomainError.InvalidInput(apiError?.message ?: "Проверьте введенные данные")
        status >= 500 -> DomainError.Server(status, apiError?.requestId)
        else -> DomainError.Unknown
    }
}
