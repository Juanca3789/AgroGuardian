package com.dev.jcctech.agroguardian.data.repository.agribrain

import com.dev.jcctech.agroguardian.data.db.dao.CropDao
import com.dev.jcctech.agroguardian.data.db.dao.ParcelStateDao
import com.dev.jcctech.agroguardian.data.db.dao.RotationPlanDao
import com.dev.jcctech.agroguardian.data.db.dao.SoilConditionDao
import com.dev.jcctech.agroguardian.data.db.dao.WeatherDao
import com.dev.jcctech.agroguardian.data.db.entity.CropEntity
import com.dev.jcctech.agroguardian.data.db.entity.ParcelStateEntity
import com.dev.jcctech.agroguardian.data.db.entity.RotationPlanEntity
import com.dev.jcctech.agroguardian.data.db.entity.SoilConditionEntity
import com.dev.jcctech.agroguardian.data.db.entity.WeatherEntity
import kotlinx.coroutines.flow.Flow

class AndroidAgriBrainRepository(
    private val cropDao: CropDao,
    private val parcelStateDao: ParcelStateDao,
    private val rotationPlanDao: RotationPlanDao,
    private val soilConditionDao: SoilConditionDao,
    private val weatherDao: WeatherDao
) : AgriBrainRepository {

    override fun getCrops(): Flow<List<CropEntity>> = cropDao.getAllCrops()
    override suspend fun insertCrop(crop: CropEntity) = cropDao.insertCrop(crop)

    override fun getParcelStates(): Flow<List<ParcelStateEntity>> = parcelStateDao.getParcelStates()
    override suspend fun insertParcelState(state: ParcelStateEntity) = parcelStateDao.insertParcelState(state)

    override fun getRotationPlans(): Flow<List<RotationPlanEntity>> = rotationPlanDao.getRotationPlans()
    override suspend fun insertRotationPlan(plan: RotationPlanEntity) = rotationPlanDao.insertRotationPlan(plan)

    override fun getSoilConditions(): Flow<List<SoilConditionEntity>> = soilConditionDao.getSoilConditions()
    override suspend fun insertSoilCondition(condition: SoilConditionEntity) = soilConditionDao.insertSoilCondition(condition)
    override fun getWeather(): Flow<List<WeatherEntity>> = weatherDao.getAllWeather()
}