package com.example.presentation.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.example.presentation.ui.theme.DarkPrimary
import com.example.presentation.ui.theme.Primary
import kotlinx.coroutines.delay

/** Заставка: звезда появляется с пружинкой и крутится. Через пару секунд вызывается onFinished. */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (isSystemInDarkTheme()) DarkPrimary else Primary

    val spin = rememberInfiniteTransition(label = "splashSpin")
    val angle by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 2000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "splashAngle",
    )

    val pop = remember { Animatable(0.2f) }
    LaunchedEffect(Unit) {
        pop.animateTo(
            targetValue = 1f,
            animationSpec =
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
        )
        delay(1200)
        onFinished()
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(160.dp)) {
            val s = size.minDimension
            scale(scale = pop.value) {
                rotate(degrees = angle) {
                    // Обычный квадрат со скруглением
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(s * 0.125f, s * 0.125f),
                        size = Size(s * 0.75f, s * 0.75f),
                        cornerRadius = CornerRadius(s * 0.10f),
                    )
                    // Тот же квадрат, повернутый на 45°: дает четыре вершины по осям
                    rotate(degrees = 45f) {
                        drawRoundRect(
                            color = accent,
                            topLeft = Offset(s * 0.145f, s * 0.145f),
                            size = Size(s * 0.71f, s * 0.71f),
                            cornerRadius = CornerRadius(s * 0.08f),
                        )
                    }
                }
            }
        }
    }
}
