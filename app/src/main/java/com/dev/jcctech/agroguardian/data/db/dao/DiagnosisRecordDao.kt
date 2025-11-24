package com.dev.jcctech.agroguardian.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dev.jcctech.agroguardian.data.db.entity.DiagnosisRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DiagnosisRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: DiagnosisRecordEntity)

    @Query("SELECT * FROM diagnosis_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<DiagnosisRecordEntity>>
}