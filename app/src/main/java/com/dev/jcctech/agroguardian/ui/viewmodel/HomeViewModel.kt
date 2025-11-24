package com.dev.jcctech.agroguardian.ui.viewmodel

import com.dev.jcctech.agroguardian.data.db.entity.DiagnosisRecordEntity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.jcctech.agroguardian.data.repository.cropguardian.CropGuardianRepository
import kotlinx.coroutines.flow.*

class HomeViewModel(
    repository: CropGuardianRepository
) : ViewModel() {

    val totalRecords: StateFlow<Int> =
        repository.getDiagnosisHistory()
            .map { it.size }
            .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    val lastDiagnosis: StateFlow<DiagnosisRecordEntity?> =
        repository.getDiagnosisHistory()
            .map { it.firstOrNull() }
            .stateIn(viewModelScope, SharingStarted.Lazily, null)

    // Tip del día (puede ser dinámico en el futuro)
    private val _tipOfDay = MutableStateFlow(
        "Recuerda revisar tus cultivos después de la lluvia para detectar signos tempranos de hongos."
    )
    val tipOfDay: StateFlow<String> = _tipOfDay
}