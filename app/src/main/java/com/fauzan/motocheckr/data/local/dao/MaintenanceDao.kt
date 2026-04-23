package com.fauzan.motocheckr.data.local.dao

import androidx.room.*
import com.fauzan.motocheckr.data.local.entity.MaintenanceLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MaintenanceDao {
    @Query("SELECT * FROM maintenance_logs WHERE vehicleId = :vehicleId")
    fun getMaintenanceLogsForVehicle(vehicleId: String): Flow<List<MaintenanceLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaintenanceLog(log: MaintenanceLogEntity)

    @Update
    suspend fun updateMaintenanceLog(log: MaintenanceLogEntity)
}
