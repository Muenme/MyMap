package com.example.data.auth

import com.example.data.remote.SupabaseAuthApi
import com.example.data.remote.dto.AuthTokenResponse
import com.example.data.remote.dto.RefreshRequest
import com.example.data.remote.dto.SignupData
import com.example.data.remote.dto.SignupRequest
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Управляет сессией: анонимный вход, обновление токена, сохранение. */
class SessionManager(
    private val authApi: SupabaseAuthApi,
    private val storage: TokenStorage,
    private val apiKey: String,
) {
    private val mutex = Mutex()

    /** Текущий access-токен. Если сессии нет, создает анонимную. */
    suspend fun accessToken(): String =
        mutex.withLock {
            storage.accessToken ?: signUp()
        }

    /**
     * Вызывается после 401 с токеном [failedToken].
     * Возвращает новый токен или null, если сессию восстановить не удалось.
     */
    suspend fun recover(failedToken: String): String? =
        mutex.withLock {
            val current = storage.accessToken
            // Другой запрос уже обновил токен, повторно обращаться не нужно.
            if (current != null && current != failedToken) return@withLock current

            val refreshed =
                storage.refreshToken?.let { token ->
                    runCatching {
                        authApi.refresh(apiKey, "refresh_token", RefreshRequest(token))
                    }.getOrNull()
                }
            if (refreshed != null) {
                save(refreshed)
                refreshed.accessToken
            } else {
                runCatching { signUp() }.getOrNull()
            }
        }

    private suspend fun signUp(): String {
        val tokens = authApi.signup(apiKey, SignupRequest(SignupData(storage.deviceId)))
        save(tokens)
        return tokens.accessToken
    }

    private fun save(tokens: AuthTokenResponse) {
        storage.accessToken = tokens.accessToken
        storage.refreshToken = tokens.refreshToken
    }
}
