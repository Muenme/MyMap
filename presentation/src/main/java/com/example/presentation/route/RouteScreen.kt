package com.example.presentation.route

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

private val RouteBlue = Color(0xFF0288D1)
private val RouteGreen = Color(0xFF2E7D32)
private val RouteRed = Color(0xFFD32F2F)

/** Точка на макете маршрута: старт, промежуточная, финиш. Координаты в долях области (0f..1f). */
private data class RoutePoint(
    val x: Float,
    val y: Float,
    val color: Color,
)

private val RoutePoints =
    listOf(
        RoutePoint(0.00f, 1.00f, RouteGreen),
        RoutePoint(0.56f, 0.37f, RouteBlue),
        RoutePoint(1.00f, 0.00f, RouteRed),
    )

/**
 * Экран «Маршрут». destination: название выбранной точки, null если точка не выбрана.
 * onSelectPointClick: переход на вкладку «Поиск», чтобы выбрать точку.
 * onStartNavigationClick: переход на экран карты. Без запросов к серверу (MVP).
 */
@Composable
fun RouteScreen(
    destination: String? = null,
    onBack: (() -> Unit)? = null,
    onSelectPointClick: () -> Unit,
    onStartNavigationClick: () -> Unit,
) {
    val modes = listOf("С коляской", "Без коляски")
    var mode by rememberSaveable { mutableStateOf(modes.first()) }
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                    )
                }
            }
            Text(
                text = "Комфорт-маршрут",
                style = MaterialTheme.typography.headlineMedium,
            )
        }

        Spacer(Modifier.height(16.dp))
        RouteField(label = "Откуда:", value = "Мое местоположение")
        Spacer(Modifier.height(12.dp))
        RouteField(label = "Куда:", value = destination ?: "Не выбрано")
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("$mode ▼")
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    modes.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item) },
                            onClick = {
                                mode = item
                                menuExpanded = false
                            },
                        )
                    }
                }
            }
            Button(onClick = {}, modifier = Modifier.weight(1f)) {
                Text("Построить")
            }
        }

        Spacer(Modifier.height(16.dp))
        RoutePreview(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
        )

        Spacer(Modifier.height(24.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (destination != null) {
                    Text(
                        text = "Маршрут до выбранной точки: $destination",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                } else {
                    Text(
                        text = "Точка не выбрана",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                android.util.Log.d("MyMapNav", "click, destination=$destination")
                if (destination == null) onSelectPointClick() else onStartNavigationClick()
            },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RouteBlue),
        ) {
            Text(if (destination == null) "Выбрать точку" else "Начать навигацию")
        }
    }
}

@Composable
private fun RouteField(
    label: String,
    value: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(6.dp))
        Text(text = value, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun RoutePreview(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        // Внутренний отступ, чтобы кружки с обводкой не обрезались по краям
        val inset = 24.dp.toPx()
        val areaWidth = size.width - inset * 2
        val areaHeight = size.height - inset * 2
        val points =
            RoutePoints.map {
                Offset(inset + it.x * areaWidth, inset + it.y * areaHeight)
            }

        val path = Path()
        points.forEachIndexed { index, p ->
            if (index == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
        }
        drawPath(
            path = path,
            color = RouteBlue,
            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        val radius = 9.dp.toPx()
        RoutePoints.forEachIndexed { index, point ->
            val center = points[index]
            drawCircle(color = Color.White, radius = radius + 2.dp.toPx(), center = center)
            drawCircle(color = point.color, radius = radius, center = center)
        }
    }
}
