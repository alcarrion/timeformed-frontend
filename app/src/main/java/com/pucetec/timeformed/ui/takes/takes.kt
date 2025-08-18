@file:OptIn(ExperimentalMaterial3Api::class)

package com.pucetec.timeformed.ui.takes

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pucetec.timeformed.model.domain.Take
import com.pucetec.timeformed.viewmodel.TakeViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun TakesScreen(
    userId: Long,
    viewModel: TakeViewModel,
    navController: NavController
) {
    // Paleta de colores
    val brandPrimary = Color(0xFF10B59A)
    val brandPrimaryDark = Color(0xFF0EA07F)
    val onSurfaceFixed = Color(0xFF0F172A)
    val warningColor = Color(0xFFFF9800)
    val successColor = Color(0xFF4CAF50)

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

    // 🆕 Estados para el diálogo
    var showPostponeDialog by remember { mutableStateOf(false) }
    var takeToPostpone by remember { mutableStateOf<Take?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Organizar takes por secciones
    val now = LocalDateTime.now()
    val todayStart = now.toLocalDate().atStartOfDay()
    val todayEnd = todayStart.plusDays(1)
    val tomorrowEnd = todayEnd.plusDays(1)

    val pendientesHoy = todayTakes.filter {
        !it.wasTaken &&
                it.scheduledDateTime < todayEnd
    }.sortedBy { it.scheduledDateTime }

    val completadasHoy = todayTakes.filter {
        it.wasTaken &&
                it.scheduledDateTime >= todayStart &&
                it.scheduledDateTime < todayEnd
    }.sortedBy { it.scheduledDateTime }

    val manana = todayTakes.filter {
        !it.wasTaken &&
                it.scheduledDateTime >= todayEnd &&
                it.scheduledDateTime < tomorrowEnd
    }.take(3).sortedBy { it.scheduledDateTime }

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
                    // Header con degradado
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF12C2B1), brandPrimaryDark)
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f))
                                ) {
                                    Icon(
                                        Icons.Default.ArrowBack,
                                        contentDescription = "Volver",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(Modifier.width(12.dp))

                                Text(
                                    text = "Mis Tomas de Hoy",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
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

                    // Contenido organizado por secciones
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                            .offset(y = (-20).dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        } else if (pendientesHoy.isEmpty() && completadasHoy.isEmpty() && manana.isEmpty()) {
                            EmptyTakesState(brandPrimary)
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                // Sección: Próximas pendientes
                                if (pendientesHoy.isNotEmpty()) {
                                    item {
                                        SectionHeader(
                                            title = "🔥 Próximas Pendientes",
                                            subtitle = "${pendientesHoy.size} medicamento${if(pendientesHoy.size != 1) "s" else ""} por tomar",
                                            color = brandPrimary
                                        )
                                    }
                                    items(pendientesHoy) { take ->
                                        TakeCard(
                                            take = take,
                                            isPending = true,
                                            brandPrimary = brandPrimary,
                                            warningColor = warningColor,
                                            onMarkAsTaken = { viewModel.markTakeAsTaken(take) },
                                            onPostpone = {
                                                takeToPostpone = take
                                                showPostponeDialog = true
                                            }
                                        )
                                    }

                                    item { Spacer(modifier = Modifier.height(8.dp)) }
                                }

                                // Sección: Completadas hoy
                                if (completadasHoy.isNotEmpty()) {
                                    item {
                                        SectionHeader(
                                            title = "✅ Completadas Hoy",
                                            subtitle = "${completadasHoy.size} medicamento${if(completadasHoy.size != 1) "s" else ""} tomado${if(completadasHoy.size != 1) "s" else ""}",
                                            color = successColor
                                        )
                                    }
                                    items(completadasHoy) { take ->
                                        TakeCard(
                                            take = take,
                                            isPending = false,
                                            brandPrimary = brandPrimary,
                                            warningColor = warningColor,
                                            onMarkAsTaken = { },
                                            onPostpone = { }
                                        )
                                    }

                                    item { Spacer(modifier = Modifier.height(8.dp)) }
                                }

                                // Sección: Mañana (preview)
                                if (manana.isNotEmpty()) {
                                    item {
                                        SectionHeader(
                                            title = "⏰ Mañana",
                                            subtitle = "Próximas ${manana.size} tomas",
                                            color = Color(0xFF6B7280)
                                        )
                                    }
                                    items(manana) { take ->
                                        TakeCard(
                                            take = take,
                                            isPending = false,
                                            isPreview = true,
                                            brandPrimary = brandPrimary,
                                            warningColor = warningColor,
                                            onMarkAsTaken = { },
                                            onPostpone = { }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Loading overlay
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

        // 🆕 Diálogo de confirmación
        takeToPostpone?.let { take ->
            PostponeConfirmationDialog(
                take = take,
                isVisible = showPostponeDialog,
                onConfirm = { minutes ->
                    viewModel.postponeTake(take, minutes)
                },
                onDismiss = {
                    showPostponeDialog = false
                    takeToPostpone = null
                }
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    color: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = color
            )
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(
                color = color.copy(alpha = 0.7f)
            )
        )
    }
}

@Composable
private fun TakeCard(
    take: Take,
    isPending: Boolean,
    isPreview: Boolean = false,
    brandPrimary: Color,
    warningColor: Color,
    onMarkAsTaken: () -> Unit,
    onPostpone: () -> Unit
) {
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                take.wasTaken -> Color(0xFFF0F9F0)
                isPreview -> Color(0xFFF8F9FA)
                else -> Color.White
            }
        ),
        elevation = CardDefaults.cardElevation(if (isPreview) 2.dp else 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icono de estado
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when {
                                take.wasTaken -> Brush.verticalGradient(listOf(Color(0xFF4CAF50), Color(0xFF388E3C)))
                                isPreview -> Brush.verticalGradient(listOf(Color(0xFF9E9E9E), Color(0xFF757575)))
                                else -> Brush.verticalGradient(listOf(brandPrimary, Color(0xFF0EA07F)))
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            take.wasTaken -> Icons.Default.CheckCircle
                            isPreview -> Icons.Default.AccessTime
                            else -> Icons.Default.Schedule
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Información del medicamento
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${take.medicamentName} - ${take.dose}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = if (isPreview) Color(0xFF6B7280) else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    val scheduleText = if (isPreview) {
                        "Mañana ${take.scheduledDateTime.format(timeFormatter)}"
                    } else {
                        "Programado: ${take.scheduledDateTime.format(timeFormatter)}"
                    }

                    Text(
                        text = scheduleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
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
            }

            // Botones de acción (solo para pendientes de hoy)
            if (isPending && !take.wasTaken && !isPreview) {
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Botón Posponer
                    OutlinedButton(
                        onClick = onPostpone,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = warningColor
                        ),
                        border = BorderStroke(1.dp, warningColor),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Snooze,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Posponer",
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }

                    // Botón Marcar como tomado
                    Button(
                        onClick = onMarkAsTaken,
                        modifier = Modifier.weight(1.2f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = brandPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Tomado",
                            fontSize = 13.sp,
                            maxLines = 1,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Estado visual para completadas
            if (take.wasTaken && !isPreview) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE8F5E8))
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✅ Completado",
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Medium,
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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FFFE)),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(brandPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = brandPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "No tienes tomas para hoy",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Agrega medicamentos a tus tratamientos para ver las tomas aquí",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun PostponeConfirmationDialog(
    take: Take,
    isVisible: Boolean,
    onConfirm: (Int) -> Unit, // minutos a posponer
    onDismiss: () -> Unit
) {
    if (isVisible) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = "Posponer medicamento",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column {
                    Text(
                        text = "¿Cuánto tiempo quieres posponer ${take.medicamentName}?",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Hora actual: ${take.scheduledDateTime.format(DateTimeFormatter.ofPattern("HH:mm"))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            },
            confirmButton = {
                Column {
                    // Botón 15 minutos
                    Button(
                        onClick = {
                            onConfirm(15)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B59A)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Snooze,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("15 minutos")
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "${take.scheduledDateTime.plusMinutes(15).format(DateTimeFormatter.ofPattern("HH:mm"))}",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Botón 30 minutos
                    OutlinedButton(
                        onClick = {
                            onConfirm(30)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF10B59A)
                        ),
                        border = BorderStroke(1.dp, Color(0xFF10B59A)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("30 minutos")
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "${take.scheduledDateTime.plusMinutes(30).format(DateTimeFormatter.ofPattern("HH:mm"))}",
                            fontSize = 12.sp,
                            color = Color(0xFF10B59A).copy(alpha = 0.8f)
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}