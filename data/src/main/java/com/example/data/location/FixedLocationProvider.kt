package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.domain.model.DomainError
import com.example.domain.model.DomainResult
import com.example.domain.model.GeoPoint
import com.example.domain.repository.LocationProvider
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

private const val LOC_TAG = "MyMapLoc"
/**
 * Текущая позиция через Fused Location Provider.
 * Без разрешения или без позиции (GPS выключен) возвращает LocationUnavailable.
 */
class FusedLocationProvider(
    private val context: Context,
) : LocationProvider {
    private val client = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    override suspend fun currentLocation(): DomainResult<GeoPoint> {
        val permitted = hasLocationPermission()
        Log.d(LOC_TAG, "permitted=$permitted")
        if (!permitted) return DomainResult.Failure(DomainError.LocationUnavailable)

        return suspendCancellableCoroutine<DomainResult<GeoPoint>> { continuation ->
            val cancellation = CancellationTokenSource()
            continuation.invokeOnCancellation { cancellation.cancel() }

            client
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellation.token)
                .addOnSuccessListener { location ->
                    Log.d(LOC_TAG, "success: location=${location != null}")
                    val result =
                        if (location != null) {
                            DomainResult.Success(GeoPoint(lat = location.latitude, lng = location.longitude))
                        } else {
                            DomainResult.Failure(DomainError.LocationUnavailable)
                        }
                    continuation.resume(result)
                }.addOnFailureListener { e ->
                    Log.e(LOC_TAG, "failure: ${e.javaClass.simpleName}: ${e.message}")
                    continuation.resume(DomainResult.Failure(DomainError.LocationUnavailable))
                }
        }
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
}