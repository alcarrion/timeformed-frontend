package com.pucetec.timeformed.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.pucetec.timeformed.ui.auth.LoginScreen
import com.pucetec.timeformed.ui.auth.RegisterScreen
import com.pucetec.timeformed.ui.home.HomeScreen
import com.pucetec.timeformed.ui.meds.MedsScreen
import com.pucetec.timeformed.ui.treatments.TreatmentsScreen
import com.pucetec.timeformed.ui.treatmentmeds.TreatmentMedsScreen
import com.pucetec.timeformed.viewmodel.MedViewModel
import com.pucetec.timeformed.viewmodel.TreatmentViewModel
import com.pucetec.timeformed.viewmodel.TreatmentMedViewModel
import com.pucetec.timeformed.viewmodel.UserViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    userViewModel: UserViewModel
) {
    val medViewModel: MedViewModel = viewModel()
    val treatmentViewModel: TreatmentViewModel = viewModel()
    val treatmentMedViewModel: TreatmentMedViewModel = viewModel()

    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            LoginScreen(navController = navController, viewModel = userViewModel)
        }

        composable("register") {
            RegisterScreen(navController = navController, viewModel = userViewModel)
        }

        composable("home") {
            HomeScreen(navController = navController, viewModel = userViewModel)
        }

        composable("meds") {
            MedsScreen(navController = navController, viewModel = medViewModel)
        }

        composable("treatments") {
            TreatmentsScreen(
                navController = navController,
                viewModel = treatmentViewModel,
                userViewModel = userViewModel
            )
        }

        // Nueva pantalla para gestionar medicamentos de un tratamiento específico
        composable("treatmentMeds/{treatmentId}") { backStackEntry ->
            val treatmentId = backStackEntry.arguments?.getString("treatmentId")?.toLong() ?: 0L
            TreatmentMedsScreen(
                navController = navController,
                treatmentId = treatmentId,
                viewModel = treatmentMedViewModel,
                medViewModel = medViewModel
            )
        }
    }
}
