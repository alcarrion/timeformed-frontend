package com.pucetec.timeformed.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pucetec.timeformed.R
import com.pucetec.timeformed.model.dto.UserRequest
import com.pucetec.timeformed.viewmodel.UserViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: UserViewModel
) {
    // Paleta local (misma que login)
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
        val focus = LocalFocusManager.current
        val scope = rememberCoroutineScope()
        val snackbarHostState = remember { SnackbarHostState() }

        // Estados del ViewModel
        val vmError by viewModel.error.collectAsState()
        val currentUser by viewModel.user.collectAsState()

        // Estados locales del formulario
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var age by remember { mutableStateOf("") }
        var loading by remember { mutableStateOf(false) }
        var showEmailExistsDialog by remember { mutableStateOf(false) }

        // Validaciones en tiempo real
        val isNameValid = name.trim().length >= 2
        val isEmailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
        val isAgeValid = (age.toIntOrNull() ?: -1) in 1..120
        val canSubmit = isNameValid && isEmailValid && isAgeValid

        // Observar errores del ViewModel y mostrar como Snackbar
        LaunchedEffect(vmError) {
            vmError?.let { errorMessage ->
                if (errorMessage.contains("ya está registrado", ignoreCase = true) ||
                    errorMessage.contains("already exists", ignoreCase = true)) {
                    showEmailExistsDialog = true
                } else {
                    snackbarHostState.showSnackbar(
                        message = errorMessage,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }

        // Observar registro exitoso
        LaunchedEffect(currentUser) {
            currentUser?.let { user ->
                snackbarHostState.showSnackbar(
                    message = "¡Cuenta creada exitosamente! Bienvenido ${user.name}",
                    duration = SnackbarDuration.Long
                )
            }
        }

        // Colores para inputs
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
            // Efecto de fondo decorativo
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .align(Alignment.TopStart)
                    .offset(x = (-40).dp, y = (-60).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
                    .blur(60.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Logo pequeño
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_timeformed_logo),
                        contentDescription = "TimeForMed",
                        modifier = Modifier.size(48.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Títulos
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

                // Card principal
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
                        // Campo nombre
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nombre completo") },
                            leadingIcon = { Icon(Icons.Filled.Person, null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = tfColors,
                            isError = name.isNotEmpty() && !isNameValid,
                            supportingText = if (name.isNotEmpty() && !isNameValid) {
                                { Text("El nombre debe tener al menos 2 caracteres", fontSize = 12.sp) }
                            } else null
                        )

                        Spacer(Modifier.height(12.dp))

                        // Campo email
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Correo electrónico") },
                            leadingIcon = { Icon(Icons.Filled.AlternateEmail, null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = tfColors,
                            isError = email.isNotEmpty() && !isEmailValid,
                            supportingText = if (email.isNotEmpty() && !isEmailValid) {
                                { Text("Ingresa un correo válido", fontSize = 12.sp) }
                            } else null
                        )

                        Spacer(Modifier.height(12.dp))

                        // Campo edad
                        OutlinedTextField(
                            value = age,
                            onValueChange = { input ->
                                // Solo números y máximo 3 dígitos
                                if (input.all { it.isDigit() } && input.length <= 3) {
                                    age = input
                                }
                            },
                            label = { Text("Edad") },
                            leadingIcon = { Icon(Icons.Filled.Cake, null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = tfColors,
                            isError = age.isNotEmpty() && !isAgeValid,
                            supportingText = if (age.isNotEmpty() && !isAgeValid) {
                                { Text("La edad debe ser entre 1 y 120 años", fontSize = 12.sp) }
                            } else null
                        )

                        Spacer(Modifier.height(20.dp))

                        // Botón de registro
                        Button(
                            onClick = {
                                focus.clearFocus()
                                if (!canSubmit) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = "Por favor completa todos los campos correctamente",
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                    return@Button
                                }

                                loading = true
                                scope.launch {
                                    try {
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
                                    } finally {
                                        delay(500)
                                        loading = false
                                    }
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

                        // Link al login
                        Text(
                            text = "¿Ya tienes cuenta? Inicia sesión",
                            color = brandPrimaryDark,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !loading) {
                                    navController.popBackStack()
                                }
                                .padding(6.dp),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // SnackbarHost para notificaciones en la parte inferior
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                SnackbarHost(
                    hostState = snackbarHostState,
                    snackbar = { data ->
                        Snackbar(
                            snackbarData = data,
                            shape = RoundedCornerShape(12.dp),
                            containerColor = if (data.visuals.message.contains("exitosamente") ||
                                data.visuals.message.contains("Bienvenido")) {
                                Color(0xFF10B59A) // Verde para éxito
                            } else {
                                Color(0xFFFF4444) // Rojo para errores
                            },
                            contentColor = Color.White,
                            actionColor = Color.White
                        )
                    }
                )
            }
        }

        // Dialog para email que ya existe
        if (showEmailExistsDialog) {
            AlertDialog(
                onDismissRequest = { showEmailExistsDialog = false },
                icon = {
                    Icon(
                        Icons.Default.AlternateEmail,
                        contentDescription = null,
                        tint = Color(0xFFFF4444),
                        modifier = Modifier.size(48.dp)
                    )
                },
                title = {
                    Text(
                        "Email ya registrado",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column {
                        Text(
                            "Ya existe una cuenta con el correo:",
                            textAlign = TextAlign.Center,
                            color = Color(0xFF666666)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            email,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFFF4444)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "¿Quieres iniciar sesión con esta cuenta?",
                            textAlign = TextAlign.Center,
                            color = Color(0xFF666666)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showEmailExistsDialog = false
                            navController.popBackStack()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = brandPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Ir a Login")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showEmailExistsDialog = false },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color(0xFF666666)
                        )
                    ) {
                        Text("Usar otro email")
                    }
                },
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}