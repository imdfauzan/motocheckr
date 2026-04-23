package com.fauzan.motocheckr.ui.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.fauzan.motocheckr.ui.components.GlassBox
import com.fauzan.motocheckr.ui.main.components.FuelInputBottomSheet
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: MainViewModel
) {
    val state by viewModel.state.collectAsState()
    var showInputSheet by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showInputSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                // Changed icon to Gas Station
                Icon(Icons.Default.LocalGasStation, contentDescription = "Add Fuel Log")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)) {
            
            // Fixed Background: Blur increased to 10dp for better contrast
            state.selectedVehicle?.officialPhotoUrl?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = "Vehicle Background",
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(10.dp), 
                    contentScale = ContentScale.Crop,
                    alpha = 0.6f
                )
            }

            // Top Menu Circles (Fixed with Surface onClick)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Switch Vehicle Menu
                Surface(
                    onClick = { /* TODO: Implement Switch logic */ }, 
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.DirectionsBike,
                            contentDescription = "Switch Vehicle",
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                // Settings/Personalization Menu
                Surface(
                    onClick = { /* TODO: Implement Settings logic */ }, 
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Personalization",
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(60.dp))
                
                Text(
                    text = state.selectedVehicle?.nickname ?: "MotoCheckr",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black 
                )
                
                Spacer(modifier = Modifier.height(32.dp))

                // Health Score Card (REDUCED ROUNDED CORNERS: 20dp)
                state.selectedVehicle?.let { vehicle ->
                    val efficiencyDeviance = if (vehicle.officialAvgKmL > 0) {
                        (state.averageFuelConsumption / vehicle.officialAvgKmL) * 10
                    } else 0.0
                    
                    GlassBox(
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(20.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Vehicle Health", 
                                    fontSize = 14.sp, 
                                    color = Color.Black.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = String.format(Locale.getDefault(), "%.1f / 10", efficiencyDeviance.coerceIn(0.0, 10.0)),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                            CircularProgressIndicator(
                                progress = { (efficiencyDeviance / 10).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.size(48.dp),
                                strokeWidth = 6.dp,
                                color = if (efficiencyDeviance > 7) Color.Green else if (efficiencyDeviance > 4) Color.Yellow else Color.Red
                            )
                        }
                    }
                }

                // Stats Card (REDUCED ROUNDED CORNERS: 20dp)
                GlassBox(
                    cornerRadius = 20.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Fuel Efficiency",
                            fontSize = 18.sp,
                            color = Color.Black.copy(alpha = 0.7f)
                        )
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f KM/L", state.averageFuelConsumption),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        state.selectedVehicle?.let { vehicle ->
                            val diff = state.averageFuelConsumption - vehicle.officialAvgKmL
                            val diffText = if (diff >= 0) "+${String.format(Locale.getDefault(), "%.1f", diff)}" else String.format(Locale.getDefault(), "%.1f", diff)
                            Text(
                                text = "$diffText vs Official (${vehicle.officialAvgKmL})",
                                fontSize = 14.sp,
                                color = if (diff >= 0) Color(0xFF008000) else Color.Red,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(modifier = Modifier.fillMaxWidth()) {
                    GlassBox(
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(100.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Current Odo", 
                                fontSize = 12.sp, 
                                color = Color.Black.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "${state.selectedVehicle?.currentOdo ?: 0} KM", 
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    GlassBox(
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(100.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Next Oil", 
                                fontSize = 12.sp, 
                                color = Color.Black.copy(alpha = 0.6f)
                            )
                            val nextOil = (state.selectedVehicle?.lastOilChangeOdo ?: 0) + 2000
                            Text(
                                text = "$nextOil KM", 
                                fontWeight = FontWeight.Bold, 
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }

        if (showInputSheet) {
            FuelInputBottomSheet(
                viewModel = viewModel,
                lastOdo = state.selectedVehicle?.currentOdo ?: 0,
                onDismiss = { showInputSheet = false }
            )
        }
    }
}
