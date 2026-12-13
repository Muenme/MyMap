package com.example.domain.model

/** Результат операции: либо данные, либо ошибка домена. */
sealed interface DomainResult<out T> {
    data class Success<out T>(
        val data: T,
    ) : DomainResult<T>

    data class Failure(
        val error: DomainError,
    ) : DomainResult<Nothing>
}
