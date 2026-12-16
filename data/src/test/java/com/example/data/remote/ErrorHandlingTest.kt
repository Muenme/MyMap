package com.example.data.remote

import com.example.data.auth.UnauthorizedException
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException

class ErrorHandlingTest {
    @Test
    fun `socket timeout maps to Timeout`() {
        assertEquals(DomainError.Timeout, SocketTimeoutException().toDomainError())
    }

    @Test
    fun `generic io failure maps to NoNetwork`() {
        assertEquals(DomainError.NoNetwork, IOException().toDomainError())
    }

    @Test
    fun `unauthorized exception maps to Unauthorized`() {
        assertEquals(DomainError.Unauthorized, UnauthorizedException().toDomainError())
    }

    @Test
    fun `unexpected exception maps to Unknown`() {
        assertEquals(DomainError.Unknown, IllegalStateException().toDomainError())
    }

    @Test
    fun `http 401 maps to Unauthorized`() {
        assertEquals(DomainError.Unauthorized, httpException(401).toDomainError())
    }

    @Test
    fun `http 404 maps to NotFound`() {
        assertEquals(DomainError.NotFound, httpException(404).toDomainError())
    }

    @Test
    fun `http 500 without json body maps to Server with null requestId`() {
        assertEquals(DomainError.Server(500, null), httpException(500, "Internal error").toDomainError())
    }

    @Test
    fun `http 503 with empty body maps to Server`() {
        assertEquals(DomainError.Server(503, null), httpException(503).toDomainError())
    }

    @Test
    fun `http 400 without error code maps to Unknown`() {
        assertEquals(DomainError.Unknown, httpException(400, "").toDomainError())
    }

    @Test
    fun `safeCall returns Success with block result`() {
        val result = runBlocking { safeCall { 42 } }
        assertEquals(DomainResult.Success(42), result)
    }

    @Test
    fun `safeCall maps IOException to NoNetwork`() {
        val result = runBlocking { safeCall<Int> { throw IOException() } }
        assertEquals(DomainResult.Failure(DomainError.NoNetwork), result)
    }

    @Test
    fun `safeCall maps unexpected exception to Unknown`() {
        val result = runBlocking { safeCall<Int> { throw IllegalStateException() } }
        assertEquals(DomainResult.Failure(DomainError.Unknown), result)
    }

    @Test
    fun `safeCall rethrows CancellationException`() {
        assertThrows(CancellationException::class.java) {
            runBlocking { safeCall<Int> { throw CancellationException("cancel") } }
        }
    }

    @Test
    fun `RADIUS_TOO_LARGE maps to InvalidInput with fixed message`() {
        val body = """{"error":{"code":"RADIUS_TOO_LARGE","message":"too big","request_id":null}}"""
        assertEquals(
            DomainError.InvalidInput("Радиус поиска слишком большой"),
            httpException(400, body).toDomainError(),
        )
    }

    @Test
    fun `VALIDATION_ERROR keeps server message`() {
        val body = """{"error":{"code":"VALIDATION_ERROR","message":"Текст пустой","request_id":null}}"""
        assertEquals(DomainError.InvalidInput("Текст пустой"), httpException(422, body).toDomainError())
    }

    @Test
    fun `VALIDATION_ERROR without message uses default text`() {
        val body = """{"error":{"code":"VALIDATION_ERROR","message":null,"request_id":null}}"""
        assertEquals(
            DomainError.InvalidInput("Проверьте введенные данные"),
            httpException(400, body).toDomainError(),
        )
    }

    @Test
    fun `500 takes request_id from body`() {
        val body = """{"error":{"code":"INTERNAL","message":"boom","request_id":"req-42"}}"""
        assertEquals(DomainError.Server(500, "req-42"), httpException(500, body).toDomainError())
    }

    @Test
    fun `500 with empty envelope has null requestId`() {
        assertEquals(DomainError.Server(500, null), httpException(500, "{}").toDomainError())
    }

    @Test
    fun `401 with error body still maps to Unauthorized`() {
        val body = """{"error":{"code":"UNAUTHORIZED","message":"no token","request_id":"req-1"}}"""
        assertEquals(DomainError.Unauthorized, httpException(401, body).toDomainError())
    }
}
