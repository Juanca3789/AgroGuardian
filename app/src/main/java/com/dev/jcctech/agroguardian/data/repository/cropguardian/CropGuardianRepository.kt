package com.dev.jcctech.agroguardian.data.repository.cropguardian

import com.dev.jcctech.agroguardian.data.db.entity.DiagnosisRecordEntity
import kotlinx.coroutines.flow.Flow

interface CropGuardianRepository {
    fun getDiagnosisHistory(): Flow<List<DiagnosisRecordEntity>>
    suspend fun insertDiagnosis(record: DiagnosisRecordEntity)
}