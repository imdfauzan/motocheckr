package com.fauzan.motocheckr.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "maintenance_logs")
data class MaintenanceLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val vehicleId: String,
    val type: String, // "EngineOil", "GearOil", "Transmission"
    val lastKm: Int,
    val intervalKm: Int,
    val isSynced: Boolean = false
)
