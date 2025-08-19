package com.pucetec.timeformed.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.pucetec.timeformed.ui.auth.LoginScreen
import com.pucetec.timeformed.ui.auth.RegisterScreen
import com.pucetec.timeformed.ui.home.HomeScreen
import com.pucetec.timeformed.ui.meds.MedsScreen
import com.pucetec.timeformed.ui.takes.TakesScreen
import com.pucetec.timeformed.ui.treatments.TreatmentsScreen
import com.pucetec.timeformed.ui.treatmentmeds.TreatmentMedsScreen
import com.pucetec.timeformed.viewmodel.MedViewModel
import com.pucetec.timeformed.viewmodel.TakeViewModel
import com.pucetec.timeformed.viewmodel.TreatmentMedViewModel
import com.pucetec.timeformed.viewmodel.TreatmentViewModel
import com.pucetec.timeformed.viewmodel.UserViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val MEDS = "meds"
    const val TREATMENTS = "treatments"
    const val TAKES = "takes"

    private const val TREATMENT_MEDS_BASE = "treatmentMeds"
    const val TREATMENT_MEDS = "$TREATMENT_MEDS_BASE/{treatmentId}"

    fun treatmentMeds(treatmentId: Long) = "$TREATMENT_MEDS_BASE/$treatmentId"
}

@Composable
fun NavGraph(
    navController: NavHostController,
    userViewModel: UserViewModel
) {
    // 🔔 OBTENER CONTEXT PARA NOTIFICACIONES
    val context = LocalContext.current

    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        // 🔐 LOGIN - USANDO TU VIEWMODEL ORIGINAL + NOTIFICACIONES BONITAS
        composable(Routes.LOGIN) {
            LoginScreen(
                onLogin = { name, email ->
                    userViewModel.login(name, email) {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                },
                onGoToRegister = { navController.navigate(Routes.REGISTER) },
                userViewModel = userViewModel // Pasamos el ViewModel para observar errores
            )
        }

        // 📝 REGISTER
        composable(Routes.REGISTER) {
            RegisterScreen(navController = navController, viewModel = userViewModel)
        }

        // 🏠 HOME
        composable(Routes.HOME) {
            HomeScreen(navController = navController, viewModel = userViewModel)
        }

        // 💊 MEDS
        composable(Routes.MEDS) { backStackEntry ->
            val currentUser by userViewModel.user.collectAsState(initial = null)
            val medViewModel: MedViewModel = viewModel(viewModelStoreOwner = backStackEntry)

            val user = currentUser
            if (user == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                MedsScreen(
                    navController = navController,
                    userId = user.id,
                    viewModel = medViewModel
                )
            }
        }

        // 📋 TREATMENTS
        composable(Routes.TREATMENTS) { backStackEntry ->
            val treatmentViewModel: TreatmentViewModel =
                viewModel(viewModelStoreOwner = backStackEntry)
            TreatmentsScreen(
                navController = navController,
                viewModel = treatmentViewModel,
                userViewModel = userViewModel
            )
        }

        // 🔗 TREATMENT MEDS - 🔔 CON CONTEXT PARA NOTIFICACIONES
        composable(
            route = Routes.TREATMENT_MEDS,
            arguments = listOf(navArgument("treatmentId") { type = NavType.LongType })
        ) { backStackEntry ->
            val treatmentId = backStackEntry.arguments?.getLong("treatmentId")
            if (treatmentId == null) {
                navController.popBackStack()
                return@composable
            }

            val currentUser by userViewModel.user.collectAsState(initial = null)
            // 🔔 PASAR CONTEXT AL VIEWMODEL
            val treatmentMedViewModel: TreatmentMedViewModel =
                viewModel(viewModelStoreOwner = backStackEntry) { TreatmentMedViewModel(context) }

            val user = currentUser
            if (user == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                TreatmentMedsScreen(
                    treatmentId = treatmentId,
                    userId = user.id,
                    viewModel = treatmentMedViewModel,
                    navController = navController
                )
            }
        }

        // ⏰ TAKES - 🔔 CON CONTEXT PARA NOTIFICACIONES
        composable(Routes.TAKES) { backStackEntry ->
            val currentUser by userViewModel.user.collectAsState(initial = null)
            // 🔔 PASAR CONTEXT AL VIEWMODEL
            val takeViewModel: TakeViewModel =
                viewModel(viewModelStoreOwner = backStackEntry) { TakeViewModel(context) }

            val user = currentUser
            if (user == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                TakesScreen(
                    userId = user.id,
                    viewModel = takeViewModel,
                    navController = navController
                )
            }
        }
    }
}