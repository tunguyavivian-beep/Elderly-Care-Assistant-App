package com.example.elderlycareassistantapp.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AppRegistration
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryAdd
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Home", Icons.Default.Home)
    object Medications : Screen("medications", "Meds", Icons.Default.Healing)
    object DrugLibrary : Screen("drug_library", "Pick Meds", Icons.Default.LibraryAdd)
    object Appointments : Screen("appointments", "Appts", Icons.Default.Event)
    object HealthRecords : Screen("health_records", "Records", Icons.AutoMirrored.Filled.Assignment)
    object Register : Screen("register", "Register", Icons.Default.AppRegistration)
    object Login : Screen("login", "Login", Icons.AutoMirrored.Filled.Login)
}
