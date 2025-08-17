package com.pucetec.timeformed.ui.treatmentmeds

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.pucetec.timeformed.viewmodel.TreatmentMedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreatmentMedsScreen(
    treatmentId: Long,
    userId: Long,
    viewModel: TreatmentMedViewModel,
    navController: NavController
) {
    val treatmentMeds by viewModel.treatmentMeds.collectAsState()
    val meds by viewModel.meds.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    // Estados del formulario
    var selectedMed by remember { mutableStateOf<com.pucetec.timeformed.model.domain.Med?>(null) }
    var dose by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var startHour by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    // Estados de edición
    var showEditDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<com.pucetec.timeformed.model.domain.TreatmentMed?>(null) }

    val snackbarHost = remember { SnackbarHostState() }

    // Cargar datos iniciales
    LaunchedEffect(treatmentId, userId) {
        viewModel.setTreatmentId(treatmentId)
        viewModel.loadTreatmentMeds(treatmentId)
        viewModel.loadMedsByUser(userId)
    }

    // Mostrar errores
    LaunchedEffect(error) {
        error?.let {
            snackbarHost.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Medicamentos del Tratamiento") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHost) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // Formulario
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Agregar Medicamento",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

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
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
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

                    OutlinedTextField(
                        value = dose,
                        onValueChange = { dose = it },
                        label = { Text("Dosis") },
                        placeholder = { Text("ej: 500mg") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = frequency,
                            onValueChange = { frequency = it },
                            label = { Text("Frecuencia (horas)") },
                            placeholder = { Text("8") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = duration,
                            onValueChange = { duration = it },
                            label = { Text("Duración (días)") },
                            placeholder = { Text("7") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = startHour,
                        onValueChange = { startHour = it },
                        label = { Text("Hora de inicio") },
                        placeholder = { Text("08:00") },
                        modifier = Modifier.fillMaxWidth()
                    )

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
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading && selectedMed != null && dose.isNotBlank() &&
                                frequency.toIntOrNull() != null && duration.toIntOrNull() != null &&
                                startHour.isNotBlank()
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp))
                        } else {
                            Text("Agregar Medicamento")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de medicamentos
            Text(
                "Medicamentos agregados",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (treatmentMeds.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay medicamentos agregados")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(treatmentMeds) { treatmentMed ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            treatmentMed.medName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text("Dosis: ${treatmentMed.dose}")
                                        Text("Cada ${treatmentMed.frequencyHours} horas")
                                        Text("Durante ${treatmentMed.durationDays} días")
                                        Text("Inicio: ${treatmentMed.startHour}")
                                    }

                                    Row {
                                        // Botón Editar
                                        IconButton(
                                            onClick = {
                                                editingItem = treatmentMed
                                                showEditDialog = true
                                            }
                                        ) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Editar",
                                                tint = Color(0xFF10B981)
                                            )
                                        }

                                        // Botón Eliminar
                                        IconButton(
                                            onClick = {
                                                viewModel.deleteTreatmentMed(treatmentMed.id, treatmentId)
                                            }
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Eliminar",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo de edición
    if (showEditDialog && editingItem != null) {
        var doseEdit by remember { mutableStateOf(editingItem!!.dose) }
        var freqEdit by remember { mutableStateOf(editingItem!!.frequencyHours.toString()) }
        var daysEdit by remember { mutableStateOf(editingItem!!.durationDays.toString()) }
        var hourEdit by remember { mutableStateOf(editingItem!!.startHour) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Editar medicamento") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = doseEdit,
                        onValueChange = { doseEdit = it },
                        label = { Text("Dosis") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = freqEdit,
                        onValueChange = { freqEdit = it },
                        label = { Text("Frecuencia (horas)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = daysEdit,
                        onValueChange = { daysEdit = it },
                        label = { Text("Duración (días)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = hourEdit,
                        onValueChange = { hourEdit = it },
                        label = { Text("Hora inicio") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val freq = freqEdit.toIntOrNull() ?: return@TextButton
                        val days = daysEdit.toIntOrNull() ?: return@TextButton

                        if (doseEdit.isBlank() || hourEdit.isBlank()) return@TextButton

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
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showEditDialog = false
                    editingItem = null
                }) {
                    Text("Cancelar")
                }
            }
        )
    }
}