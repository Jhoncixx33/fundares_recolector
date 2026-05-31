package com.example.presentation.enruta

import android.annotation.SuppressLint
import android.app.Application
import android.location.Location
import android.os.CancellationSignal
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.sqrt

class EnRutaViewModel(application: Application) : AndroidViewModel(application) {

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(application)

    private val _userLocationState = MutableStateFlow<LocationState>(LocationState.Idle)
    val userLocationState: StateFlow<LocationState> = _userLocationState.asStateFlow()

    private val _collectorStreamState =
        MutableStateFlow<CollectorStreamState>(CollectorStreamState.Disconnected)
    val collectorStreamState: StateFlow<CollectorStreamState> =
        _collectorStreamState.asStateFlow()

    private var trackingJob: Job? = null

    // ── User location (single fix) ────────────────────────────────────────────

    @SuppressLint("MissingPermission")
    fun fetchUserLocation() {
        if (_userLocationState.value is LocationState.Loading) return
        _userLocationState.value = LocationState.Loading

        viewModelScope.launch {
            try {
                withTimeout(15_000L) {
                    val location = getCurrentLocation()
                    _userLocationState.value = if (location != null) {
                        LocationState.Available(location.latitude, location.longitude)
                    } else {
                        LocationState.Timeout
                    }
                }
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                _userLocationState.value = LocationState.Timeout
            } catch (e: Exception) {
                _userLocationState.value = LocationState.Error
            }
        }
    }

    fun onLocationPermissionDenied() {
        _userLocationState.value = LocationState.PermissionDenied
    }

    // ── Collector streaming (simulated — replace addOnSuccessListener with
    //    real Firebase / WebSocket / MQTT listener in production) ─────────────

    fun startCollectorTracking(userLat: Double, userLng: Double) {
        if (trackingJob?.isActive == true) return
        _collectorStreamState.value = CollectorStreamState.Connecting

        trackingJob = viewModelScope.launch {
            // Collector starts ~1.2 km north-east of the user
            var collectorLat = userLat + 0.011
            var collectorLng = userLng + 0.011
            var speedKmh = 28f

            _collectorStreamState.value = CollectorStreamState.Streaming(
                lat = collectorLat,
                lng = collectorLng,
                speedKmh = speedKmh
            )

            while (isActive) {
                val intervalMs = adaptiveIntervalMs(speedKmh)
                delay(intervalMs)

                val dLat = userLat - collectorLat
                val dLng = userLng - collectorLng
                val distDeg = sqrt(dLat * dLat + dLng * dLng)

                if (distDeg > 0.0002) {
                    // Degrees-per-step ~ 0.0004 (~44 m), realistic at ~15 km/h urban pace
                    val step = 0.0004
                    collectorLat += (dLat / distDeg) * step
                    collectorLng += (dLng / distDeg) * step
                    // Rough speed estimate: 1 deg lat ≈ 111 km
                    speedKmh = ((distDeg * 111_000) / (intervalMs / 1_000f)).coerceIn(2f, 70f)
                } else {
                    speedKmh = 2f // arrived / idling
                }

                _collectorStreamState.value = CollectorStreamState.Streaming(
                    lat = collectorLat,
                    lng = collectorLng,
                    speedKmh = speedKmh
                )
            }
        }
    }

    fun stopCollectorTracking() {
        trackingJob?.cancel()
        trackingJob = null
        _collectorStreamState.value = CollectorStreamState.Disconnected
    }

    /** Adaptive interval: < 5 km/h → 10 s, > 30 km/h → 2 s, else 5 s. */
    private fun adaptiveIntervalMs(speedKmh: Float): Long = when {
        speedKmh < 5f -> 10_000L
        speedKmh > 30f -> 2_000L
        else -> 5_000L
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    override fun onCleared() {
        super.onCleared()
        trackingJob?.cancel()
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentLocation(): Location? =
        suspendCancellableCoroutine { cont ->
            val cancellationSignal = CancellationSignal()
            fusedLocationClient
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationSignal)
                .addOnSuccessListener { location ->
                    if (cont.isActive) cont.resume(location)
                }
                .addOnFailureListener { e ->
                    if (cont.isActive) cont.resumeWithException(e)
                }
            cont.invokeOnCancellation { cancellationSignal.cancel() }
        }
}
