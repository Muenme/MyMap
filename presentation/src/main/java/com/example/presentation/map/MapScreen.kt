package com.example.presentation.map

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toDrawable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.DomainError
import com.example.domain.model.GeoPoint
import com.example.domain.model.Point
import com.example.domain.model.PointType
import com.example.presentation.R
import com.example.presentation.permission.LocationPermission
import com.example.presentation.ui.components.PointBottomSheet
import com.example.presentation.ui.components.PointCard
import com.example.presentation.ui.components.PrimaryButton
import com.example.presentation.ui.components.color
import com.example.presentation.ui.components.iconRes
import com.example.presentation.ui.components.labelRes
import com.example.presentation.ui.theme.ComponentSize
import com.example.presentation.ui.theme.OnMapMarker
import com.example.presentation.ui.theme.Radius
import com.example.presentation.ui.theme.Secondary
import com.example.presentation.ui.theme.Spacing
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint as OsmGeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

private const val DEFAULT_ZOOM = 16.0
private const val MARKER_SIZE_DP = 44
private const val GLYPH_PADDING_DP = 10
private const val USER_DOT_SIZE_DP = 20
private const val OSM_PREFS = "osmdroid"
private const val USER_AGENT = "MyMap/1.0 (com.example.mymap)"

/**
 * Экран карты: osmdroid, маркеры точек, GPS, фильтр по типу, нижняя панель.
 * Разрешение приходит из AppNavHost, сам экран диалог не показывает.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    locationPermission: LocationPermission,
    onEmergencyClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val dark = isSystemInDarkTheme()
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember { createMapView(context) }
    var centered by remember { mutableStateOf(false) }

    // Разрешение выдано уже после загрузки экрана: догружаем точки, если позиции еще нет.
    LaunchedEffect(locationPermission.granted) {
        if (locationPermission.granted && state.userLocation == null && !state.isLoading) {
            viewModel.retry()
        }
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

    // Первая позиция центрирует карту. Дальше центр меняет только кнопка «Моя позиция».
    LaunchedEffect(state.userLocation) {
        val location = state.userLocation ?: return@LaunchedEffect
        if (!centered) {
            mapView.controller.setCenter(OsmGeoPoint(location.lat, location.lng))
            centered = true
        }
    }

    LaunchedEffect(state.visiblePoints, state.userLocation, dark) {
        mapView.renderMarkers(
            context = context,
            points = state.visiblePoints,
            userLocation = state.userLocation,
            dark = dark,
            onMarkerClick = viewModel::onMarkerClick,
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        MapTitleBar()
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())

            MapButton(
                icon = Icons.Default.Add,
                description = stringResource(R.string.map_zoom_in),
                onClick = { mapView.controller.zoomIn() },
                modifier = Modifier.align(Alignment.TopStart).padding(Spacing.md),
            )
            MapButton(
                icon = Icons.Default.Navigation,
                description = stringResource(R.string.map_my_location),
                onClick = {
                    state.userLocation?.let { mapView.controller.animateTo(OsmGeoPoint(it.lat, it.lng)) }
                },
                modifier = Modifier.align(Alignment.TopEnd).padding(Spacing.md),
            )

            if (state.isLoading && state.points.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            state.error?.let { error ->
                if (state.points.isEmpty()) {
                    MapErrorCard(
                        error = error,
                        granted = locationPermission.granted,
                        onRetry = viewModel::retry,
                        onAllow = locationPermission.request,
                        onSettings = locationPermission.openSettings,
                        modifier = Modifier.align(Alignment.Center).padding(Spacing.md),
                    )
                }
            }

            Column(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(Spacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    PointType.entries.forEach { type ->
                        MapTypeButton(
                            type = type,
                            selected = state.selectedType == type,
                            dark = dark,
                            onClick = { viewModel.onTypeSelected(type) },
                        )
                    }
                }
                Button(
                    onClick = onEmergencyClick,
                    modifier = Modifier.fillMaxWidth().height(ComponentSize.emergencyHeight),
                    shape = CircleShape,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ),
                ) {
                    Text(
                        text = stringResource(R.string.search_emergency),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }

    state.sheet?.let { sheet ->
        when (sheet) {
            is MapSheet.Single -> {
                val point = sheet.point
                val typeName = stringResource(point.type.labelRes())
                val hasName = point.name.isNotBlank()
                val distanceText = stringResource(R.string.point_distance, point.distanceMeters)
                PointBottomSheet(
                    onDismiss = viewModel::onSheetDismiss,
                    title = if (hasName) point.name else typeName,
                    subtitle = if (hasName) "$distanceText · $typeName" else distanceText,
                    iconRes = point.type.iconRes(),
                    iconColor = point.type.color(dark),
                    verifiedText = null,
                )
            }
            is MapSheet.Toilets -> MapBottomSheet(sheet = sheet, onDismiss = viewModel::onSheetDismiss)
        }
    }
}

/** Настройка osmdroid и создание карты. Вызывается один раз на вход на экран. */
private fun createMapView(context: Context): MapView {
    Configuration.getInstance().load(context, context.getSharedPreferences(OSM_PREFS, Context.MODE_PRIVATE))
    Configuration.getInstance().userAgentValue = USER_AGENT
    Configuration.getInstance().osmdroidTileCache = File(context.filesDir, "osmdroid/tiles_v2")
    Configuration.getInstance().isDebugMode = true
    Configuration.getInstance().isDebugTileProviders = true
    Log.d("MyMapOsm", "tiles=${Configuration.getInstance().osmdroidTileCache}")
    probeTileFromApp()
    return MapView(context).apply {
        setTileSource(TileSourceFactory.MAPNIK)
        setMultiTouchControls(true)
        zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
        controller.setZoom(DEFAULT_ZOOM)
    }
}

