package com.fauzan.motocheckr.data.remote.dto

import com.google.firebase.Timestamp
import java.util.Date

data class FuelLogDto(
    val odometer: Int = 0,
    val liters: Double = 0.0,
    val price_per_liter: Int = 0,
    val timestamp: Timestamp = Timestamp(Date())
)
