package com.fauzan.motocheckr.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fauzan.motocheckr.data.local.entity.VehicleEntity
import com.fauzan.motocheckr.data.remote.dto.VehicleCatalogDto
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleSetupScreen(
    catalog: List<VehicleCatalogDto>,
    onVehicleSaved: (VehicleEntity) -> Unit
) {
    var selectedBrand by remember { mutableStateOf("") }
    var selectedModel by remember { mutableStateOf<VehicleCatalogDto?>(null) }
    var manualBrand by remember { mutableStateOf("") }
    var manualModel by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("") }
    var manualColor by remember { mutableStateOf("") }
    
    var currentOdo by remember { mutableStateOf("") }
    var cc by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("2020") } // Default 2020

    var brandExpanded by remember { mutableStateOf(false) }
    var modelExpanded by remember { mutableStateOf(false) }
    var colorExpanded by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // Opsi "Lainnya"
    val OTHER = "Lainnya..."
    val brands = catalog.map { it.brand }.distinct().toMutableList().apply { add(OTHER) }
    val models = catalog.filter { it.brand == selectedBrand }.toMutableList().apply { 
        // Create a fake DTO for "Lainnya"
        add(VehicleCatalogDto(model = OTHER)) 
    }
    val colors = listOf("Hitam", "Putih", "Merah", "Biru", "Silver", "Abu-abu", OTHER)

    // Validations
    val isYearValid = (year.toIntOrNull() ?: 0) in 2000..2100
    val isOdoValid = (currentOdo.toIntOrNull() ?: 0) in 0..1000000
    val isCCValid = (cc.toIntOrNull() ?: 0) > 0
    val isBrandSet = selectedBrand.isNotEmpty() && (selectedBrand != OTHER || manualBrand.isNotEmpty())
    val isModelSet = selectedModel != null && (selectedModel?.model != OTHER || manualModel.isNotEmpty())
    val isColorSet = selectedColor.isNotEmpty() && (selectedColor != OTHER || manualColor.isNotEmpty())

    val canSave = isYearValid && isOdoValid && isCCValid && isBrandSet && isModelSet && isColorSet

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Setup Kendaraan", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(scrollState)
        ) {
            Text(
                text = "Lengkapi data kendaraan Anda untuk sinkronisasi dengan spesifikasi resmi.",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(24.dp))

            // Brand Dropdown
            ExposedDropdownMenuBox(
                expanded = brandExpanded,
                onExpandedChange = { brandExpanded = !brandExpanded }
            ) {
                OutlinedTextField(
                    value = selectedBrand,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilih Brand") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = brandExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = brandExpanded,
                    onDismissRequest = { brandExpanded = false }
                ) {
                    brands.forEach { brand ->
                        DropdownMenuItem(
                            text = { Text(brand) },
                            onClick = {
                                selectedBrand = brand
                                selectedModel = null
                                brandExpanded = false
                            }
                        )
                    }
                }
            }
            
            if (selectedBrand == OTHER) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = manualBrand,
                    onValueChange = { manualBrand = it },
                    label = { Text("Masukkan Merk (e.g. Kawasaki)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Model Dropdown
            ExposedDropdownMenuBox(
                expanded = modelExpanded,
                onExpandedChange = { if (selectedBrand.isNotEmpty()) modelExpanded = !modelExpanded }
            ) {
                OutlinedTextField(
                    value = selectedModel?.model ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pilih Model") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = modelExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    enabled = selectedBrand.isNotEmpty()
                )
                ExposedDropdownMenu(
                    expanded = modelExpanded,
                    onDismissRequest = { modelExpanded = false }
                ) {
                    models.forEach { modelDto ->
                        DropdownMenuItem(
                            text = { Text(modelDto.model) },
                            onClick = {
                                selectedModel = modelDto
                                if (modelDto.model != OTHER) {
                                    cc = modelDto.cc.toString()
                                    year = if (modelDto.year > 0) modelDto.year.toString() else "2020"
                                }
                                modelExpanded = false
                            }
                        )
                    }
                }
            }
            
            if (selectedModel?.model == OTHER) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = manualModel,
                    onValueChange = { manualModel = it },
                    label = { Text("Masukkan Nama Model (e.g. Ninja 250)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Warna Dropdown
            ExposedDropdownMenuBox(
                expanded = colorExpanded,
                onExpandedChange = { colorExpanded = !colorExpanded }
            ) {
                OutlinedTextField(
                    value = selectedColor,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Warna Kendaraan") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = colorExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = colorExpanded,
                    onDismissRequest = { colorExpanded = false }
                ) {
                    colors.forEach { color ->
                        DropdownMenuItem(
                            text = { Text(color) },
                            onClick = {
                                selectedColor = color
                                colorExpanded = false
                            }
                        )
                    }
                }
            }
            
            if (selectedColor == OTHER) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = manualColor,
                    onValueChange = { manualColor = it },
                    label = { Text("Masukkan Warna (e.g. Hijau Stabilo)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = cc,
                    onValueChange = { cc = it },
                    label = { Text("CC") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = !isCCValid
                )
                Spacer(modifier = Modifier.width(16.dp))
                OutlinedTextField(
                    value = year,
                    onValueChange = { year = it },
                    label = { Text("Tahun") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = !isYearValid
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = currentOdo,
                onValueChange = { currentOdo = it },
                label = { Text("Odometer Saat Ini (KM)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = !isOdoValid
            )
            if (!isOdoValid && currentOdo.isNotEmpty()) {
                Text("Range Odo: 0 - 1.000.000", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    val modelDto = selectedModel
                    if (modelDto != null) {
                        val finalBrand = if (selectedBrand == OTHER) manualBrand else selectedBrand
                        val finalModel = if (modelDto.model == OTHER) manualModel else modelDto.model
                        val finalColor = if (selectedColor == OTHER) manualColor else selectedColor
                        
                        // Helper to convert Any? to Double safely
                        fun Any?.toSafeDouble(): Double = when (this) {
                            is Double -> this
                            is Long -> this.toDouble()
                            is Int -> this.toDouble()
                            is String -> this.toDoubleOrNull() ?: 0.0
                            else -> 0.0
                        }

                        val vehicle = VehicleEntity(
                            id = UUID.randomUUID().toString(),
                            brand = finalBrand,
                            model = finalModel,
                            cc = cc.toIntOrNull() ?: 0,
                            color = finalColor,
                            year = year.toIntOrNull() ?: 2020,
                            nickname = finalModel,
                            transmissionType = modelDto.transmission.ifEmpty { "Matic" },
                            compressionRatio = modelDto.compression.toSafeDouble(),
                            officialAvgKmL = modelDto.officialavgkml.toSafeDouble(),
                            officialPhotoUrl = modelDto.officialphotourl,
                            lastOilChangeOdo = currentOdo.toIntOrNull() ?: 0,
                            lastServiceOdo = currentOdo.toIntOrNull() ?: 0,
                            currentOdo = currentOdo.toIntOrNull() ?: 0
                        )
                        onVehicleSaved(vehicle)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.large,
                enabled = canSave
            ) {
                Text("Simpan & Masuk Dashboard", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
