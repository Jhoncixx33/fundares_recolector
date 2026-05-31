package com.example.domain.repository

import com.example.domain.model.CollectionLogModel
import com.example.domain.model.CollectionRouteModel
import com.example.domain.model.CollectorProfileModel
import kotlinx.coroutines.flow.Flow

interface IFundaresRepository {
    val profile: Flow<CollectorProfileModel?>
    val allRoutes: Flow<List<CollectionRouteModel>>
    val allLogs: Flow<List<CollectionLogModel>>

    suspend fun saveProfile(profile: CollectorProfileModel)
    suspend fun clearProfile()
    suspend fun checkAndPrepopulate()
    suspend fun recordCollection(
        routeId: Int,
        materialType: String,
        weightKg: Double,
        notes: String,
        photoUriString: String?
    )
    suspend fun resetAllData()
    suspend fun getRouteById(routeId: Int): CollectionRouteModel?
}
