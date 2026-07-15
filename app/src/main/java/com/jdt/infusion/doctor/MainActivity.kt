package com.jdt.infusion.doctor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Monitor
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jdt.infusion.doctor.ui.theme.InfusionTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InfusionTheme(dynamicColor = false) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Show bottom bar only on the 3 primary screens
                val showBottomBar = currentRoute in listOf(
                    DoctorDestination.Monitor.route,
                    DoctorDestination.Alarms.route,
                    DoctorDestination.Records.route
                )

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = currentRoute == DoctorDestination.Monitor.route,
                                    onClick = {
                                        navController.navigate(DoctorDestination.Monitor.route) {
                                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Default.Monitor, contentDescription = "监控") },
                                    label = { Text("输注监控") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == DoctorDestination.Alarms.route,
                                    onClick = {
                                        navController.navigate(DoctorDestination.Alarms.route) {
                                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Default.Warning, contentDescription = "安全报警") },
                                    label = { Text("安全报警") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == DoctorDestination.Records.route,
                                    onClick = {
                                        navController.navigate(DoctorDestination.Records.route) {
                                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Default.History, contentDescription = "病案记录") },
                                    label = { Text("病案记录") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    DoctorNavHost(
                        navController = navController,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

