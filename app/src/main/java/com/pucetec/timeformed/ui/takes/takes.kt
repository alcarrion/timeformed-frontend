@file:OptIn(ExperimentalMaterial3Api::class)

package com.pucetec.timeformed.ui.takes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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

    // 🔧 ORGANIZAR TAKES POR SECCIONES - FILTROS CORREGIDOS
    val now = LocalDateTime.now()
    val todayStart = now.toLocalDate().atStartOfDay()
    val todayEnd = todayStart.plusDays(1)
    val tomorrowEnd = todayEnd.plusDays(1)

    // 🔧 PENDIENTES HOY: Incluye tomas de hoy + tomas pasadas no tomadas
    val pendientesHoy = todayTakes.filter {
        !it.wasTaken && (
                // Tomas programadas para hoy
                (it.scheduledDateTime >= todayStart && it.scheduledDateTime < todayEnd) ||
                        // Tomas de mañana que también son válidas para mostrar hoy
                        (it.scheduledDateTime >= todayEnd && it.scheduledDateTime < tomorrowEnd)
                )
    }.sortedBy { it.scheduledDateTime }

    // 🔧 COMPLETADAS HOY: Solo las marcadas como tomadas hoy
    val completadasHoy = todayTakes.filter {
        it.wasTaken &&
                it.scheduledDateTime >= todayStart &&
                it.scheduledDateTime < todayEnd
    }.sortedBy { it.scheduledDateTime }

    // 🔧 MAÑANA: Tomas de días futuros (después de mañana)
    val manana = todayTakes.filter {
        !it.wasTaken &&
                it.scheduledDateTime >= tomorrowEnd
    }.take(3).sortedBy { it.scheduledDateTime }

    // Cargar datos iniciales
    LaunchedEffect(userId) {
        viewModel.setUserId(userId)
        viewModel.loadTodayTakesByUser(userId)
    }

    // 🔧 FORZAR RECOMPOSICIÓN cuando cambian las tomas
    LaunchedEffect(todayTakes.size) {
        // Esto fuerza que la UI se actualice cuando cambia el número de tomas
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
                    // Header con degradado - 🔧 ALINEACIÓN CORREGIDA
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp) // 🔧 Más alto para mejor espaciado
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF12C2B1), brandPrimaryDark)
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 24.dp) // 🔧 Más padding vertical
                    ) {
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween, // 🔧 Distribuir espacio
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                IconButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier
                                        .size(40.dp) // 🔧 Botón más grande
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f))
                                ) {
                                    Icon(
                                        Icons.Default.ArrowBack,
                                        contentDescription = "Volver",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp) // 🔧 Ícono más grande
                                    )
                                }

                                Spacer(Modifier.width(16.dp)) // 🔧 Más espacio

                                Text(
                                    text = "Mis Tomas de Hoy",
                                    style = MaterialTheme.typography.headlineMedium.copy( // 🔧 Texto más grande
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            Text(
                                text = "Revisa y marca tus medicamentos como tomados",
                                style = MaterialTheme.typography.bodyLarge.copy( // 🔧 Subtítulo más grande
                                    color = Color.White.copy(alpha = 0.9f)
                                ),
                                modifier = Modifier.padding(start = 56.dp) // 🔧 Alineado con el título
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
                                            title = "⏰ Días Siguientes",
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

        // 🆕 Diálogo de confirmación MEJORADO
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
    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM")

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
                        "${take.scheduledDateTime.format(dateFormatter)} ${take.scheduledDateTime.format(timeFormatter)}"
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
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    if (isVisible) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = "⏰ Posponer medicamento",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF10B59A)
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "¿Cuánto tiempo quieres posponer?",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF0F9FF)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "💊 ${take.medicamentName}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF10B59A)
                            )
                            Text(
                                text = "Programado: ${take.scheduledDateTime.format(DateTimeFormatter.ofPattern("HH:mm"))}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Botones de opciones
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Botón 15 minutos
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onConfirm(15)
                                    onDismiss()
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF10B59A)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Snooze,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        "15 minutos",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                                Text(
                                    text = take.scheduledDateTime.plusMinutes(15)
                                        .format(DateTimeFormatter.ofPattern("HH:mm")),
                                    color = Color.White.copy(alpha = 0.9f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        // Botón 30 minutos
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
                            border = BorderStroke(2.dp, Color(0xFF10B59A)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = Color(0xFF10B59A),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        "30 minutos",
                                        color = Color(0xFF10B59A),
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                                Text(
                                    text = take.scheduledDateTime.plusMinutes(30)
                                        .format(DateTimeFormatter.ofPattern("HH:mm")),
                                    color = Color(0xFF10B59A).copy(alpha = 0.8f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                // Sin botón confirm, usamos los cards
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFF6B7280)
                    )
                ) {
                    Text("Cancelar")
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }
}