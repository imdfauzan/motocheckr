package com.fauzan.motocheckr.ui.main

import com.fauzan.motocheckr.data.local.entity.FuelLogEntity
import com.fauzan.motocheckr.data.local.entity.MaintenanceLogEntity
import com.fauzan.motocheckr.data.local.entity.VehicleEntity
import com.fauzan.motocheckr.data.remote.dto.VehicleCatalogDto

data class MainState(
    val vehicles: List<VehicleEntity> = emptyList(),
    val catalog: List<VehicleCatalogDto> = emptyList(),
    val selectedVehicle: VehicleEntity? = null,
    val fuelLogs: List<FuelLogEntity> = emptyList(),
    val maintenanceLogs: List<MaintenanceLogEntity> = emptyList(),
    val averageFuelConsumption: Double = 0.0,
    val isLoading: Boolean = false,
    val error: String? = null
)
