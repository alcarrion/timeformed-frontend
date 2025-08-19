@file:OptIn(ExperimentalMaterial3Api::class)

package com.pucetec.timeformed.ui.takes

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pucetec.timeformed.model.domain.Take
import com.pucetec.timeformed.viewmodel.TakeViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

@Composable
fun TakesScreen(
    userId: Long,
    viewModel: TakeViewModel,
    navController: NavController
) {
    // 🎨 PALETA ELEGANTE Y SUAVE
    val softGreen = Color(0xFF34D399)      // Verde suave elegante
    val lightTeal = Color(0xFF5EEAD4)       // Teal claro
    val softBlue = Color(0xFF93C5FD)        // Azul suave
    val gentleGray = Color(0xFF6B7280)      // Gris gentil
    val warmBeige = Color(0xFFFAF9F7)       // Beige cálido
    val softOrange = Color(0xFFFB923C)      // Naranja suave
    val mutedPurple = Color(0xFFA78BFA)     // Púrpura suave
    val paleGreen = Color(0xFFBBF7D0)       // Verde muy claro

    // Estados del ViewModel
    val todayTakes by viewModel.todayTakes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    // Estados para el diálogo
    var showPostponeDialog by remember { mutableStateOf(false) }
    var takeToPostpone by remember { mutableStateOf<Take?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Organizar takes por secciones - LÓGICA CORREGIDA
    val now = LocalDateTime.now()
    val todayStart = now.toLocalDate().atStartOfDay()
    val todayEnd = todayStart.plusDays(1)
    val tomorrowEnd = todayEnd.plusDays(1)

    val pendientesHoy = todayTakes.filter {
        !it.wasTaken && (
                (it.scheduledDateTime >= todayStart && it.scheduledDateTime < todayEnd) ||
                        (it.scheduledDateTime >= todayEnd && it.scheduledDateTime < tomorrowEnd)
                )
    }.sortedBy { it.scheduledDateTime }

// 🔥 CAMBIO: Usar takenDateTime para las completadas
    val completadasHoy = todayTakes.filter {
        it.wasTaken && it.takenDateTime != null &&
                it.takenDateTime!! >= todayStart &&
                it.takenDateTime!! < todayEnd
    }.sortedBy { it.takenDateTime }

    val manana = todayTakes.filter {
        !it.wasTaken &&
                it.scheduledDateTime >= tomorrowEnd
    }.take(3).sortedBy { it.scheduledDateTime }

    // Cargar datos iniciales
    LaunchedEffect(userId) {
        viewModel.setUserId(userId)
        viewModel.loadTodayTakesByUser(userId)
    }

    // Mostrar errores
    LaunchedEffect(error) {
        error?.let {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(it)
            }
            viewModel.clearError()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(warmBeige)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 🌟 HEADER ELEGANTE SIN BÚSQUEDA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                softGreen.copy(alpha = 0.9f),
                                lightTeal.copy(alpha = 0.8f),
                                softBlue.copy(alpha = 0.7f)
                            )
                        )
                    )
            ) {
                // Efectos decorativos suaves
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 15.dp, y = (-10).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Botón de regreso elegante
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                            .clickable { navController.popBackStack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Título con icono elegante
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Mis Tomas",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Cuida tu salud con constancia",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // 📱 CONTENIDO PRINCIPAL
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = softGreen,
                            modifier = Modifier.size(32.dp),
                            strokeWidth = 3.dp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Cargando tus medicamentos...",
                            color = gentleGray,
                            fontSize = 14.sp
                        )
                    }
                }
            } else if (todayTakes.isEmpty()) {
                ElegantEmptyState(softGreen)
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 20.dp)
                ) {
                    // 🎯 SECCIÓN: PENDIENTES HOY
                    if (pendientesHoy.isNotEmpty()) {
                        item {
                            ElegantSectionHeader(
                                icon = Icons.Outlined.AccessTime,
                                title = "Pendientes Hoy",
                                subtitle = "${pendientesHoy.size} medicamento${if(pendientesHoy.size != 1) "s" else ""} por tomar",
                                color = softOrange,
                                bgColor = softOrange.copy(alpha = 0.1f)
                            )
                        }
                        items(pendientesHoy) { take ->
                            ElegantTakeCard(
                                take = take,
                                isPending = true,
                                primaryColor = softGreen,
                                warningColor = softOrange,
                                onMarkAsTaken = { viewModel.markTakeAsTaken(take) },
                                onPostpone = {
                                    takeToPostpone = take
                                    showPostponeDialog = true
                                }
                            )
                        }
                    }

                    // ✨ SECCIÓN: COMPLETADAS HOY
                    if (completadasHoy.isNotEmpty()) {
                        item {
                            ElegantSectionHeader(
                                icon = Icons.Outlined.CheckCircle,
                                title = "Completadas Hoy",
                                subtitle = "${completadasHoy.size} medicamento${if(completadasHoy.size != 1) "s" else ""} tomado${if(completadasHoy.size != 1) "s" else ""}",
                                color = softGreen,
                                bgColor = paleGreen
                            )
                        }
                        items(completadasHoy) { take ->
                            ElegantTakeCard(
                                take = take,
                                isPending = false,
                                primaryColor = softGreen,
                                warningColor = softOrange,
                                onMarkAsTaken = { },
                                onPostpone = { }
                            )
                        }
                    }

                    // 🔮 SECCIÓN: PRÓXIMAS
                    if (manana.isNotEmpty()) {
                        item {
                            ElegantSectionHeader(
                                icon = Icons.Outlined.CalendarToday,
                                title = "Próximas Tomas",
                                subtitle = "Siguientes ${manana.size} medicamentos",
                                color = mutedPurple,
                                bgColor = mutedPurple.copy(alpha = 0.1f)
                            )
                        }
                        items(manana) { take ->
                            ElegantTakeCard(
                                take = take,
                                isPending = false,
                                isPreview = true,
                                primaryColor = softGreen,
                                warningColor = softOrange,
                                onMarkAsTaken = { },
                                onPostpone = { }
                            )
                        }
                    }
                }
            }
        }

        // Snackbar elegante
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
                        shape = RoundedCornerShape(16.dp),
                        containerColor = gentleGray,
                        contentColor = Color.White
                    )
                }
            )
        }
    }

    // 💬 DIÁLOGO DE POSPONER ELEGANTE
    takeToPostpone?.let { take ->
        ElegantPostponeDialog(
            take = take,
            isVisible = showPostponeDialog,
            onConfirm = { minutes ->
                viewModel.postponeTake(take, minutes)
            },
            onDismiss = {
                showPostponeDialog = false
                takeToPostpone = null
            },
            primaryColor = softGreen,
            accentColor = softOrange
        )
    }
}

