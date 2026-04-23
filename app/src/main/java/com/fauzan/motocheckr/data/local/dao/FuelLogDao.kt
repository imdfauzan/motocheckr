package com.fauzan.motocheckr.data.local.dao

import androidx.room.*
import com.fauzan.motocheckr.data.local.entity.FuelLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FuelLogDao {
    @Query("SELECT * FROM fuel_logs WHERE vehicleId = :vehicleId ORDER BY timestamp DESC")
    fun getFuelLogsForVehicle(vehicleId: String): Flow<List<FuelLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFuelLog(fuelLog: FuelLogEntity)

    @Query("SELECT * FROM fuel_logs WHERE isSynced = 0")
    suspend fun getUnsyncedLogs(): List<FuelLogEntity>

    @Update
    suspend fun updateFuelLog(fuelLog: FuelLogEntity)
}
