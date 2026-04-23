package com.fauzan.motocheckr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.fauzan.motocheckr.ui.main.DashboardScreen
import com.fauzan.motocheckr.ui.onboarding.VehicleSetupScreen
import com.fauzan.motocheckr.ui.onboarding.WelcomeScreen
import com.fauzan.motocheckr.ui.theme.MotoCheckrTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MotoCheckrTheme {
                val viewModel: com.fauzan.motocheckr.ui.main.MainViewModel = hiltViewModel()
                val state by viewModel.state.collectAsState()
                
                var showSetup by remember { mutableStateOf(false) }

                when {
                    state.isLoading -> {
                        // Show loading
                    }
                    state.vehicles.isEmpty() && !showSetup -> {
                        WelcomeScreen(onGetStarted = { showSetup = true })
                    }
                    state.vehicles.isEmpty() && showSetup -> {
                        VehicleSetupScreen(
                            catalog = state.catalog,
                            onVehicleSaved = { vehicle ->
                                viewModel.saveNewVehicle(vehicle)
                                showSetup = false
                            }
                        )
                    }
                    else -> {
                        DashboardScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
