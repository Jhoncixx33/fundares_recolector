package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "collector_profile")
data class CollectorProfile(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val company: String,
    val phoneNumber: String,
    val validationCode: String,
    val registrationTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "collection_routes")
data class CollectionRoute(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val destinationName: String,
    val address: String,
    val arrivalTimeEstMin: Int,
    val distanceKm: Double,
    val materialTypes: String,
    val isPriority: Boolean,
    val status: String, // "PENDIENTE", "EN_PROGRESO", "COMPLETADO"
    val nextStopDesc: String,
    val completedTimeDesc: String = ""
)

@Entity(tableName = "collection_logs")
data class CollectionLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val routeId: Int,
    val routeName: String,
    val destinationName: String,
    val materialType: String, // "Plástico", "Papel", "Vidrio", "Metal"
    val weightKg: Double,
    val notes: String,
    val dateTimestamp: Long = System.currentTimeMillis(),
    val photoUriString: String? = null
)
