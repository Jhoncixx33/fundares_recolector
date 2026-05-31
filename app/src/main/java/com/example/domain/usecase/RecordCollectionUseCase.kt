package com.example.domain.usecase

import com.example.domain.repository.IFundaresRepository

class RecordCollectionUseCase(private val repository: IFundaresRepository) {

    sealed class Result {
        object Success : Result()
        data class Error(val message: String) : Result()
    }

    suspend operator fun invoke(
        routeId: Int,
        materialType: String,
        weightKg: Double,
        notes: String,
        photoUriString: String?
    ): Result {
        if (weightKg <= 0.0) return Result.Error("El peso debe ser mayor que cero")
        if (materialType.isBlank()) return Result.Error("Seleccione un tipo de material")
        repository.recordCollection(routeId, materialType, weightKg, notes, photoUriString)
        return Result.Success
    }
}
