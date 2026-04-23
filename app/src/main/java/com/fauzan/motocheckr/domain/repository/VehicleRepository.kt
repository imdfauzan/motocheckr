package com.fauzan.motocheckr.domain.repository

import com.fauzan.motocheckr.data.local.entity.FuelLogEntity
import com.fauzan.motocheckr.data.local.entity.MaintenanceLogEntity
import com.fauzan.motocheckr.data.local.entity.VehicleEntity
import com.fauzan.motocheckr.data.remote.dto.VehicleCatalogDto
import kotlinx.coroutines.flow.Flow

interface VehicleRepository {
    fun getVehicles(): Flow<List<VehicleEntity>>
    suspend fun getVehicleById(id: String): VehicleEntity?
    suspend fun insertVehicle(vehicle: VehicleEntity)
    
    suspend fun getVehicleCatalog(): List<VehicleCatalogDto>
    
    fun getFuelLogs(vehicleId: String): Flow<List<FuelLogEntity>>
    suspend fun addFuelLog(fuelLog: FuelLogEntity)
    
    fun getMaintenanceLogs(vehicleId: String): Flow<List<MaintenanceLogEntity>>
    suspend fun updateMaintenanceLog(log: MaintenanceLogEntity)
    
    suspend fun syncWithFirestore()
}
