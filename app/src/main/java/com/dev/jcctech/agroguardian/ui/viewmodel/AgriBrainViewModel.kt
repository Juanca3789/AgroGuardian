package com.dev.jcctech.agroguardian.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.dev.jcctech.agroguardian.data.db.entity.CropEntity
import com.dev.jcctech.agroguardian.data.db.entity.ParcelStateEntity
import com.dev.jcctech.agroguardian.data.db.entity.RotationPlanEntity
import com.dev.jcctech.agroguardian.data.db.entity.SoilConditionEntity
import com.dev.jcctech.agroguardian.data.repository.agribrain.AgriBrainRepository
import com.dev.jcctech.agroguardian.data.state.CrudState
import com.dev.jcctech.agroguardian.data.state.CrudStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AgriBrainUiState(
    val crops: List<CropEntity> = emptyList(),
    val soil: SoilConditionEntity? = null,
    val plans: List<EnrichedRotationPlan> = emptyList(),
    val parcelStates: List<ParcelStateEntity> = emptyList()
)

data class EnrichedRotationPlan(
    val id: Int,
    val generatedAt: Long,
    val consideredCrops: List<CropEntity>,
    val recommendedSequence: List<CropEntity>,
    val rationale: String
)

data class SoilConditionFormState(
    val enabled: Boolean = false,
    val date: Long? = null,
    val type: String = "",
    val ph: Double? = null,
    val organicMatter: Double? = null,
    val drainage: String = ""
)

data class ProjectionFormState(
    val name: String = "",
    val type: String = "",
    val startDate: Long? = null,
    val endDate: Long? = null,
    val soil: SoilConditionFormState = SoilConditionFormState()
)

data class ParcelFormState(
    val practice: String = "",
    val result: String = "",
    val diagnosis: String = "",
    val soil: SoilConditionFormState = SoilConditionFormState()
)


