package com.fauzan.motocheckr.data.repository

import com.fauzan.motocheckr.data.local.dao.FuelLogDao
import com.fauzan.motocheckr.data.local.dao.MaintenanceDao
import com.fauzan.motocheckr.data.local.dao.VehicleDao
import com.fauzan.motocheckr.data.local.entity.FuelLogEntity
import com.fauzan.motocheckr.data.local.entity.MaintenanceLogEntity
import com.fauzan.motocheckr.data.local.entity.VehicleEntity
import com.fauzan.motocheckr.data.remote.dto.VehicleCatalogDto
import com.fauzan.motocheckr.domain.repository.VehicleRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class VehicleRepositoryImpl @Inject constructor(
    private val vehicleDao: VehicleDao,
    private val fuelLogDao: FuelLogDao,
    private val maintenanceDao: MaintenanceDao,
    private val firestore: FirebaseFirestore
) : VehicleRepository {

    override fun getVehicles(): Flow<List<VehicleEntity>> = vehicleDao.getAllVehicles()

    override suspend fun getVehicleById(id: String): VehicleEntity? = vehicleDao.getVehicleById(id)

    override suspend fun insertVehicle(vehicle: VehicleEntity) {
        vehicleDao.insertVehicle(vehicle)
        // Basic sync logic could be added here or via a dedicated worker
    }

    override suspend fun getVehicleCatalog(): List<VehicleCatalogDto> {
        return try {
            firestore.collection("vehicle_catalog")
                .get()
                .await()
                .toObjects(VehicleCatalogDto::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun getFuelLogs(vehicleId: String): Flow<List<FuelLogEntity>> = 
        fuelLogDao.getFuelLogsForVehicle(vehicleId)

    override suspend fun addFuelLog(fuelLog: FuelLogEntity) {
        fuelLogDao.insertFuelLog(fuelLog)
    }

    override fun getMaintenanceLogs(vehicleId: String): Flow<List<MaintenanceLogEntity>> =
        maintenanceDao.getMaintenanceLogsForVehicle(vehicleId)

    override suspend fun updateMaintenanceLog(log: MaintenanceLogEntity) {
        maintenanceDao.updateMaintenanceLog(log)
    }

    override suspend fun syncWithFirestore() {
        // Implementation for syncing unsynced logs to Firestore
        // This is a placeholder for the sync engine logic
    }
}
