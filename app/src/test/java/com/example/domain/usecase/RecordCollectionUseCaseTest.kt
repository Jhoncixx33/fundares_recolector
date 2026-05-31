package com.example.domain.usecase

import com.example.domain.model.CollectionLogModel
import com.example.domain.model.CollectionRouteModel
import com.example.domain.model.CollectorProfileModel
import com.example.domain.repository.IFundaresRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordCollectionUseCaseTest {

    private var recordedCallArgs: List<Any?>? = null

    private val fakeRepo = object : IFundaresRepository {
        override val profile: Flow<CollectorProfileModel?> = flowOf(null)
        override val allRoutes: Flow<List<CollectionRouteModel>> = flowOf(emptyList())
        override val allLogs: Flow<List<CollectionLogModel>> = flowOf(emptyList())
        override suspend fun saveProfile(profile: CollectorProfileModel) = Unit
        override suspend fun clearProfile() = Unit
        override suspend fun checkAndPrepopulate() = Unit
        override suspend fun recordCollection(
            routeId: Int,
            materialType: String,
            weightKg: Double,
            notes: String,
            photoUriString: String?
        ) {
            recordedCallArgs = listOf(routeId, materialType, weightKg, notes, photoUriString)
        }
        override suspend fun resetAllData() = Unit
        override suspend fun getRouteById(routeId: Int): CollectionRouteModel? = null
    }

    @Test
    fun `returns Success and delegates to repository with valid data`() = runTest {
        val useCase = RecordCollectionUseCase(fakeRepo)
        val result = useCase(
            routeId = 1,
            materialType = "Plástico",
            weightKg = 12.5,
            notes = "Pre-lavado",
            photoUriString = null
        )
        assertEquals(RecordCollectionUseCase.Result.Success, result)
        assertEquals(1, recordedCallArgs?.get(0))
        assertEquals("Plástico", recordedCallArgs?.get(1))
        assertEquals(12.5, recordedCallArgs?.get(2))
    }

    @Test
    fun `returns Error when weight is zero`() = runTest {
        val useCase = RecordCollectionUseCase(fakeRepo)
        val result = useCase(1, "Papel", 0.0, "", null)
        assertTrue(result is RecordCollectionUseCase.Result.Error)
    }

    @Test
    fun `returns Error when weight is negative`() = runTest {
        val useCase = RecordCollectionUseCase(fakeRepo)
        val result = useCase(1, "Metal", -5.0, "", null)
        assertTrue(result is RecordCollectionUseCase.Result.Error)
    }

    @Test
    fun `returns Error when material type is blank`() = runTest {
        val useCase = RecordCollectionUseCase(fakeRepo)
        val result = useCase(1, "   ", 10.0, "", null)
        assertTrue(result is RecordCollectionUseCase.Result.Error)
    }
}
