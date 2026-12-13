package com.example.domain.model

/** Радиус поиска в метрах. Вне диапазона создать нельзя. */
@JvmInline
value class SearchRadius(
    val meters: Int,
) {
    init {
        require(meters in MIN..MAX) { "Radius must be in $MIN..$MAX, was $meters" }
    }

    companion object {
        const val MIN = 100
        const val MAX = 5000
        const val DEFAULT = 500
    }
}
