package com.dev.jcctech.agroguardian.data.repository.cropguardian

import com.dev.jcctech.agroguardian.data.db.entity.DiagnosisRecord
import kotlinx.coroutines.flow.Flow

interface CropGuardianRepository {
    fun getDiagnosisHistory(): Flow<List<DiagnosisRecord>>
    suspend fun insertDiagnosis(record: DiagnosisRecord)
}