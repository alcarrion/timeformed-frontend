@file:OptIn(ExperimentalMaterial3Api::class)

package com.pucetec.timeformed.ui.takes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pucetec.timeformed.model.domain.Take
import com.pucetec.timeformed.viewmodel.TakeViewModel
import java.time.format.DateTimeFormatter

@Composable
fun TakesScreen(
    userId: Long,
    viewModel: TakeViewModel,
    navController: NavController
) {
    // Paleta (mismo estilo que tus otras pantallas)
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

    // Estados del ViewModel
    val todayTakes by viewModel.todayTakes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    // Cargar datos iniciales
    LaunchedEffect(userId) {
        viewModel.setUserId(userId)
        viewModel.loadTodayTakesByUser(userId)
    }

    // Mostrar errores
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    MaterialTheme(colorScheme = localColors) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            Box(Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    // Header con degradado (estilo consistente)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF12C2B1), brandPrimaryDark)
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f))
                                ) {
                                    Icon(
                                        Icons.Default.ArrowBack,
                                        contentDescription = "Volver",
                                        tint = Color.White
                                    )
                                }

                                Spacer(Modifier.width(12.dp))

                                Text(
                                    text = "Mis Tomas de Hoy",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }

                            Text(
                                text = "Revisa y marca tus medicamentos como tomados",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            )
                        }
                    }

                    // Contenido
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                            .offset(y = (-24).dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = brandPrimary)
                            }
                        } else if (todayTakes.isEmpty()) {
                            EmptyTakesState(brandPrimary)
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(todayTakes) { take ->
                                    TakeCard(
                                        take = take,
                                        brandPrimary = brandPrimary,
                                        onMarkAsTaken = {
                                            viewModel.markTakeAsTaken(take)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Loading overlay (estilo consistente)
                if (isLoading) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.06f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = brandPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun TakeCard(
    take: Take,
    brandPrimary: Color,
    onMarkAsTaken: () -> Unit
) {
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (take.wasTaken) Color(0xFFF8FFFE) else Color(0xFFFCFEFF)
        ),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono de estado
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (take.wasTaken)
                            Brush.verticalGradient(listOf(Color(0xFF4CAF50), Color(0xFF388E3C)))
                        else
                            Brush.verticalGradient(listOf(brandPrimary, Color(0xFF0EA07F)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (take.wasTaken) Icons.Default.CheckCircle else Icons.Default.Schedule,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // ✅ ARREGLADO: Columna con mejor layout
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Medicamento ${take.treatmentMedId}",  // ✅ Más específico
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,  // ✅ Evitar corte
                    overflow = TextOverflow.Ellipsis  // ✅ Puntos suspensivos
                )
                Text(
                    text = "Programado: ${take.scheduledDateTime.format(timeFormatter)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
                if (take.wasTaken && take.takenDateTime != null) {
                    Text(
                        text = "✅ Tomado: ${take.takenDateTime.format(timeFormatter)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Botón o estado
            if (!take.wasTaken) {
                Button(
                    onClick = onMarkAsTaken,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = brandPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.widthIn(min = 120.dp)  // ✅ Ancho mínimo
                ) {
                    Text(
                        "Marcar tomado",
                        fontSize = 14.sp,
                        maxLines = 1  // ✅ Evitar corte
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE8F5E8))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Completado",
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyTakesState(brandPrimary: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FFFE)),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(brandPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = brandPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "No tienes tomas para hoy",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Agrega medicamentos a tus tratamientos para ver las tomas aquí",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}