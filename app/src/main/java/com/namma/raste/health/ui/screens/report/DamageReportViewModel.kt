package com.namma.raste.health.ui.screens.report

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.namma.raste.health.domain.model.DamageReport
import com.namma.raste.health.domain.model.DamageType
import com.namma.raste.health.domain.model.ReportStatus
import com.namma.raste.health.domain.model.Severity
import com.namma.raste.health.domain.repository.RoadRepository
import com.namma.raste.health.domain.usecase.CalculateHealthScoreUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class DamageReportUiState(
    val currentStep: Int = 1,
    val roadId: Int = 0,
    val siteName: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val address: String = "",
    val damageType: DamageType? = null,
    val severity: Severity? = null,
    val photoPath: String? = null,
    val description: String = "",
    val isSubmitting: Boolean = false,
    val isSubmitted: Boolean = false
)

@HiltViewModel
class DamageReportViewModel @Inject constructor(
    private val repository: RoadRepository,
    private val calculateHealthScoreUseCase: CalculateHealthScoreUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(DamageReportUiState(roadId = savedStateHandle.get<Int>("roadId") ?: 0))
    val uiState = _uiState.asStateFlow()

    init {
        // If we are reporting for an existing road, pre-fill its location data
        val initialRoadId = savedStateHandle.get<Int>("roadId") ?: 0
        if (initialRoadId != 0) {
            viewModelScope.launch {
                repository.getRoadById(initialRoadId)?.let { road ->
                    _uiState.update { it.copy(
                        lat = road.startLat,
                        lng = road.startLng,
                        address = "${road.name}, ${road.talukaName}",
                        currentStep = 2 // Skip Location Step for existing roads
                    ) }
                }
            }
        }
    }

    fun nextStep() {
        if (_uiState.value.currentStep < 5) {
            _uiState.update { it.copy(currentStep = it.currentStep + 1) }
        }
    }

    fun previousStep() {
        if (_uiState.value.currentStep > 1) {
            _uiState.update { it.copy(currentStep = it.currentStep - 1) }
        }
    }

    fun setLocation(lat: Double, lng: Double, address: String? = null) {
        _uiState.update { it.copy(lat = lat, lng = lng, address = address ?: it.address) }
    }

    fun setDamageType(type: DamageType) {
        _uiState.update { it.copy(damageType = type) }
    }

    fun setSeverity(severity: Severity) {
        _uiState.update { it.copy(severity = severity) }
    }

    fun setPhotoPath(path: String?) {
        _uiState.update { it.copy(photoPath = path) }
    }

    fun setDescription(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun setSiteName(name: String) {
        _uiState.update { it.copy(siteName = name) }
    }

    fun submitReport() {
        val state = _uiState.value
        if (state.damageType == null || state.severity == null || state.description.length < 20) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            
            var targetRoadId = state.roadId
            if (targetRoadId == 0) {
                // Create a new road for this new site
                val newRoad = com.namma.raste.health.domain.model.Road(
                    id = 0,
                    name = if (state.siteName.isBlank()) state.address.take(20) else state.siteName,
                    talukaName = "External",
                    districtName = "Dharwad",
                    startLat = state.lat,
                    startLng = state.lng,
                    endLat = state.lat,
                    endLng = state.lng,
                    lengthKm = 0.1,
                    constructionYear = 2024,
                    warrantyEndDate = "2025-01-01",
                    contractorId = 1,
                    healthScore = 100,
                    lastUpdated = System.currentTimeMillis(),
                    photoResId = null,
                    photoPath = state.photoPath
                )
                repository.insertRoads(listOf(newRoad))
                // Find the ID of the road we just inserted
                val allRoads = repository.getAllRoads().first()
                targetRoadId = allRoads.maxByOrNull { it.id }?.id ?: 0
            }

            val report = DamageReport(
                id = 0,
                roadId = targetRoadId,
                reportedBy = "USER_DEVICE",
                damageType = state.damageType,
                severity = state.severity,
                description = state.description,
                photoPath = state.photoPath,
                lat = state.lat,
                lng = state.lng,
                address = state.address,
                timestamp = ZonedDateTime.now().format(DateTimeFormatter.ISO_INSTANT),
                status = ReportStatus.OPEN,
                segmentKm = 0.5f
            )
            repository.insertReport(report)
            if (targetRoadId != 0) {
                calculateHealthScoreUseCase(targetRoadId)
            }
            _uiState.update { it.copy(isSubmitting = false, isSubmitted = true) }
        }
    }
}
