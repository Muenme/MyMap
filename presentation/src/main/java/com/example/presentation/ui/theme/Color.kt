package com.example.presentation.ui.theme

import androidx.compose.ui.graphics.Color

val OnMapMarker = Color(0xFFFFFFFF)

// Бренд, раздел 1.1
val Primary = Color(0xFF2E7D32)
val PrimaryDark = Color(0xFF1B5E20)
val PrimaryLight = Color(0xFFA5D6A7)
val Secondary = Color(0xFF0288D1)
val SecondaryDark = Color(0xFF01579B)
val SecondaryLight = Color(0xFF81D4FA)

// Семантические, раздел 1.2
val StatusSuccess = Color(0xFF388E3C)
val StatusWarning = Color(0xFFF57C00)
val StatusError = Color(0xFFD32F2F)
val StatusInfo = Color(0xFF1976D2)

// Светлая тема, раздел 1.3
val LightBackground = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFF5F5F5)
val LightSurfaceVariant = Color(0xFFEEEEEE)
val LightOnBackground = Color(0xFF1A1A1A)
val LightOnSurface = Color(0xFF212121)
val LightTextSecondary = Color(0xFF5F6368)
val LightDivider = Color(0xFFE0E0E0)
val LightDisabled = Color(0xFFBDBDBD)

// Темная тема, раздел 1.4
val DarkBackground = Color(0xFF121212)
val DarkSurface = Color(0xFF1E1E1E)
val DarkSurfaceVariant = Color(0xFF2A2A2A)
val DarkOnBackground = Color(0xFFF5F5F5)
val DarkOnSurface = Color(0xFFE0E0E0)
val DarkTextSecondary = Color(0xFFB0B0B0)
val DarkDivider = Color(0xFF333333)
val DarkDisabled = Color(0xFF555555)

/** Основной цвет в темной теме. Не из макета, см. раздел «Предварительные проверки». */
val DarkPrimary = Color(0xFF81C784)

/** Цвета точек на карте, раздел 1.5: пары Light и Dark. */
object MapColors {
    val ToiletLight = Color(0xFF0288D1)
    val ToiletDark = Color(0xFF4FC3F7)
    val BenchLight = Color(0xFF388E3C)
    val BenchDark = Color(0xFF81C784)
    val TrashLight = Color(0xFF757575)
    val TrashDark = Color(0xFFBDBDBD)
    val WaterLight = Color(0xFF0097A7)
    val WaterDark = Color(0xFF4DD0E1)
    val ChangingTableLight = Color(0xFF7B1FA2)
    val ChangingTableDark = Color(0xFFCE93D8)
    val RampLight = Color(0xFFF57C00)
    val RampDark = Color(0xFFFFB74D)
}
