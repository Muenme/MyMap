package com.example.presentation.addpoint

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.GeoPoint
import com.example.presentation.map.createMapView
import com.example.presentation.map.userIcon
import com.example.presentation.search.QuickFilter
import com.example.presentation.search.TypeFilter
import com.example.presentation.ui.components.CategoryChip
import com.example.presentation.ui.components.PrimaryButton
import com.example.presentation.ui.theme.Radius
import com.example.presentation.ui.theme.Spacing
import org.osmdroid.util.GeoPoint as OsmGeoPoint
import org.osmdroid.views.overlay.Marker

/** Экран «Добавить точку». MVP: данные не сохраняются, кнопки только возвращают на карту. */
@Composable
fun AddPointScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddPointViewModel = hiltViewModel(),
) {
    val location by viewModel.location.collectAsStateWithLifecycle()
    var name by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf<TypeFilter?>(null) }
    var free by rememberSaveable { mutableStateOf(false) }
    var paper by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        AddPointTopBar(onFinish = onFinish)

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            location?.let { MiniMap(location = it, modifier = Modifier.fillMaxSize()) }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                TypeFilter.entries.forEach { type ->
                    CategoryChip(
                        label = stringResource(type.labelRes),
                        selected = selectedType == type,
                        onClick = { selectedType = if (selectedType == type) null else type },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                CategoryChip(
                    label = stringResource(QuickFilter.FREE.labelRes),
                    selected = free,
                    onClick = { free = !free },
                )
                CategoryChip(
                    label = stringResource(QuickFilter.HAS_PAPER.labelRes),
                    selected = paper,
                    onClick = { paper = !paper },
                )
            }

            TextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = RoundedCornerShape(Radius.md),
                placeholder = { Text("На 3 этаже ТЦ, чистый...") },
            )

            OutlinedButton(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                Text("Отмена")
            }

            PrimaryButton(text = "Сохранить точку", onClick = onFinish)
        }
    }
}

@Composable
private fun AddPointTopBar(onFinish: () -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = Spacing.md, end = Spacing.md, top = Spacing.md, bottom = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "Добавить точку",
            style = MaterialTheme.typography.headlineMedium,
        )
        TextButton(onClick = onFinish) { Text("Сохранить") }
    }
}

/** Мини-карта: центр на геопозиции, синяя точка, касания отключены (как на макете). */
@Composable
private fun MiniMap(
    location: GeoPoint,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView =
        remember {
            createMapView(context).apply { setOnTouchListener { _, _ -> true } }
        }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> mapView.onResume()
                    Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                    else -> Unit
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    LaunchedEffect(location) {
        val center = OsmGeoPoint(location.lat, location.lng)
        mapView.controller.setCenter(center)
        mapView.overlays.clear()
        mapView.overlays.add(
            Marker(mapView).apply {
                position = center
                icon = userIcon(context)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            },
        )
        mapView.invalidate()
    }

    AndroidView(factory = { mapView }, modifier = modifier)
}