package com.example.system

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.data.GpsStatus
import com.example.data.GpsTelemetry
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class GpsSpeedTracker(private val context: Context) {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isLocationEnabled(): Boolean {
        return runCatching {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }.getOrDefault(false)
    }

    fun openLocationSettings() {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun observeSpeed(): Flow<GpsTelemetry> = callbackFlow {
        if (!hasLocationPermission()) {
            trySend(GpsTelemetry(status = GpsStatus.PERMISSION_REQUIRED))
            awaitClose { }
            return@callbackFlow
        }

        if (!isLocationEnabled()) {
            trySend(GpsTelemetry(status = GpsStatus.PROVIDER_DISABLED))
            awaitClose { }
            return@callbackFlow
        }

        var maxSpeedKmh = 0f
        trySend(GpsTelemetry(status = GpsStatus.SEARCHING))

        val emitLocation: (Location) -> Unit = { location ->
            val speedKmh = if (location.hasSpeed()) (location.speed * 3.6f).coerceAtLeast(0f) else 0f
            if (speedKmh > maxSpeedKmh) maxSpeedKmh = speedKmh
            trySend(
                GpsTelemetry(
                    status = GpsStatus.ACTIVE,
                    speedKmh = speedKmh,
                    maxSpeedKmh = maxSpeedKmh,
                    headingDegrees = if (location.hasBearing()) location.bearing else 0f,
                    altitudeMeters = if (location.hasAltitude()) location.altitude else 0.0,
                    accuracyMeters = if (location.hasAccuracy()) location.accuracy else 0f,
                    latitude = location.latitude,
                    longitude = location.longitude
                )
            )
        }

        // Seed from last known location if available
        runCatching {
            val lastGps = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val lastNet = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            val best = listOfNotNull(lastGps, lastNet).maxByOrNull { it.time }
            if (best != null) emitLocation(best)
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                emitLocation(location)
            }

            override fun onProviderDisabled(provider: String) {
                if (!isLocationEnabled()) {
                    trySend(GpsTelemetry(status = GpsStatus.PROVIDER_DISABLED, maxSpeedKmh = maxSpeedKmh))
                }
            }

            override fun onProviderEnabled(provider: String) {
                trySend(GpsTelemetry(status = GpsStatus.SEARCHING, maxSpeedKmh = maxSpeedKmh))
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }

        runCatching {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    700L,
                    0.5f,
                    listener,
                    Looper.getMainLooper()
                )
            }
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    2000L,
                    5f,
                    listener,
                    Looper.getMainLooper()
                )
            }
        }

        awaitClose {
            runCatching { locationManager.removeUpdates(listener) }
        }
    }
}
