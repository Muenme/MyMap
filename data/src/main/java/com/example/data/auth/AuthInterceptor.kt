package com.example.data.auth

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

/**
 * Добавляет Bearer-токен. При 401 обновляет сессию и повторяет запрос один раз.
 * runBlocking здесь допустим: OkHttp работает в своих потоках.
 */
class AuthInterceptor(private val session: SessionManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { session.accessToken() }
        val response = chain.proceed(chain.request().withBearer(token))
        if (response.code != HTTP_UNAUTHORIZED) return response

        response.close()
        val fresh = runBlocking { session.recover(token) } ?: throw UnauthorizedException()
        return chain.proceed(chain.request().withBearer(fresh))
    }

    private fun Request.withBearer(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()

    private companion object {
        const val HTTP_UNAUTHORIZED = 401
    }
}