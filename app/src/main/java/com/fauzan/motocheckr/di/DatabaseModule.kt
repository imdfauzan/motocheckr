package com.fauzan.motocheckr.di

import android.content.Context
import androidx.room.Room
import com.fauzan.motocheckr.data.local.AppDatabase
import com.fauzan.motocheckr.data.local.dao.FuelLogDao
import com.fauzan.motocheckr.data.local.dao.MaintenanceDao
import com.fauzan.motocheckr.data.local.dao.VehicleDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideVehicleDao(db: AppDatabase): VehicleDao = db.vehicleDao

    @Provides
    fun provideFuelLogDao(db: AppDatabase): FuelLogDao = db.fuelLogDao

    @Provides
    fun provideMaintenanceDao(db: AppDatabase): MaintenanceDao = db.maintenanceDao
}
