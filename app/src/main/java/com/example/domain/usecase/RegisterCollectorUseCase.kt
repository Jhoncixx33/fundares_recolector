package com.example.domain.usecase

import com.example.domain.model.CollectorProfileModel
import com.example.domain.repository.IFundaresRepository

class RegisterCollectorUseCase(private val repository: IFundaresRepository) {

    sealed class Result {
        object Success : Result()
        object ValidationError : Result()
    }

    suspend operator fun invoke(
        fullName: String,
        company: String,
        phoneNumber: String,
        validationCode: String
    ): Result {
        if (fullName.isBlank() || company.isBlank() || phoneNumber.isBlank() || validationCode.isBlank()) {
            return Result.ValidationError
        }
        repository.saveProfile(
            CollectorProfileModel(
                fullName = fullName.trim(),
                company = company.trim(),
                phoneNumber = phoneNumber.trim(),
                validationCode = validationCode.trim()
            )
        )
        return Result.Success
    }
}
