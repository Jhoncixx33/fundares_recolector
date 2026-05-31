package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.core.net.toUri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.CollectionLogModel
import com.example.domain.model.CollectionRouteModel
import com.example.domain.model.CollectorProfileModel
import com.example.domain.usecase.CheckAuthStatusUseCase
import com.example.domain.usecase.RecordCollectionUseCase
import com.example.domain.usecase.RegisterCollectorUseCase
import com.example.data.FundaresRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class FundaresViewModel(
    application: Application,
    private val repository: FundaresRepository,
    private val checkAuthStatusUseCase: CheckAuthStatusUseCase,
    private val registerCollectorUseCase: RegisterCollectorUseCase,
    private val recordCollectionUseCase: RecordCollectionUseCase
) : AndroidViewModel(application) {

    // ── Navigation ────────────────────────────────────────────────────────────

    private val _currentScreen = MutableStateFlow<Screen>(Screen.Loading)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val screenStack = mutableListOf<Screen>()

    private val _currentTab = MutableStateFlow(Tab.Dashboard)
    val currentTab: StateFlow<Tab> = _currentTab.asStateFlow()

    // ── Domain data ───────────────────────────────────────────────────────────

    val profile: StateFlow<CollectorProfileModel?> = repository.profile.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    val routes: StateFlow<List<CollectionRouteModel>> = repository.allRoutes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val logs: StateFlow<List<CollectionLogModel>> = repository.allLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    // ── Registration form inputs ──────────────────────────────────────────────

    val fullName = MutableStateFlow("")
    val company = MutableStateFlow("")
    val phoneNumber = MutableStateFlow("")
    val validationCode = MutableStateFlow("")

    // ── Collection detail inputs ──────────────────────────────────────────────

    val isUploadingPhoto = MutableStateFlow(false)
    val uploadedPhotoUrl = MutableStateFlow<String?>(null)
    val photoUploadError = MutableStateFlow<String?>(null)
    val selectedMaterial = MutableStateFlow("Plástico")
    val weightText = MutableStateFlow("")
    val notesText = MutableStateFlow("")
    val showSuccessOverlay = MutableStateFlow(false)

    // ── Init: deterministic auth routing ──────────────────────────────────────

    init {
        viewModelScope.launch {
            // Prepopulate sample routes if DB is empty
            repository.checkAndPrepopulate()

            // One-shot check — resolves before any Screen is composed
            val initialState = checkAuthStatusUseCase()
            _currentScreen.value = when (initialState) {
                is com.example.domain.model.AuthState.Authenticated -> Screen.Dashboard
                else -> Screen.Register
            }

            // Observe subsequent session changes (logout triggers Register)
            checkAuthStatusUseCase.observe()
                .drop(1) // already applied initial state above
                .collect { authState ->
                    if (authState is com.example.domain.model.AuthState.Unauthenticated) {
                        _currentScreen.value = Screen.Register
                        screenStack.clear()
                    }
                }
        }
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    fun navigateTo(screen: Screen) {
        screenStack.add(_currentScreen.value)
        _currentScreen.value = screen
    }

    fun navigateBack() {
        _currentScreen.value = if (screenStack.isNotEmpty()) {
            screenStack.removeAt(screenStack.size - 1)
        } else {
            Screen.Dashboard
        }
    }

    fun selectTab(tab: Tab) {
        _currentTab.value = tab
    }

    // ── Registration ──────────────────────────────────────────────────────────

    fun registerCollector() {
        viewModelScope.launch {
            val result = registerCollectorUseCase(
                fullName = fullName.value,
                company = company.value,
                phoneNumber = phoneNumber.value,
                validationCode = validationCode.value
            )
            if (result is RegisterCollectorUseCase.Result.Success) {
                _currentTab.value = Tab.Dashboard
                _currentScreen.value = Screen.Dashboard
                screenStack.clear()
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.resetAllData()
            fullName.value = ""
            company.value = ""
            phoneNumber.value = ""
            validationCode.value = ""
            _currentScreen.value = Screen.Register
            screenStack.clear()
        }
    }

    // ── Photo picker ──────────────────────────────────────────────────────────

    fun onPhotoPicked(uri: Uri) {
        viewModelScope.launch {
            isUploadingPhoto.value = true
            photoUploadError.value = null
            try {
                val context = getApplication<Application>()
                val result: Pair<String?, String?> = withContext(Dispatchers.IO) {
                    val inputStream = context.contentResolver.openInputStream(uri)
                        ?: return@withContext null to "No se pudo acceder a la imagen"
                    val ext = context.contentResolver.getType(uri)
                        ?.let { if (it.contains("png")) ".png" else ".jpg" } ?: ".jpg"
                    val cacheFile = File(context.cacheDir, "photo_${System.currentTimeMillis()}$ext")
                    inputStream.use { input ->
                        cacheFile.outputStream().use { output -> input.copyTo(output) }
                    }
                    if (cacheFile.length() > 10L * 1024 * 1024) {
                        cacheFile.delete()
                        return@withContext null to "La imagen supera el límite de 10 MB"
                    }
                    cacheFile.toUri().toString() to null
                }
                val (uriStr, error) = result
                if (error != null) photoUploadError.value = error
                else uploadedPhotoUrl.value = uriStr
            } catch (e: Exception) {
                photoUploadError.value = "Error al cargar la imagen"
            } finally {
                isUploadingPhoto.value = false
            }
        }
    }

    fun deletePhoto() {
        uploadedPhotoUrl.value = null
        photoUploadError.value = null
    }

    // ── Collection finalization ───────────────────────────────────────────────

    fun finalizeAndRegister(routeId: Int) {
        val weight = weightText.value.toDoubleOrNull() ?: 0.0
        viewModelScope.launch {
            val result = recordCollectionUseCase(
                routeId = routeId,
                materialType = selectedMaterial.value,
                weightKg = weight,
                notes = notesText.value.trim(),
                photoUriString = uploadedPhotoUrl.value
            )
            if (result is RecordCollectionUseCase.Result.Success) {
                showSuccessOverlay.value = true
                delay(2_000)
                showSuccessOverlay.value = false
                selectedMaterial.value = "Plástico"
                weightText.value = ""
                notesText.value = ""
                uploadedPhotoUrl.value = null
                _currentScreen.value = Screen.Dashboard
                _currentTab.value = Tab.Dashboard
                screenStack.clear()
            }
        }
    }
}

// ── Factory ───────────────────────────────────────────────────────────────────

class FundaresViewModelFactory(
    private val application: Application,
    private val repository: FundaresRepository,
    private val checkAuthStatusUseCase: CheckAuthStatusUseCase,
    private val registerCollectorUseCase: RegisterCollectorUseCase,
    private val recordCollectionUseCase: RecordCollectionUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FundaresViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FundaresViewModel(
                application,
                repository,
                checkAuthStatusUseCase,
                registerCollectorUseCase,
                recordCollectionUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
