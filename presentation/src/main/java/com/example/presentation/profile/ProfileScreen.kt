package com.example.presentation.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.domain.model.PointType
import com.example.presentation.ui.components.color
import com.example.presentation.ui.components.iconRes
import com.example.presentation.ui.theme.ComponentSize
import com.example.presentation.ui.theme.OnMapMarker
import com.example.presentation.ui.theme.Radius
import com.example.presentation.ui.theme.Spacing

/** Режимы маршрута. Такой же список на экране «Маршрут»: при необходимости вынести в один общий enum. */
private val ProfileModes = listOf("С коляской", "Без коляски")

/** Экран «Профиль». Данные захардкожены, кнопки пока без действий (MVP). */
@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    val dark = isSystemInDarkTheme()
    var mode by rememberSaveable { mutableStateOf(ProfileModes.first()) }
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        // Заголовок и шестеренка, как на макете
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Профиль",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = "Настройки",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Карточка пользователя: аватар, имя, статус
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(Radius.lg),
            color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            Row(
                modifier = Modifier.padding(Spacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 48 dp нет в Dimens.kt, оставлено литералом
                Box(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(Modifier.width(Spacing.md))
                Column {
                    Text(
                        text = "Пользователь",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "Хранитель района",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        // Счетчики: добавлено и подтверждено
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            StatCard(text = "Добавлено: 12", modifier = Modifier.weight(1f))
            StatCard(text = "Подтверждено: 48", modifier = Modifier.weight(1f))
        }

        // Выбор режима маршрута: выпадающий список
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = { menuExpanded = true },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(ComponentSize.buttonHeight),
                shape = RoundedCornerShape(Radius.lg),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = Spacing.md),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = "$mode ▼",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                ProfileModes.forEach { item ->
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

        // Сохраненные точки: иконка типа в цветном круге, как на карте
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            ProfilePointItem(
                title = "Туалет в ТЦ «Галерея»",
                type = PointType.TOILET,
                dark = dark,
            )
            ProfilePointItem(
                title = "Лавка в парке",
                type = PointType.BENCH,
                dark = dark,
            )
        }

        // Выход: красная обводка и красный текст
        OutlinedButton(
            onClick = {},
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(ComponentSize.buttonHeight),
            shape = RoundedCornerShape(Radius.lg),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
            colors =
                ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
        ) {
            Text("Выйти")
        }
    }
}

/** Карточка-счетчик с серым фоном и центрированным текстом. */
@Composable
private fun StatCard(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Radius.lg),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = Spacing.md, horizontal = Spacing.sm),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

/** Строка сохраненной точки: цветной круг с иконкой типа и название. */
@Composable
private fun ProfilePointItem(
    title: String,
    type: PointType,
    dark: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Radius.lg),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(48.dp)
                        .background(type.color(dark), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(type.iconRes()),
                    contentDescription = null,
                    tint = OnMapMarker,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(Modifier.width(Spacing.md))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
