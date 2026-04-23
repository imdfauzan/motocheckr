package com.fauzan.motocheckr.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey
    val id: String, // Document ID from Firestore
    val brand: String,
    val model: String,
    val cc: Int,
    val color: String,
    val year: Int,
    val nickname: String,
    val transmissionType: String, // "Matic" | "Manual"
    val compressionRatio: Double,
    val officialAvgKmL: Double,
    val officialPhotoUrl: String,
    val lastOilChangeOdo: Int,
    val lastServiceOdo: Int,
    val currentOdo: Int,
    val isSynced: Boolean = true
)
