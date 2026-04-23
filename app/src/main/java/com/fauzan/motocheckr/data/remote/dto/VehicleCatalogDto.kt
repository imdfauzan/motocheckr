package com.fauzan.motocheckr.data.remote.dto

data class VehicleCatalogDto(
    val id: Int = 0,
    val brand: String = "",
    val model: String = "",
    val cc: Int = 0,
    val color: String = "",
    val transmission: String = "",
    val compression: Any? = 0.0, // Using Any to handle Long/Double from Firestore
    val officialavgkml: Any? = 0.0,
    val officialphotourl: String = "",
    val year: Int = 0
)
