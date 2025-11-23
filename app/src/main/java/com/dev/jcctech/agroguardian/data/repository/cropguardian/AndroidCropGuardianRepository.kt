package com.dev.jcctech.agroguardian.data.repository.cropguardian

import com.dev.jcctech.agroguardian.data.db.dao.DiagnosisRecordDao
import com.dev.jcctech.agroguardian.data.db.entity.DiagnosisRecord
import kotlinx.coroutines.flow.Flow

class AndroidCropGuardianRepository(
    private val diagnosisRecordDao: DiagnosisRecordDao
) : CropGuardianRepository {

    override fun getDiagnosisHistory(): Flow<List<DiagnosisRecord>> =
        diagnosisRecordDao.getAllRecords()

    override suspend fun insertDiagnosis(record: DiagnosisRecord) =
        diagnosisRecordDao.insert(record)
}