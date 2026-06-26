package com.dev.jcctech.agroguardian.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dev.jcctech.agroguardian.data.db.entity.SoilConditionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SoilConditionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSoilCondition(condition: SoilConditionEntity)

    @Query("SELECT * FROM soil_conditions ORDER BY date DESC")
    fun getSoilConditions(): Flow<List<SoilConditionEntity>>
}