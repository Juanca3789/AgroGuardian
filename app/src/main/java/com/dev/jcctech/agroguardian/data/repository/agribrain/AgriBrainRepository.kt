package com.dev.jcctech.agroguardian.data.repository.agribrain

import com.dev.jcctech.agroguardian.data.db.entity.CropEntity
import com.dev.jcctech.agroguardian.data.db.entity.ParcelStateEntity
import com.dev.jcctech.agroguardian.data.db.entity.RotationPlanEntity
import com.dev.jcctech.agroguardian.data.db.entity.SoilConditionEntity
import com.dev.jcctech.agroguardian.data.db.entity.WeatherEntity
import kotlinx.coroutines.flow.Flow

interface AgriBrainRepository {
    fun getCrops(): Flow<List<CropEntity>>
    suspend fun insertCrop(crop: CropEntity)

    fun getParcelStates(): Flow<List<ParcelStateEntity>>
    suspend fun insertParcelState(state: ParcelStateEntity)

    fun getRotationPlans(): Flow<List<RotationPlanEntity>>
    suspend fun insertRotationPlan(plan: RotationPlanEntity)

    fun getSoilConditions(): Flow<List<SoilConditionEntity>>
    suspend fun insertSoilCondition(condition: SoilConditionEntity)

    fun getWeather(): Flow<List<WeatherEntity>>
}