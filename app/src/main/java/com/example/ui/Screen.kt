package com.example.ui

sealed class Screen {
    /** Shown while the auth state is being determined from local storage (< 300 ms). */
    object Loading : Screen()
    object Register : Screen()
    object Dashboard : Screen()
    data class EnRuta(val routeId: Int) : Screen()
    data class DetalleRecoleccion(val routeId: Int) : Screen()
}

enum class Tab {
    Dashboard,
    Routes,
    Logs,
    Profile
}
