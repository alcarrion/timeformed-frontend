package com.pucetec.timeformed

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
}