/** ВРЕМЕННО: запрос одного тайла из приложения мимо osmdroid. Удалить перед коммитом. */
private fun probeTileFromApp() {
    Thread {
        try {
            val connection = URL("https://tile.openstreetmap.org/16/40766/20304.png").openConnection() as HttpURLConnection
            connection.setRequestProperty("User-Agent", USER_AGENT)
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            val code = connection.responseCode
            Log.d("MyMapOsm", "probe code=$code type=${connection.contentType} len=${connection.contentLengthLong}")
            connection.disconnect()
        } catch (e: Exception) {
            Log.e("MyMapOsm", "probe ${e.javaClass.simpleName}: ${e.message}")
        }
    }.start()
}

/** Перерисовка маркеров: старые убираются, новые добавляются. */
private fun MapView.renderMarkers(
    context: Context,
    points: List<Point>,
    userLocation: GeoPoint?,
    dark: Boolean,
    onMarkerClick: (Point) -> Unit,
) {
    overlays.removeAll { it is Marker }
    val icons = PointType.entries.associateWith { pointIcon(context, it, dark) }

    points.forEach { point ->
        overlays.add(
            Marker(this).apply {
                position = OsmGeoPoint(point.location.lat, point.location.lng)
                icon = icons.getValue(point.type)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                relatedObject = point
                setOnMarkerClickListener { _, _ ->
                    onMarkerClick(point)
                    true
                }
            },
        )
    }

    userLocation?.let { location ->
        overlays.add(
            Marker(this).apply {
                position = OsmGeoPoint(location.lat, location.lng)
                icon = userIcon(context)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                setOnMarkerClickListener { _, _ -> true }
            },
        )
    }
    invalidate()
}

/** Значок точки: цветной круг с белым глифом типа. */
private fun pointIcon(
    context: Context,
    type: PointType,
    dark: Boolean,
): Drawable {
    val density = context.resources.displayMetrics.density
    val circle =
        GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(type.color(dark).toArgb())
            setStroke((2 * density).toInt(), Color.WHITE)
        }
    val glyph =
        ContextCompat
            .getDrawable(context, type.iconRes())
            ?.mutate()
            ?.apply { setTint(Color.WHITE) }
    val layers = listOfNotNull<Drawable>(circle, glyph).toTypedArray()
    val layer =
        LayerDrawable(layers).apply {
            if (layers.size > 1) {
                val pad = (GLYPH_PADDING_DP * density).toInt()
                setLayerInset(1, pad, pad, pad, pad)
            }
        }
    return layer.toBitmapDrawable(context, (MARKER_SIZE_DP * density).toInt())
}

