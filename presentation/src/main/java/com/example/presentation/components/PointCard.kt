package com.example.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.Point
import com.example.presentation.R
import com.example.presentation.ui.theme.ComponentSize
import com.example.presentation.ui.theme.DarkSurface
import com.example.presentation.ui.theme.LightSurface
import com.example.presentation.ui.theme.OnMapMarker
import com.example.presentation.ui.theme.Radius
import com.example.presentation.ui.theme.Spacing

/** Карточка точки в списке: цветной кружок с типом, название и расстояние. */
@Composable
fun PointCard(
    point: Point,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dark = isSystemInDarkTheme()
    val typeName = stringResource(point.type.labelRes())
    val hasName = point.name.isNotBlank()
    val title = if (hasName) point.name else typeName

    val cardShape = RoundedCornerShape(Radius.lg)
    val shadowColor =
        if (dark) Color.White.copy(alpha = 0.4f) else Color.Black.copy(alpha = 0.4f)
    Card(
        onClick = onClick,
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = ComponentSize.pointCardMinHeight)
                .shadow(
                    elevation = 8.dp,
                    shape = cardShape,
                    ambientColor = shadowColor,
                    spotColor = shadowColor,
                ),
        colors =
            CardDefaults.cardColors(
                containerColor = if (dark) DarkSurface else LightSurface,
            ),
        shape = cardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(48.dp)
                        .background(point.type.color(dark), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(point.type.iconRes()),
                    contentDescription = null,
                    tint = OnMapMarker,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val distanceText = stringResource(R.string.point_distance, point.distanceMeters)
                Text(
                    text = if (hasName) "$distanceText · $typeName" else distanceText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(Spacing.md))
            // TODO: заглушка. Заменить на отдельную карточку точки (переход на экран точки)
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
