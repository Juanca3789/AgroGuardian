package com.dev.jcctech.agroguardian.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dev.jcctech.agroguardian.data.db.entity.ParcelStateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ParcelStateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertParcelState(state: ParcelStateEntity)

    @Query("SELECT * FROM parcel_state ORDER BY timestamp DESC")
    fun getParcelStates(): Flow<List<ParcelStateEntity>>
}