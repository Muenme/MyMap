package com.example.domain.model

/** Текст запроса. Пустой или слишком длинный текст не создается. */
@JvmInline
value class SearchText(val value: String) {
    companion object {
        const val MAX_LENGTH = 500

        /** Возвращает null, если текст пустой или длиннее 500 символов. */
        fun from(raw: String): SearchText? =
            if (raw.isNotBlank() && raw.length <= MAX_LENGTH) SearchText(raw) else null
    }
}