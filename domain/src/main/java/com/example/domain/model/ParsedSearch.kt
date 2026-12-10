package com.example.domain.model

/**
 * Разобранный запрос пользователя.
 * [isFallback] = true означает, что запрос не распознан: показываем обычный поиск.
 * [isLlmLimited] = true означает, что дневная квота ИИ исчерпана: результат правил все равно есть.
 * Поле `source` с сервера сюда не переносим, в UI оно не нужно.
 */
data class ParsedSearch(
    val type: PointType?,
    val attributes: Set<PointAttribute>,
    val radius: SearchRadius,
    val isFallback: Boolean,
    val isLlmLimited: Boolean,
)
