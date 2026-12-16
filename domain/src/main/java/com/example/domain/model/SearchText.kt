package com.example.domain.model

/**
 * Текст запроса. Пробелы по краям убираются (trim).
 * Пустой текст или текст длиннее 500 символов после trim не создается.
 */
@JvmInline
value class SearchText(
    val value: String,
) {
    companion object {
        const val MAX_LENGTH = 500

        /** Возвращает null, если текст пустой или длиннее 500 символов после trim(). */
        fun from(raw: String): SearchText? {
            val trimmed = raw.trim()
            return if (trimmed.isNotEmpty() && trimmed.length <= MAX_LENGTH) SearchText(trimmed) else null
        }
    }
}
