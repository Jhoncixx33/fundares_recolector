package com.example.domain.usecase

import com.example.domain.model.AuthState
import com.example.domain.model.CollectionLogModel
import com.example.domain.model.CollectionRouteModel
import com.example.domain.model.CollectorProfileModel
import com.example.domain.repository.IFundaresRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CheckAuthStatusUseCaseTest {

    private fun makeRepo(profile: CollectorProfileModel?) = object : IFundaresRepository {
        override val profile: Flow<CollectorProfileModel?> = flowOf(profile)
        override val allRoutes: Flow<List<CollectionRouteModel>> = flowOf(emptyList())
        override val allLogs: Flow<List<CollectionLogModel>> = flowOf(emptyList())
        override suspend fun saveProfile(profile: CollectorProfileModel) = Unit
        override suspend fun clearProfile() = Unit
        override suspend fun checkAndPrepopulate() = Unit
        override suspend fun recordCollection(routeId: Int, materialType: String, weightKg: Double, notes: String, photoUriString: String?) = Unit
        override suspend fun resetAllData() = Unit
        override suspend fun getRouteById(routeId: Int): CollectionRouteModel? = null
    }

    @Test
    fun `returns Authenticated when profile exists`() = runTest {
        val repo = makeRepo(CollectorProfileModel(fullName = "Ana", company = "Eco", phoneNumber = "123", validationCode = "X"))
        val useCase = CheckAuthStatusUseCase(repo)
        assertEquals(AuthState.Authenticated, useCase())
    }

    @Test
    fun `returns Unauthenticated when profile is null`() = runTest {
        val repo = makeRepo(null)
        val useCase = CheckAuthStatusUseCase(repo)
        assertEquals(AuthState.Unauthenticated, useCase())
    }
}
