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
import com.example.domain.model.PointType
import com.example.presentation.R
import com.example.presentation.ui.theme.ComponentSize
import com.example.presentation.ui.theme.DarkSurface
import com.example.presentation.ui.theme.LightSurface
import com.example.presentation.ui.theme.MapColors
import com.example.presentation.ui.theme.OnMapMarker
import com.example.presentation.ui.theme.Radius
import com.example.presentation.ui.theme.Spacing
import androidx.compose.foundation.Image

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
            //TODO: заглушка. Заменить на отдельную карточку точки (переход на экран точки)
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
public fun PointType.iconRes(): Int =
    when (this) {
        PointType.TOILET -> R.drawable.ic_point_toilet
        PointType.BENCH -> R.drawable.ic_point_bench
        PointType.TRASH_BIN -> R.drawable.ic_point_trash_bin
        PointType.DRINKING_WATER -> R.drawable.ic_point_drinking_water
        PointType.CHANGING_TABLE -> R.drawable.ic_point_changing_table
        PointType.RAMP -> R.drawable.ic_point_ramp
    }

public fun PointType.labelRes(): Int =
    when (this) {
        PointType.TOILET -> R.string.type_toilet
        PointType.BENCH -> R.string.type_bench
        PointType.TRASH_BIN -> R.string.type_trash_bin
        PointType.DRINKING_WATER -> R.string.type_drinking_water
        PointType.CHANGING_TABLE -> R.string.type_changing_table
        PointType.RAMP -> R.string.type_ramp
    }

public fun PointType.color(dark: Boolean): Color =
    when (this) {
        PointType.TOILET -> if (dark) MapColors.ToiletDark else MapColors.ToiletLight
        PointType.BENCH -> if (dark) MapColors.BenchDark else MapColors.BenchLight
        PointType.TRASH_BIN -> if (dark) MapColors.TrashDark else MapColors.TrashLight
        PointType.DRINKING_WATER -> if (dark) MapColors.WaterDark else MapColors.WaterLight
        PointType.CHANGING_TABLE -> if (dark) MapColors.ChangingTableDark else MapColors.ChangingTableLight
        PointType.RAMP -> if (dark) MapColors.RampDark else MapColors.RampLight
    }
