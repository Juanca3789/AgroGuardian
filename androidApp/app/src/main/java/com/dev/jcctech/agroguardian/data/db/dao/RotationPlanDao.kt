package com.dev.jcctech.agroguardian.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dev.jcctech.agroguardian.data.db.entity.RotationPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RotationPlanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRotationPlan(plan: RotationPlanEntity)

    @Query("SELECT * FROM rotation_plan ORDER BY generatedAt DESC")
    fun getRotationPlans(): Flow<List<RotationPlanEntity>>
}