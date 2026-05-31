package com.example.domain.usecase

import com.example.domain.model.AuthState
import com.example.domain.repository.IFundaresRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class CheckAuthStatusUseCase(private val repository: IFundaresRepository) {

    /** One-shot check: resolves synchronously for cold-start routing (< 300 ms). */
    suspend operator fun invoke(): AuthState =
        if (repository.profile.first() != null) AuthState.Authenticated
        else AuthState.Unauthenticated

    /** Continuous observation: emits whenever the session changes (login / logout). */
    fun observe(): Flow<AuthState> = repository.profile.map { profile ->
        if (profile != null) AuthState.Authenticated else AuthState.Unauthenticated
    }
}
