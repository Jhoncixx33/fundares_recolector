package com.example.domain.model

data class CollectorProfileModel(
    val id: Int = 1,
    val fullName: String,
    val company: String,
    val phoneNumber: String,
    val validationCode: String,
    val registrationTime: Long = System.currentTimeMillis()
)

data class CollectionRouteModel(
    val id: Int,
    val name: String,
    val destinationName: String,
    val address: String,
    val arrivalTimeEstMin: Int,
    val distanceKm: Double,
    val materialTypes: String,
    val isPriority: Boolean,
    val status: String,
    val nextStopDesc: String,
    val completedTimeDesc: String = ""
)

data class CollectionLogModel(
    val id: Int = 0,
    val routeId: Int,
    val routeName: String,
    val destinationName: String,
    val materialType: String,
    val weightKg: Double,
    val notes: String,
    val dateTimestamp: Long = System.currentTimeMillis(),
    val photoUriString: String? = null
)