@Composable
private fun ElegantSectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    bgColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = color.copy(alpha = 0.8f),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ElegantTakeCard(
    take: Take,
    isPending: Boolean,
    isPreview: Boolean = false,
    primaryColor: Color,
    warningColor: Color,
    onMarkAsTaken: () -> Unit,
    onPostpone: () -> Unit
) {
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM")
    val gentleGray = Color(0xFF6B7280)
    val lightGray = Color(0xFFF9FAFB)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = Color.Black.copy(alpha = 0.05f),
                spotColor = Color.Black.copy(alpha = 0.05f)
            ),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header elegante
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icono circular elegante
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                take.wasTaken -> primaryColor.copy(alpha = 0.15f)
                                isPreview -> gentleGray.copy(alpha = 0.1f)
                                else -> warningColor.copy(alpha = 0.15f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        when {
                            take.wasTaken -> Icons.Outlined.CheckCircle
                            isPreview -> Icons.Outlined.Schedule
                            else -> Icons.Outlined.Medication
                        },
                        contentDescription = null,
                        tint = when {
                            take.wasTaken -> primaryColor
                            isPreview -> gentleGray
                            else -> warningColor
                        },
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Info del medicamento
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = take.medicamentName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937)
                    )
                    Text(
                        text = take.dose,
                        fontSize = 14.sp,
                        color = primaryColor,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Chip de hora elegante
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(lightGray)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.AccessTime,
                                contentDescription = null,
                                tint = gentleGray,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPreview) {
                                    "${take.scheduledDateTime.format(dateFormatter)} • ${take.scheduledDateTime.format(timeFormatter)}"
                                } else {
                                    take.scheduledDateTime.format(timeFormatter)
                                },
                                fontSize = 11.sp,
                                color = gentleGray,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Estado visual
                if (take.wasTaken) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(primaryColor.copy(alpha = 0.1f))
                            .padding(8.dp)
                    ) {
                        Icon(
                            Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Botones elegantes SOLO para pendientes
            if (isPending && !take.wasTaken && !isPreview) {
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Botón Posponer elegante
                    OutlinedButton(
                        onClick = onPostpone,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = warningColor
                        ),
                        border = BorderStroke(1.dp, warningColor.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Posponer",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Botón Tomado elegante
                    Button(
                        onClick = onMarkAsTaken,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryColor.copy(alpha = 0.9f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Icon(
                            Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Tomado",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Info de cuándo se tomó - elegante
            if (take.wasTaken && take.takenDateTime != null && !isPreview) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(primaryColor.copy(alpha = 0.1f))
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Tomado a las ${take.takenDateTime.format(timeFormatter)}",
                            fontSize = 12.sp,
                            color = primaryColor,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ElegantEmptyState(primaryColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icono elegante con gradiente suave
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                primaryColor.copy(alpha = 0.15f),
                                primaryColor.copy(alpha = 0.05f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.TaskAlt,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = primaryColor
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "¡Todo al día!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "No tienes medicamentos pendientes por ahora.\nSigue así manteniendo tu salud al día.",
                fontSize = 15.sp,
                color = Color(0xFF6B7280),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
fun ElegantPostponeDialog(
    take: Take,
    isVisible: Boolean,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
    primaryColor: Color,
    accentColor: Color
) {
    if (isVisible) {
        AlertDialog(
            onDismissRequest = onDismiss,
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Posponer medicamento",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF1F2937),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column {
                    Text(
                        text = "¿Por cuánto tiempo quieres posponerlo?",
                        fontSize = 14.sp,
                        color = Color(0xFF6B7280),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Info del medicamento elegante
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF9FAFB)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(primaryColor.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.Medication,
                                    contentDescription = null,
                                    tint = primaryColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = take.medicamentName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1F2937)
                                )
                                Text(
                                    text = "${take.dose} • ${take.scheduledDateTime.format(DateTimeFormatter.ofPattern("HH:mm"))}",
                                    fontSize = 13.sp,
                                    color = Color(0xFF6B7280)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Opciones elegantes
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 15 minutos
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onConfirm(15)
                                    onDismiss()
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = accentColor.copy(alpha = 0.9f)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "15 minutos",
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text(
                                    text = take.scheduledDateTime.plusMinutes(15)
                                        .format(DateTimeFormatter.ofPattern("HH:mm")),
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // 30 minutos
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onConfirm(30)
                                    onDismiss()
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(14.dp),
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "30 minutos",
                                        color = accentColor,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text(
                                    text = take.scheduledDateTime.plusMinutes(30)
                                        .format(DateTimeFormatter.ofPattern("HH:mm")),
                                    color = accentColor.copy(alpha = 0.8f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFF6B7280)
                    )
                ) {
                    Text("Cancelar", fontWeight = FontWeight.Medium)
                }
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}