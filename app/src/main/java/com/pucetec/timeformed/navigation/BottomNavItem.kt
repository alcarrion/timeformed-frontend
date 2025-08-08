package com.pucetec.timeformed.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.LocalHospital

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem("home", "Inicio", Icons.Filled.Home)
    object Meds : BottomNavItem("meds", "Medicinas", Icons.Filled.Medication)
    object Treatments : BottomNavItem("treatments", "Tratamientos", Icons.Filled.LocalHospital)

    companion object {
        val items = listOf(Home, Meds, Treatments)
    }
}
