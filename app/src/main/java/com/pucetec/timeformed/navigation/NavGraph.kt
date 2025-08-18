package com.pucetec.timeformed.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
    userViewModel: UserViewModel,
    openTakes: Boolean = false, // 🔧 NUEVO: Señal para abrir Takes
    notificationUserId: Long? = null // 🔧 NUEVO: Auto-login desde notificación
) {
    // 🔔 OBTENER CONTEXT PARA NOTIFICACIONES
    val context = LocalContext.current

    // 🔧 NUEVO: Auto-login si viene de notificación
    LaunchedEffect(Unit) {
        if (openTakes && notificationUserId != null) {
            // Intentar auto-login
            val savedUser = userViewModel.checkSavedSession()
            if (savedUser != null && savedUser.id == notificationUserId) {
                // Auto-login exitoso, ir a Takes
                navController.navigate(Routes.TAKES) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            }
            // Si no hay sesión, seguirá el flujo normal al LOGIN
        } else {
            // Verificar si hay sesión guardada para auto-login normal
            val savedUser = userViewModel.checkSavedSession()
            if (savedUser != null) {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.LOGIN) {

        // 🔐 LOGIN
        composable(Routes.LOGIN) {
            LoginScreen(
                onLogin = { name, email ->
                    userViewModel.login(name, email) {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                },
                onGoToRegister = { navController.navigate(Routes.REGISTER) }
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
                Box(Modifier.fillMaxSize()) { CircularProgressIndicator() }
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
                Box(modifier = Modifier.fillMaxSize()) { CircularProgressIndicator() }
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
                Box(modifier = Modifier.fillMaxSize()) { CircularProgressIndicator() }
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