class AgriBrainViewModel(
    private val repository: AgriBrainRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AgriBrainUiState())
    val uiState: StateFlow<AgriBrainUiState> = _uiState.asStateFlow()

    private val _projectionForm = MutableStateFlow(ProjectionFormState())
    val projectionForm: StateFlow<ProjectionFormState> = _projectionForm.asStateFlow()

    private val _parcelForm = MutableStateFlow(ParcelFormState())
    val parcelForm: StateFlow<ParcelFormState> = _parcelForm.asStateFlow()

    private val _crudState = MutableStateFlow(CrudState())
    val crudState: StateFlow<CrudState> = _crudState.asStateFlow()

    val enrichedPlans: Flow<List<EnrichedRotationPlan>> =
        combine(
            repository.getRotationPlans(),
            repository.getCrops()
        ) { plans, crops ->
            plans.map { plan ->
                EnrichedRotationPlan(
                    id = plan.id,
                    generatedAt = plan.generatedAt,
                    consideredCrops = plan.consideredCrops.mapNotNull { id -> crops.find { it.id == id } },
                    recommendedSequence = plan.recommendedSequence.mapNotNull { id -> crops.find { it.id == id } },
                    rationale = plan.rationale
                )
            }
        }

    init {
        viewModelScope.launch {
            repository.getCrops().collect { crops ->
                _uiState.update { it.copy(crops = crops) }
            }
        }
        viewModelScope.launch {
            repository.getSoilConditions().collect { soils ->
                _uiState.update { it.copy(soil = soils.firstOrNull()) }
            }
        }

        viewModelScope.launch {
            repository.getParcelStates().collect { states ->
                _uiState.update { it.copy(parcelStates = states) }
            }
        }

        viewModelScope.launch {
            enrichedPlans.collect { enriched ->
                _uiState.update { it.copy(plans = enriched) }
            }
        }
    }

    fun generatePlan() {
        viewModelScope.launch {
            val newPlan = RotationPlanEntity(
                generatedAt = System.currentTimeMillis(),
                consideredCrops = _uiState.value.crops.map { it.id },
                recommendedSequence = listOf(),
                rationale = "Generado automáticamente"
            )
            repository.insertRotationPlan(newPlan)
        }
    }

    fun exportCsv() { /* lógica de exportación */ }
    fun exportPdf() { /* lógica de exportación */ }
    fun share() { /* lógica de compartir */ }

    fun onProjectionName(value: String) = _projectionForm.update { it.copy(name = value) }
    fun onProjectionType(value: String) = _projectionForm.update { it.copy(type = value) }
    fun onProjectionStartDate(value: Long) = _projectionForm.update { it.copy(startDate = value) }
    fun onProjectionEndDate(value: Long?) = _projectionForm.update { it.copy(endDate = value) }

    fun onProjectionSoilEnabled(enabled: Boolean) = _projectionForm.update { it.copy(soil = it.soil.copy(enabled = enabled)) }
    fun onProjectionSoilDate(value: Long) = _projectionForm.update { it.copy(soil = it.soil.copy(date = value)) }
    fun onProjectionSoilType(value: String) = _projectionForm.update { it.copy(soil = it.soil.copy(type = value)) }
    fun onProjectionSoilPh(value: Double?) = _projectionForm.update { it.copy(soil = it.soil.copy(ph = value)) }
    fun onProjectionSoilOrganicMatter(value: Double?) = _projectionForm.update { it.copy(soil = it.soil.copy(organicMatter = value)) }
    fun onProjectionSoilDrainage(value: String) = _projectionForm.update { it.copy(soil = it.soil.copy(drainage = value)) }

    fun onParcelPractice(value: String) = _parcelForm.update { it.copy(practice = value) }
    fun onParcelResult(value: String) = _parcelForm.update { it.copy(result = value) }
    fun onParcelDiagnosis(value: String) = _parcelForm.update { it.copy(diagnosis = value) }

    fun onParcelSoilEnabled(enabled: Boolean) = _parcelForm.update { it.copy(soil = it.soil.copy(enabled = enabled)) }
    fun onParcelSoilDate(value: Long) = _parcelForm.update { it.copy(soil = it.soil.copy(date = value)) }
    fun onParcelSoilType(value: String) = _parcelForm.update { it.copy(soil = it.soil.copy(type = value)) }
    fun onParcelSoilPh(value: Double?) = _parcelForm.update { it.copy(soil = it.soil.copy(ph = value)) }
    fun onParcelSoilOrganicMatter(value: Double?) = _parcelForm.update { it.copy(soil = it.soil.copy(organicMatter = value)) }
    fun onParcelSoilDrainage(value: String) = _parcelForm.update { it.copy(soil = it.soil.copy(drainage = value)) }

    fun saveProjection(navController: NavController) {
        viewModelScope.launch {
            _crudState.value = CrudState(CrudStatus.Loading)
            try {
                val s = _projectionForm.value
                val crop = CropEntity(
                    name = s.name.trim(),
                    type = s.type.trim(),
                    startDate = s.startDate ?: System.currentTimeMillis(),
                    endDate = s.endDate
                )
                repository.insertCrop(crop)

                if (s.soil.enabled) {
                    val soil = SoilConditionEntity(
                        date = s.soil.date ?: System.currentTimeMillis(),
                        type = s.soil.type.trim(),
                        ph = s.soil.ph,
                        organicMatter = s.soil.organicMatter,
                        drainage = s.soil.drainage.ifBlank { null }
                    )
                    repository.insertSoilCondition(soil)
                }

                _crudState.value = CrudState(CrudStatus.Success)
                navController.popBackStack()
            } catch (e: Exception) {
                _crudState.value = CrudState(CrudStatus.Error, e.message)
            }
        }
    }

    fun saveParcel(navController: NavController) {
        viewModelScope.launch {
            _crudState.value = CrudState(CrudStatus.Loading)
            try {
                val s = _parcelForm.value
                val parcel = ParcelStateEntity(
                    practice = s.practice.trim(),
                    result = s.result.ifBlank { null },
                    diagnosis = s.diagnosis.ifBlank { null },
                    timestamp = System.currentTimeMillis()
                )
                repository.insertParcelState(parcel)

                if (s.soil.enabled) {
                    val soil = SoilConditionEntity(
                        date = s.soil.date ?: System.currentTimeMillis(),
                        type = s.soil.type.trim(),
                        ph = s.soil.ph,
                        organicMatter = s.soil.organicMatter,
                        drainage = s.soil.drainage.ifBlank { null }
                    )
                    repository.insertSoilCondition(soil)
                }

                _crudState.value = CrudState(CrudStatus.Success)
                navController.popBackStack()
            } catch (e: Exception) {
                _crudState.value = CrudState(CrudStatus.Error, e.message)
            }
        }
    }
}