package com.fauzan.motocheckr.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fuel_logs")
data class FuelLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val remoteId: String? = null, // Document ID from Firestore
    val vehicleId: String,
    val odometer: Int,
    val liters: Double,
    val pricePerLiter: Int,
    val timestamp: Long,
    val isSynced: Boolean = false
)
