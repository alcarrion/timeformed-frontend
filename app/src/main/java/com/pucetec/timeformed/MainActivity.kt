package com.pucetec.timeformed

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.pucetec.timeformed.navigation.NavGraph
import com.pucetec.timeformed.ui.theme.TimeForMedTheme
import com.pucetec.timeformed.viewmodel.UserViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔔 SOLICITAR PERMISOS DE NOTIFICACIÓN
        requestNotificationPermissions()

        setContent {
            TimeForMedTheme {
                val navController = rememberNavController()
                val userViewModel: UserViewModel = viewModel()

                Surface {
                    NavGraph(
                        navController = navController,
                        userViewModel = userViewModel
                    )
                }
            }
        }
    }

    // 🔔 FUNCIÓN PARA SOLICITAR PERMISOS
    private fun requestNotificationPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                arrayOf(
                    Manifest.permission.POST_NOTIFICATIONS,
                    Manifest.permission.SCHEDULE_EXACT_ALARM
                ),
                NOTIFICATION_PERMISSION_REQUEST_CODE
            )
        }
    }

    companion object {
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1001
    }
}