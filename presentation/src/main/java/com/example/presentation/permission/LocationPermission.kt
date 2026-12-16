package com.example.presentation.permission

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

/** Состояние разрешения на геопозицию для экранов. */
class LocationPermission(
    /** true, если хотя бы одно разрешение выдано. */
    val granted: Boolean,
    /** Показывает системный диалог. Если пользователь отказал дважды, диалог больше не появится. */
    val request: () -> Unit,
    /** Открывает настройки приложения, где разрешение можно выдать вручную. */
    val openSettings: () -> Unit,
)

private val LOCATION_PERMISSIONS =
    arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    )

/**
 * Разрешение на геопозицию.
 * [requestOnStart] = true: диалог показывается при первом входе на экран.
 * Состояние обновляется после ответа в диалоге и при каждом возврате в приложение (например, из настроек).
 */
@Composable
fun rememberLocationPermission(requestOnStart: Boolean = false): LocationPermission {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var granted by remember { mutableStateOf(hasLocationPermission(context)) }

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            granted = result.values.any { it }
        }

    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    granted = hasLocationPermission(context)
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        if (requestOnStart && !granted) launcher.launch(LOCATION_PERMISSIONS)
    }

    return LocationPermission(
        granted = granted,
        request = { launcher.launch(LOCATION_PERMISSIONS) },
        openSettings = { openAppSettings(context) },
    )
}

private fun hasLocationPermission(context: Context): Boolean =
    LOCATION_PERMISSIONS.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

private fun openAppSettings(context: Context) {
    val intent =
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}
