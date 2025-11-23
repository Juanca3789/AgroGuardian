package com.dev.jcctech.agroguardian.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dev.jcctech.agroguardian.data.db.entity.CropEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CropDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrop(crop: CropEntity)

    @Query("SELECT * FROM crops ORDER BY startDate DESC")
    fun getAllCrops(): Flow<List<CropEntity>>
}

