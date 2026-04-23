package com.fauzan.motocheckr.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.fauzan.motocheckr.data.local.dao.FuelLogDao
import com.fauzan.motocheckr.data.local.dao.MaintenanceDao
import com.fauzan.motocheckr.data.local.dao.VehicleDao
import com.fauzan.motocheckr.data.local.entity.FuelLogEntity
import com.fauzan.motocheckr.data.local.entity.MaintenanceLogEntity
import com.fauzan.motocheckr.data.local.entity.VehicleEntity

@Database(
    entities = [
        VehicleEntity::class,
        FuelLogEntity::class,
        MaintenanceLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val vehicleDao: VehicleDao
    abstract val fuelLogDao: FuelLogDao
    abstract val maintenanceDao: MaintenanceDao

    companion object {
        const val DATABASE_NAME = "motocheckr_db"
    }
}
