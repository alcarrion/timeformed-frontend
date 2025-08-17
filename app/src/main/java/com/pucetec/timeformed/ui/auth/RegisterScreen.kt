package com.pucetec.timeformed.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pucetec.timeformed.model.dto.UserRequest
import com.pucetec.timeformed.viewmodel.UserViewModel
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: UserViewModel
) {
    // paleta local (misma que login)
    val brandPrimary = Color(0xFF10B59A)
    val brandPrimaryDark = Color(0xFF0EA07F)
    val onSurfaceFixed = Color(0xFF0F172A)

    val localColors = lightColorScheme(
        primary = brandPrimary,
        onPrimary = Color.White,
        secondary = brandPrimaryDark,
        onSecondary = Color.White,
        background = Color.White,
        onBackground = onSurfaceFixed,
        surface = Color.White,
        onSurface = onSurfaceFixed,
        outline = Color(0xFFCBD5E1)
    )

    MaterialTheme(colorScheme = localColors) {
        val scope = rememberCoroutineScope()

        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var age by remember { mutableStateOf("") }
        val error by viewModel.error.collectAsState()
        var localError by remember { mutableStateOf<String?>(null) }
        var loading by remember { mutableStateOf(false) }

        val canSubmit = name.trim().isNotEmpty() &&
                android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() &&
                (age.toIntOrNull() ?: -1) >= 0

        val tfColors = TextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF12C2B1), Color(0xFF0EA07F))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "Crea tu cuenta",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Es rapidito, solo 3 campos",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(10.dp),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; localError = null },
                            label = { Text("Nombre completo") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = tfColors
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it; localError = null },
                            label = { Text("Correo electrónico") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = tfColors
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = age,
                            onValueChange = { input ->
                                // solo números positivos
                                if (input.all { it.isDigit() } || input.isBlank()) {
                                    age = input
                                    localError = null
                                }
                            },
                            label = { Text("Edad") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = tfColors
                        )

                        (localError ?: error)?.let {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Start,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = {
                                if (!canSubmit) {
                                    localError = "Revisa nombre, correo y edad."
                                    return@Button
                                }
                                loading = true
                                scope.launch {
                                    viewModel.registerUser(
                                        UserRequest(
                                            name.trim(),
                                            email.trim(),
                                            age.toIntOrNull() ?: 0
                                        )
                                    ) {
                                        navController.navigate("home") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    }
                                    loading = false
                                }
                            },
                            enabled = !loading && canSubmit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            )
                        ) {
                            if (loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.5.dp,
                                    color = Color.White
                                )
                            } else {
                                Text("Registrarse", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "¿Ya tienes cuenta? Inicia sesión",
                            color = brandPrimaryDark,
                            modifier = Modifier
                                .clickable(enabled = !loading) {
                                    navController.popBackStack() // vuelve al login
                                }
                                .padding(6.dp),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
