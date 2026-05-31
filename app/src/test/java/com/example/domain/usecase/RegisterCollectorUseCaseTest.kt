package com.example.domain.usecase

import com.example.domain.model.CollectionLogModel
import com.example.domain.model.CollectionRouteModel
import com.example.domain.model.CollectorProfileModel
import com.example.domain.repository.IFundaresRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class RegisterCollectorUseCaseTest {

    private var savedProfile: CollectorProfileModel? = null

    private val fakeRepo = object : IFundaresRepository {
        override val profile: Flow<CollectorProfileModel?> = flowOf(null)
        override val allRoutes: Flow<List<CollectionRouteModel>> = flowOf(emptyList())
        override val allLogs: Flow<List<CollectionLogModel>> = flowOf(emptyList())
        override suspend fun saveProfile(profile: CollectorProfileModel) { savedProfile = profile }
        override suspend fun clearProfile() = Unit
        override suspend fun checkAndPrepopulate() = Unit
        override suspend fun recordCollection(routeId: Int, materialType: String, weightKg: Double, notes: String, photoUriString: String?) = Unit
        override suspend fun resetAllData() = Unit
        override suspend fun getRouteById(routeId: Int): CollectionRouteModel? = null
    }

    @Test
    fun `returns Success and saves profile with valid inputs`() = runTest {
        val useCase = RegisterCollectorUseCase(fakeRepo)
        val result = useCase("María López", "EcoSur", "3001234567", "FUND-001")
        assertEquals(RegisterCollectorUseCase.Result.Success, result)
        assertNotNull(savedProfile)
        assertEquals("María López", savedProfile?.fullName)
    }

    @Test
    fun `returns ValidationError when any field is blank`() = runTest {
        val useCase = RegisterCollectorUseCase(fakeRepo)
        assertEquals(RegisterCollectorUseCase.Result.ValidationError, useCase("", "EcoSur", "300", "CODE"))
        assertEquals(RegisterCollectorUseCase.Result.ValidationError, useCase("Name", "", "300", "CODE"))
        assertEquals(RegisterCollectorUseCase.Result.ValidationError, useCase("Name", "Co", "", "CODE"))
        assertEquals(RegisterCollectorUseCase.Result.ValidationError, useCase("Name", "Co", "300", ""))
    }

    @Test
    fun `trims whitespace from inputs before saving`() = runTest {
        val useCase = RegisterCollectorUseCase(fakeRepo)
        useCase("  Juan  ", "  EcoNorth  ", "300", "  CODE-1  ")
        assertEquals("Juan", savedProfile?.fullName)
        assertEquals("EcoNorth", savedProfile?.company)
        assertEquals("CODE-1", savedProfile?.validationCode)
    }
}