/** Синяя точка текущей позиции. */
private fun userIcon(context: Context): Drawable {
    val density = context.resources.displayMetrics.density
    return GradientDrawable()
        .apply {
            shape = GradientDrawable.OVAL
            setColor(Secondary.toArgb())
            setStroke((2 * density).toInt(), Color.WHITE)
        }.toBitmapDrawable(context, (USER_DOT_SIZE_DP * density).toInt())
}

/** Растеризация в bitmap: маркеры osmdroid стабильнее работают с BitmapDrawable. */
private fun Drawable.toBitmapDrawable(
    context: Context,
    size: Int,
): Drawable {
    val bitmap = createBitmap(size, size)
    setBounds(0, 0, size, size)
    draw(Canvas(bitmap))
    return bitmap.toDrawable(context.resources)
}

@Composable
private fun MapTitleBar() {
    Surface(
        modifier = Modifier.fillMaxWidth().statusBarsPadding(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
    ) {
        Text(
            text = stringResource(R.string.tab_map),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.md),
        )
    }
}

@Composable
private fun MapButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        shape = RoundedCornerShape(Radius.md),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** Кнопка фильтра по типу. Выбранный тип обведен рамкой. Повторное нажатие снимает выбор. */
@Composable
private fun MapTypeButton(
    type: PointType,
    selected: Boolean,
    dark: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(Radius.md)
    val ring = if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, shape) else Modifier
    Box(
        modifier =
            Modifier
                .size(48.dp)
                .clip(shape)
                .background(type.color(dark))
                .then(ring)
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(type.iconRes()),
            contentDescription = stringResource(type.labelRes()),
            tint = OnMapMarker,
            modifier = Modifier.size(28.dp),
        )
    }
}

/**
 * Карточка ошибки. Если нет геопозиции из-за разрешения, показываются «Разрешить доступ» и «Открыть настройки».
 * Во всех остальных случаях показывается «Повторить».
 */
@Composable
private fun MapErrorCard(
    error: DomainError,
    granted: Boolean,
    onRetry: () -> Unit,
    onAllow: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val needsPermission = error == DomainError.LocationUnavailable && !granted
    Column(
        modifier =
            modifier
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(Radius.lg))
                .padding(Spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Text(
            text = stringResource(errorRes(error)),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        if (needsPermission) {
            PrimaryButton(text = stringResource(R.string.map_allow_location), onClick = onAllow)
            TextButton(onClick = onSettings) {
                Text(text = stringResource(R.string.map_open_settings))
            }
        } else {
            PrimaryButton(text = stringResource(R.string.search_retry), onClick = onRetry)
        }
    }
}

/** Нижняя панель: карточка одной точки или список туалетов для кнопки «Хочу в туалет». */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MapBottomSheet(
    sheet: MapSheet,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier =
                Modifier
                    .padding(horizontal = Spacing.md)
                    .padding(bottom = Spacing.lg)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            when (sheet) {
                is MapSheet.Single -> PointCard(point = sheet.point, onClick = {})
                is MapSheet.Toilets ->
                    if (sheet.points.isEmpty()) {
                        Text(text = stringResource(R.string.search_nothing_found))
                    } else {
                        sheet.points.forEach { point -> PointCard(point = point, onClick = {}) }
                    }
            }
        }
    }
}

private fun errorRes(error: DomainError): Int =
    when (error) {
        DomainError.LocationUnavailable -> R.string.search_error_location
        DomainError.NoNetwork -> R.string.search_error_network
        DomainError.Timeout -> R.string.search_error_timeout
        is DomainError.Server -> R.string.search_error_server
        is DomainError.InvalidInput -> R.string.search_error_input
        DomainError.Unauthorized, DomainError.NotFound, DomainError.Unknown -> R.string.search_error_unknown
    }