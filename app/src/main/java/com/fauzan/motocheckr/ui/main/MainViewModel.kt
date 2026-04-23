package com.fauzan.motocheckr.ui.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fauzan.motocheckr.data.local.entity.FuelLogEntity
import com.fauzan.motocheckr.data.local.entity.VehicleEntity
import com.fauzan.motocheckr.domain.repository.VehicleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: VehicleRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    // --- PERSISTENCE: Fuel Input State moved to ViewModel ---
    var fuelInputOdo by mutableStateOf("")
    var fuelInputTotalPrice by mutableStateOf("")
    var fuelInputPricePerLiter by mutableStateOf("")
    var fuelInputSelectedRon by mutableStateOf("RON 92")
    var fuelInputTimestamp by mutableLongStateOf(System.currentTimeMillis())

    init {
        loadData()
        fetchCatalog()
    }

    private fun fetchCatalog() {
        viewModelScope.launch {
            val catalog = repository.getVehicleCatalog()
            _state.update { it.copy(catalog = catalog) }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            
            repository.getVehicles().collectLatest { vehicles ->
                val selected = vehicles.firstOrNull() 
                _state.update { 
                    it.copy(
                        vehicles = vehicles,
                        selectedVehicle = selected,
                        isLoading = false
                    )
                }
                
                if (selected != null) {
                    loadLogs(selected.id)
                }
            }
        }
    }

    private fun loadLogs(vehicleId: String) {
        viewModelScope.launch {
            combine(
                repository.getFuelLogs(vehicleId),
                repository.getMaintenanceLogs(vehicleId)
            ) { fuelLogs, maintenanceLogs ->
                _state.update {
                    it.copy(
                        fuelLogs = fuelLogs,
                        maintenanceLogs = maintenanceLogs,
                        averageFuelConsumption = calculateAverageFuel(fuelLogs)
                    )
                }
            }.collect()
        }
    }

    private fun calculateAverageFuel(logs: List<FuelLogEntity>): Double {
        if (logs.size < 2) return 0.0
        val sortedLogs = logs.sortedBy { it.odometer }
        val totalDistance = sortedLogs.last().odometer - sortedLogs.first().odometer
        val totalLiters = sortedLogs.drop(1).sumOf { it.liters }
        return if (totalLiters > 0) totalDistance / totalLiters else 0.0
    }

    fun addFuelLog() {
        val currentVehicle = _state.value.selectedVehicle ?: return
        val odo = fuelInputOdo.toIntOrNull() ?: 0
        val total = fuelInputTotalPrice.toDoubleOrNull() ?: 0.0
        val priceL = fuelInputPricePerLiter.toIntOrNull() ?: 1
        
        if (odo > 0 && total > 0) {
            viewModelScope.launch {
                val liters = total / priceL
                val newLog = FuelLogEntity(
                    vehicleId = currentVehicle.id,
                    odometer = odo,
                    liters = liters,
                    pricePerLiter = priceL,
                    timestamp = fuelInputTimestamp
                )
                repository.addFuelLog(newLog)
                
                if (odo > currentVehicle.currentOdo) {
                    repository.insertVehicle(currentVehicle.copy(currentOdo = odo))
                }
                
                // Clear input only on SUCCESSFUL save
                resetFuelInput()
            }
        }
    }

    fun resetFuelInput() {
        fuelInputOdo = ""
        fuelInputTotalPrice = ""
        fuelInputPricePerLiter = ""
        fuelInputSelectedRon = "RON 92"
        fuelInputTimestamp = System.currentTimeMillis()
    }

    fun selectVehicle(vehicle: VehicleEntity) {
        _state.update { it.copy(selectedVehicle = vehicle) }
        loadLogs(vehicle.id)
    }

    fun saveNewVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            repository.insertVehicle(vehicle)
        }
    }
}
