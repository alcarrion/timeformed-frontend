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
import com.pucetec.timeformed.R
import com.pucetec.timeformed.viewmodel.UserViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLogin: (name: String, email: String) -> Unit,
    onGoToRegister: () -> Unit,
    userViewModel: UserViewModel // Agregamos el ViewModel para acceder a los errores
) {
    // Paleta local manteniendo tu diseño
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
        val vmError by userViewModel.error.collectAsState()
        val currentUser by userViewModel.user.collectAsState()

        // Estados locales del formulario
        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var loading by remember { mutableStateOf(false) }
        var showUserNotFoundDialog by remember { mutableStateOf(false) }

        val canSubmit = name.trim().isNotEmpty() &&
                android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()

        // Observar errores del ViewModel y mostrar como Snackbar
        LaunchedEffect(vmError) {
            vmError?.let { errorMessage ->
                if (errorMessage == "Usuario no encontrado") {
                    showUserNotFoundDialog = true
                } else {
                    snackbarHostState.showSnackbar(
                        message = errorMessage,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }

        // Observar login exitoso
        LaunchedEffect(currentUser) {
            currentUser?.let { user ->
                snackbarHostState.showSnackbar(
                    message = "¡Bienvenido ${user.name}!",
                    duration = SnackbarDuration.Short
                )
            }
        }

        // Colores fijos para inputs (manteniendo tu estilo)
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
            // Efecto de fondo (manteniendo tu diseño)
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 40.dp, y = (-60).dp)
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
                // Logo (manteniendo tu diseño)
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_timeformed_logo),
                        contentDescription = "TimeForMed",
                        modifier = Modifier.size(72.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(Modifier.height(20.dp))

                // Títulos (manteniendo tu diseño)
                Text("Bienvenido a", color = Color.White.copy(alpha = 0.9f), fontSize = 18.sp)
                Text(
                    "TimeForMed",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 36.sp
                )
                Text(
                    "Gestiona tu salud de forma inteligente",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(24.dp))

                // Card principal (manteniendo tu diseño)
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
                        // Campo de nombre
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nombre de usuario") },
                            leadingIcon = { Icon(Icons.Filled.Person, null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = tfColors
                        )

                        Spacer(Modifier.height(12.dp))

                        // Campo de email
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Correo electrónico") },
                            leadingIcon = { Icon(Icons.Filled.AlternateEmail, null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = tfColors
                        )

                        Spacer(Modifier.height(16.dp))

                        // Botón de iniciar sesión
                        Button(
                            onClick = {
                                focus.clearFocus()
                                if (!canSubmit) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = "Revisa tu nombre y correo",
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                    return@Button
                                }

                                loading = true
                                scope.launch {
                                    try {
                                        onLogin(name.trim(), email.trim())
                                    } finally {
                                        delay(300)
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
                                Text("Iniciar sesión", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Link a registro
                        Text(
                            text = "¿No tienes cuenta? Regístrate aquí",
                            color = brandPrimaryDark,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !loading) { onGoToRegister() }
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
                            containerColor = if (data.visuals.message.contains("Bienvenido")) {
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

        // Dialog para usuario no encontrado
        if (showUserNotFoundDialog) {
            AlertDialog(
                onDismissRequest = { showUserNotFoundDialog = false },
                icon = {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = brandPrimary,
                        modifier = Modifier.size(48.dp)
                    )
                },
                title = {
                    Text(
                        "Usuario no encontrado",
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column {
                        Text(
                            "No encontramos una cuenta con estos datos:",
                            textAlign = TextAlign.Center,
                            color = Color(0xFF666666)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "• $name",
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium,
                            color = brandPrimary
                        )
                        Text(
                            "• $email",
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium,
                            color = brandPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "¿Te gustaría crear una cuenta nueva?",
                            textAlign = TextAlign.Center,
                            color = Color(0xFF666666)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showUserNotFoundDialog = false
                            onGoToRegister()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = brandPrimary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Crear Cuenta")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showUserNotFoundDialog = false },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = Color(0xFF666666)
                        )
                    ) {
                        Text("Intentar de nuevo")
                    }
                },
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}