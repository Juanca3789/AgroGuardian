package com.dev.jcctech.agroguardian.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.dev.jcctech.agroguardian.data.db.entity.CropEntity
import com.dev.jcctech.agroguardian.data.db.entity.ParcelStateEntity
import com.dev.jcctech.agroguardian.data.db.entity.RotationPlanEntity
import com.dev.jcctech.agroguardian.data.db.entity.SoilConditionEntity
import com.dev.jcctech.agroguardian.data.db.entity.WeatherEntity
import com.dev.jcctech.agroguardian.data.repository.agribrain.AgriBrainRepository
import com.dev.jcctech.agroguardian.data.state.CrudState
import com.dev.jcctech.agroguardian.data.state.CrudStatus
import com.dev.jcctech.agroguardian.data.state.RotationScorer
import com.dev.jcctech.agroguardian.data.state.TopsisCriterion
import com.dev.jcctech.agroguardian.data.state.TopsisInput
import com.dev.jcctech.agroguardian.data.state.TopsisResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AgriBrainUiState(
    val crops: List<CropEntity> = emptyList(),
    val soil: SoilConditionEntity? = null,
    val plans: List<EnrichedRotationPlan> = emptyList(),
    val parcelStates: List<ParcelStateEntity> = emptyList(),
    val weather: List<WeatherEntity> = emptyList()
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

        viewModelScope.launch {
            repository.getWeather().collect { states ->
                _uiState.update { it.copy(weather = states) }
            }
        }
    }

    fun generatePlan(
        soil: SoilConditionEntity?,
        parcel: ParcelStateEntity?,
        weather: List<WeatherEntity>
    ) {
        viewModelScope.launch {
            val candidates = _uiState.value.crops

            val criteria = listOf(
                TopsisCriterion("soil", isBenefit = true, weight = 0.30),
                TopsisCriterion("rotation", isBenefit = true, weight = 0.25),
                TopsisCriterion("weather", isBenefit = true, weight = 0.20),
                TopsisCriterion("parcel", isBenefit = true, weight = 0.15),
                TopsisCriterion("time", isBenefit = true, weight = 0.10)
            )

            val inputs = buildDecisionMatrix(
                candidates = candidates,
                soil = soil,
                recentCrops = candidates.takeLast(2),
                weather = weather,
                parcel = parcel,
                targetStart = System.currentTimeMillis(),
                targetEnd = null
            )

            val ranked = topsis(inputs, criteria)

            val newPlan = RotationPlanEntity(
                generatedAt = System.currentTimeMillis(),
                consideredCrops = candidates.map { it.id },
                recommendedSequence = ranked.map { it.cropId },
                rationale = "Generado automáticamente con TOPSIS determinista"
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

    private fun buildDecisionMatrix(
        candidates: List<CropEntity>,
        soil: SoilConditionEntity?,
        recentCrops: List<CropEntity>,
        weather: List<WeatherEntity>,
        parcel: ParcelStateEntity?,
        targetStart: Long,
        targetEnd: Long?
    ): List<TopsisInput> {
        return candidates.map { c ->
            val scores = doubleArrayOf(
                RotationScorer.soilScore(c, soil),
                RotationScorer.rotationScore(c, recentCrops),
                RotationScorer.weatherScore(c, weather),
                RotationScorer.parcelScore(parcel),
                RotationScorer.timeScore(c, targetStart, targetEnd)
            )
            TopsisInput(cropId = c.id, scores = scores)
        }
    }

    fun topsis(
        inputs: List<TopsisInput>,
        criteria: List<TopsisCriterion>
    ): List<TopsisResult> {
        val n = inputs.size
        val m = criteria.size
        val X = Array(n) { DoubleArray(m) }
        for (i in 0 until n) for (j in 0 until m) X[i][j] = inputs[i].scores[j]

        val R = Array(n) { DoubleArray(m) }
        for (j in 0 until m) {
            var denom = 0.0
            for (i in 0 until n) denom += X[i][j] * X[i][j]
            denom = kotlin.math.sqrt(denom)
            for (i in 0 until n) R[i][j] = if (denom == 0.0) 0.0 else X[i][j] / denom
        }

        val V = Array(n) { DoubleArray(m) }
        for (i in 0 until n) for (j in 0 until m) V[i][j] = R[i][j] * criteria[j].weight

        val vPlus = DoubleArray(m)
        val vMinus = DoubleArray(m)
        for (j in 0 until m) {
            val col = DoubleArray(n) { i -> V[i][j] }
            vPlus[j] = if (criteria[j].isBenefit) col.maxOrNull() ?: 0.0 else col.minOrNull() ?: 0.0
            vMinus[j] = if (criteria[j].isBenefit) col.minOrNull() ?: 0.0 else col.maxOrNull() ?: 0.0
        }

        val results = mutableListOf<TopsisResult>()
        for (i in 0 until n) {
            var sPlus = 0.0
            var sMinus = 0.0
            for (j in 0 until m) {
                sPlus += (V[i][j] - vPlus[j]).let { it * it }
                sMinus += (V[i][j] - vMinus[j]).let { it * it }
            }
            sPlus = kotlin.math.sqrt(sPlus)
            sMinus = kotlin.math.sqrt(sMinus)
            val c = if (sPlus + sMinus == 0.0) 0.0 else sMinus / (sPlus + sMinus)
            results += TopsisResult(inputs[i].cropId, c)
        }
        return results.sortedByDescending { it.closeness }
    }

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