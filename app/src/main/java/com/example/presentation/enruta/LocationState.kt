package com.example.presentation.enruta

sealed class LocationState {
    object Idle : LocationState()
    object Loading : LocationState()
    data class Available(val lat: Double, val lng: Double) : LocationState()
    /** GPS timed out after 15 s — allow retry or manual entry. */
    object Timeout : LocationState()
    object Error : LocationState()
    object PermissionDenied : LocationState()
}

sealed class CollectorStreamState {
    object Disconnected : CollectorStreamState()
    object Connecting : CollectorStreamState()
    /** Live position with estimated speed used to compute the next update interval. */
    data class Streaming(
        val lat: Double,
        val lng: Double,
        val speedKmh: Float
    ) : CollectorStreamState()
    object Reconnecting : CollectorStreamState()
}
