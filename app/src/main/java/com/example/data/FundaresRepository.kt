package com.example.data

import com.example.domain.model.CollectionLogModel
import com.example.domain.model.CollectionRouteModel
import com.example.domain.model.CollectorProfileModel
import com.example.domain.repository.IFundaresRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FundaresRepository(private val dao: FundaresDao) : IFundaresRepository {

    override val profile: Flow<CollectorProfileModel?> =
        dao.getProfile().map { it?.toDomain() }

    override val allRoutes: Flow<List<CollectionRouteModel>> =
        dao.getAllRoutes().map { list -> list.map { it.toDomain() } }

    override val allLogs: Flow<List<CollectionLogModel>> =
        dao.getAllLogs().map { list -> list.map { it.toDomain() } }

    override suspend fun saveProfile(profile: CollectorProfileModel) {
        dao.saveProfile(profile.toEntity())
    }

    override suspend fun clearProfile() {
        dao.clearProfile()
    }

    override suspend fun checkAndPrepopulate() {
        val currentRoutes = dao.getAllRoutes().first()
        if (currentRoutes.isEmpty()) {
            AppDatabase.prepopulateDatabase(dao)
        }
    }

    override suspend fun recordCollection(
        routeId: Int,
        materialType: String,
        weightKg: Double,
        notes: String,
        photoUriString: String?
    ) {
        val route = dao.getRouteById(routeId) ?: return
        dao.insertLog(
            CollectionLog(
                routeId = route.id,
                routeName = route.name,
                destinationName = route.destinationName,
                materialType = materialType,
                weightKg = weightKg,
                notes = notes,
                photoUriString = photoUriString
            )
        )
        dao.updateRouteStatus(
            routeId = route.id,
            status = "COMPLETADO",
            completedTimeDesc = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        )
    }

    override suspend fun resetAllData() {
        dao.clearProfile()
        dao.clearRoutes()
        dao.clearLogs()
        AppDatabase.prepopulateDatabase(dao)
    }

    override suspend fun getRouteById(routeId: Int): CollectionRouteModel? =
        dao.getRouteById(routeId)?.toDomain()
}

// ── Mappers ──────────────────────────────────────────────────────────────────

private fun CollectorProfile.toDomain() = CollectorProfileModel(
    id = id,
    fullName = fullName,
    company = company,
    phoneNumber = phoneNumber,
    validationCode = validationCode,
    registrationTime = registrationTime
)

private fun CollectorProfileModel.toEntity() = CollectorProfile(
    id = id,
    fullName = fullName,
    company = company,
    phoneNumber = phoneNumber,
    validationCode = validationCode,
    registrationTime = registrationTime
)

private fun CollectionRoute.toDomain() = CollectionRouteModel(
    id = id,
    name = name,
    destinationName = destinationName,
    address = address,
    arrivalTimeEstMin = arrivalTimeEstMin,
    distanceKm = distanceKm,
    materialTypes = materialTypes,
    isPriority = isPriority,
    status = status,
    nextStopDesc = nextStopDesc,
    completedTimeDesc = completedTimeDesc
)

private fun CollectionLog.toDomain() = CollectionLogModel(
    id = id,
    routeId = routeId,
    routeName = routeName,
    destinationName = destinationName,
    materialType = materialType,
    weightKg = weightKg,
    notes = notes,
    dateTimestamp = dateTimestamp,
    photoUriString = photoUriString
)
