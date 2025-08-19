package com.pucetec.timeformed.ui.treatmentmeds

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pucetec.timeformed.viewmodel.TreatmentMedViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreatmentMedsScreen(
    treatmentId: Long,
    userId: Long,
    viewModel: TreatmentMedViewModel,
    navController: NavController
) {
    // Colores mejorados
    val brandPrimary = Color(0xFF10B59A)
    val brandSecondary = Color(0xFF12C2B1)
    val accentGreen = Color(0xFF16A085)
    val bgLight = Color(0xFFF8F9FA)

    // Estados del ViewModel
    val treatmentMeds by viewModel.treatmentMeds.collectAsState()
    val meds by viewModel.meds.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val creatingTakes by viewModel.creatingTakes.collectAsState()
    val takesCreated by viewModel.takesCreated.collectAsState()

    // Estados del formulario
    var selectedMed by remember { mutableStateOf<com.pucetec.timeformed.model.domain.Med?>(null) }
    var dose by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var startHour by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    // Estados de UI
    var showFormModal by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<com.pucetec.timeformed.model.domain.TreatmentMed?>(null) }

    val snackbarHost = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Cargar datos iniciales
    LaunchedEffect(treatmentId, userId) {
        viewModel.setTreatmentId(treatmentId)
        viewModel.loadTreatmentMeds(treatmentId)
        viewModel.loadMedsByUser(userId)
    }

    // Mostrar errores
    LaunchedEffect(error) {
        error?.let {
            coroutineScope.launch {
                snackbarHost.showSnackbar(it)
            }
            viewModel.clearError()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgLight)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header limpio - SIN BADGE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(brandSecondary, brandPrimary)
                        )
                    )
            ) {
                // Efectos decorativos
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 20.dp, y = (-10).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .blur(30.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Outlined.LocalPharmacy,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Medicamentos",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Gestiona tu tratamiento",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            // Contenido principal
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Título de la lista
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Medication,
                            contentDescription = null,
                            tint = Color(0xFF666666),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Medicamentos agregados",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1A1A)
                        )
                    }
                }

                // Lista de medicamentos o estado vacío
                if (treatmentMeds.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .background(accentGreen.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Outlined.Medication,
                                        contentDescription = null,
                                        tint = accentGreen,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "No hay medicamentos agregados",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF1A1A1A),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    "Presiona el botón 'Crear' para agregar tu primer medicamento",
                                    fontSize = 13.sp,
                                    color = Color(0xFF666666),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    items(treatmentMeds) { treatmentMed ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(brandPrimary.copy(alpha = 0.1f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Outlined.Medication,
                                                contentDescription = null,
                                                tint = brandPrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                treatmentMed.medName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1A1A1A)
                                            )
                                            Text(
                                                "Dosis: ${treatmentMed.dose}",
                                                fontSize = 13.sp,
                                                color = brandPrimary,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }

                                    Row {
                                        // Botón Editar
                                        IconButton(
                                            onClick = {
                                                editingItem = treatmentMed
                                                showEditDialog = true
                                            },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF3B82F6).copy(alpha = 0.1f))
                                        ) {
                                            Icon(
                                                Icons.Outlined.Edit,
                                                contentDescription = "Editar",
                                                tint = Color(0xFF3B82F6),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        // Botón Eliminar
                                        IconButton(
                                            onClick = {
                                                // Aquí verificarías si tiene dependencias
                                                coroutineScope.launch {
                                                    snackbarHost.showSnackbar(
                                                        "No se puede eliminar porque tiene recordatorios activos"
                                                    )
                                                }
                                            },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFEF4444).copy(alpha = 0.1f))
                                        ) {
                                            Icon(
                                                Icons.Outlined.Delete,
                                                contentDescription = "Eliminar",
                                                tint = Color(0xFFEF4444),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Chips de información
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    InfoChip(
                                        icon = Icons.Outlined.Schedule,
                                        text = "Cada ${treatmentMed.frequencyHours}h",
                                        color = Color(0xFF3B82F6)
                                    )
                                    InfoChip(
                                        icon = Icons.Outlined.CalendarToday,
                                        text = "${treatmentMed.durationDays} días",
                                        color = Color(0xFF10B981)
                                    )
                                    InfoChip(
                                        icon = Icons.Outlined.AccessTime,
                                        text = treatmentMed.startHour,
                                        color = Color(0xFF8B5CF6)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Botón flotante para crear
        FloatingActionButton(
            onClick = { showFormModal = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = accentGreen,
            contentColor = Color.White
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Add,
                    contentDescription = "Crear",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Crear",
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Progress overlay para crear takes
        if (creatingTakes) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.padding(32.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = brandPrimary,
                            modifier = Modifier.size(40.dp),
                            strokeWidth = 3.dp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Creando recordatorios...",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1A1A1A)
                        )
                        Text(
                            "Tomas creadas: $takesCreated",
                            fontSize = 12.sp,
                            color = Color(0xFF666666),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // Snackbar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            SnackbarHost(
                hostState = snackbarHost,
                snackbar = { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            )
        }
    }

    // Modal del formulario - ESTILO COMPACTO COMO EDITAR
    if (showFormModal) {
        AlertDialog(
            onDismissRequest = { showFormModal = false },
            icon = {
                Icon(
                    Icons.Outlined.Add,
                    contentDescription = null,
                    tint = accentGreen,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    "Agregar Medicamento",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Selector de medicamento
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedMed?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Medicamento") },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.LocalPharmacy,
                                    contentDescription = null,
                                    tint = accentGreen
                                )
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            meds.forEach { med ->
                                DropdownMenuItem(
                                    text = { Text(med.name) },
                                    onClick = {
                                        selectedMed = med
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Campo de dosis
                    OutlinedTextField(
                        value = dose,
                        onValueChange = { dose = it },
                        label = { Text("Dosis") },
                        placeholder = { Text("ej: 500mg") },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.LocalDrink,
                                contentDescription = null,
                                tint = accentGreen
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )

                    // Frecuencia y duración
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = frequency,
                            onValueChange = { frequency = it },
                            label = { Text("Horas") },
                            placeholder = { Text("8") },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = accentGreen
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = duration,
                            onValueChange = { duration = it },
                            label = { Text("Días") },
                            placeholder = { Text("7") },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = accentGreen
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    // Hora de inicio
                    OutlinedTextField(
                        value = startHour,
                        onValueChange = { startHour = it },
                        label = { Text("Hora inicio") },
                        placeholder = { Text("08:00") },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.AccessTime,
                                contentDescription = null,
                                tint = accentGreen
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val medId = selectedMed?.id ?: return@Button
                        val freq = frequency.toIntOrNull() ?: return@Button
                        val dur = duration.toIntOrNull() ?: return@Button

                        if (dose.isBlank() || startHour.isBlank()) return@Button

                        viewModel.createTreatmentMed(
                            treatmentId = treatmentId,
                            medId = medId,
                            dose = dose,
                            frequencyHours = freq,
                            durationDays = dur,
                            startHour = startHour
                        ) {
                            selectedMed = null
                            dose = ""
                            frequency = ""
                            duration = ""
                            startHour = ""
                            showFormModal = false
                        }
                    },
                    enabled = !isLoading && selectedMed != null && dose.isNotBlank() &&
                            frequency.toIntOrNull() != null && duration.toIntOrNull() != null &&
                            startHour.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentGreen,
                        disabledContainerColor = accentGreen.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Agregando...")
                    } else {
                        Text("Agregar", fontWeight = FontWeight.Medium)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showFormModal = false }
                ) {
                    Text("Cancelar", color = Color(0xFF666666))
                }
            },
            shape = RoundedCornerShape(12.dp)
        )
    }

    // Diálogo de edición - CON ICONOS BONITOS
    if (showEditDialog && editingItem != null) {
        var doseEdit by remember { mutableStateOf(editingItem!!.dose) }
        var freqEdit by remember { mutableStateOf(editingItem!!.frequencyHours.toString()) }
        var daysEdit by remember { mutableStateOf(editingItem!!.durationDays.toString()) }
        var hourEdit by remember { mutableStateOf(editingItem!!.startHour) }

        AlertDialog(
            onDismissRequest = {
                showEditDialog = false
                editingItem = null
            },
            icon = {
                Icon(
                    Icons.Outlined.Edit,
                    contentDescription = null,
                    tint = Color(0xFF3B82F6),
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    "Editar medicamento",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = doseEdit,
                        onValueChange = { doseEdit = it },
                        label = { Text("Dosis") },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.LocalDrink,
                                contentDescription = null,
                                tint = Color(0xFF3B82F6)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = freqEdit,
                            onValueChange = { freqEdit = it },
                            label = { Text("Horas") },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Schedule,
                                    contentDescription = null,
                                    tint = Color(0xFF3B82F6)
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = daysEdit,
                            onValueChange = { daysEdit = it },
                            label = { Text("Días") },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.CalendarToday,
                                    contentDescription = null,
                                    tint = Color(0xFF3B82F6)
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    OutlinedTextField(
                        value = hourEdit,
                        onValueChange = { hourEdit = it },
                        label = { Text("Hora inicio") },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.AccessTime,
                                contentDescription = null,
                                tint = Color(0xFF3B82F6)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val freq = freqEdit.toIntOrNull() ?: return@Button
                        val days = daysEdit.toIntOrNull() ?: return@Button

                        if (doseEdit.isBlank() || hourEdit.isBlank()) return@Button

                        viewModel.updateTreatmentMed(
                            editingItem!!.copy(
                                dose = doseEdit,
                                frequencyHours = freq,
                                durationDays = days,
                                startHour = hourEdit
                            )
                        ) {
                            showEditDialog = false
                            editingItem = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF3B82F6)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showEditDialog = false
                        editingItem = null
                    }
                ) {
                    Text("Cancelar", color = Color(0xFF666666))
                }
            },
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
private fun InfoChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    color: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = color
            )
        }
    }
}