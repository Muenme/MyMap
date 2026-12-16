package com.example.presentation.ui.components

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.presentation.R
import com.example.presentation.ui.theme.ComponentSize
import com.example.presentation.ui.theme.DarkPrimary
import com.example.presentation.ui.theme.LightDisabled
import com.example.presentation.ui.theme.MapColors
import com.example.presentation.ui.theme.OnMapMarker
import com.example.presentation.ui.theme.Primary
import com.example.presentation.ui.theme.Radius
import com.example.presentation.ui.theme.Spacing
import com.example.presentation.ui.theme.StatusSuccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PointBottomSheet(
    onDismiss: () -> Unit,
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    iconColor: Color,
    verifiedText: String?,
    onBuildRouteClick: (String) -> Unit = {},
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(),
    ) {
        PointDetailsContent(
            title = title,
            subtitle = subtitle,
            iconRes = iconRes,
            iconColor = iconColor,
            verifiedText = verifiedText,
            modifier = Modifier.fillMaxHeight(0.8f),
            onBuildRouteClick = {
                onDismiss()
                onBuildRouteClick(title)
            },
        )
    }
}

@Composable
fun PointDetailsContent(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    iconColor: Color,
    verifiedText: String?,
    modifier: Modifier = Modifier,
    onBuildRouteClick: () -> Unit = {},
) {
    val accent = if (isSystemInDarkTheme()) DarkPrimary else Primary
    val isVerified = verifiedText != null

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg)
                .padding(bottom = Spacing.lg),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // 48 dp и 28 dp нет в Dimens.kt, оставлены литералами
            Box(
                modifier =
                    Modifier
                        .size(ComponentSize.buttonHeight)
                        .background(iconColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = OnMapMarker,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(Modifier.width(Spacing.md))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(Spacing.md))

        Row(verticalAlignment = Alignment.CenterVertically) {
            // 8 dp нет в Dimens.kt как размер точки, но совпадает с Spacing.sm
            Box(
                modifier =
                    Modifier
                        .size(Spacing.sm)
                        .background(
                            if (isVerified) StatusSuccess else LightDisabled,
                            CircleShape,
                        ),
            )
            Spacer(Modifier.width(Spacing.sm))
            Text(
                text = verifiedText ?: "Дата проверки неизвестна",
                style = MaterialTheme.typography.bodyMedium,
                color =
                    if (isVerified) {
                        StatusSuccess
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
            )
        }

        Spacer(Modifier.height(Spacing.lg))

        // Заглушки. Обработчики подключим на следующем шаге.
        Button(
            onClick = onBuildRouteClick,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(ComponentSize.buttonHeight),
            shape = RoundedCornerShape(Radius.lg),
            colors = ButtonDefaults.buttonColors(containerColor = accent),
        ) {
            Text("Построить маршрут")
        }

        Spacer(Modifier.height(Spacing.sm))

        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            OutlinedButton(
                onClick = {},
                modifier =
                    Modifier
                        .weight(1f)
                        .height(ComponentSize.buttonHeight),
                border = BorderStroke(1.dp, accent),
            ) {
                Text("Подтвердить", color = accent)
            }
            OutlinedButton(
                onClick = {},
                modifier =
                    Modifier
                        .weight(1f)
                        .height(ComponentSize.buttonHeight),
            ) {
                Text("Пожаловаться")
            }
        }
    }
}

@Preview(name = "Светлая, проверено", showBackground = true)
@Composable
private fun PointDetailsLightPreview() {
    // TODO: обернуть в тему проекта (имя функции возьмем из Theme.kt)
    PointDetailsContent(
        title = "Туалет в ТЦ «Галерея»",
        subtitle = "200 м · Бесплатно · Бумага · Пеленальный",
        iconRes = R.drawable.ic_point_toilet,
        iconColor = MapColors.ToiletLight,
        verifiedText = "Проверено: 2 дня назад",
    )
}

@Preview(
    name = "Темная, не проверено",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun PointDetailsDarkPreview() {
    // TODO: обернуть в тему проекта (имя функции возьмем из Theme.kt)
    PointDetailsContent(
        title = "Урна у остановки",
        subtitle = "138 м",
        iconRes = R.drawable.ic_point_trash_bin,
        iconColor = MapColors.TrashDark,
        verifiedText = null,
    )
}
