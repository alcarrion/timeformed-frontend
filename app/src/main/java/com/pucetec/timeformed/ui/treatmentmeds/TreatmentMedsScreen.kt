package com.pucetec.timeformed.ui.treatmentmeds

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pucetec.timeformed.model.domain.Med
import com.pucetec.timeformed.viewmodel.TreatmentMedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreatmentMedsScreen(
    treatmentId: Long,
    viewModel: TreatmentMedViewModel
) {
    val treatmentMeds by viewModel.treatmentMeds.collectAsState()
    val medsState = viewModel.meds.collectAsState()
    val meds = medsState.value

    var selectedMed by remember { mutableStateOf<Med?>(null) }
    var dose by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var startHour by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    val context = LocalContext.current

    // Logs para depurar
    LaunchedEffect(Unit) {
        Log.d("TreatmentMedsScreen", "🔄 Tratamiento ID recibido: $treatmentId")
        viewModel.loadByTreatmentId(treatmentId)
        viewModel.loadAllMeds()
    }

    LaunchedEffect(meds) {
        Log.d("TreatmentMedsScreen", "🟢 Medicamentos cargados: ${meds.size}")
        meds.forEach { Log.d("TreatmentMedsScreen", "🔹 ${it.name}") }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Medicinas del Tratamiento") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("🩺 Añadir nuevo medicamento", style = MaterialTheme.typography.titleMedium)

            // Dropdown con logs
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = selectedMed?.name ?: "Seleccionar...",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Selecciona un medicamento") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                        .clickable { expanded = true }
                )

                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    Log.d("TreatmentMedsScreen", "🟡 Mostrando dropdown con ${meds.size} medicamentos")
                    meds.forEach { med ->
                        DropdownMenuItem(
                            text = { Text(med.name) },
                            onClick = {
                                selectedMed = med
                                expanded = false
                                Log.d("TreatmentMedsScreen", "✅ Medicamento seleccionado: ${med.name}")
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = dose,
                onValueChange = { dose = it },
                label = { Text("Dosis") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = frequency,
                onValueChange = { frequency = it },
                label = { Text("Frecuencia (horas)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it },
                label = { Text("Duración (días)") },
                modifier = Modifier.fillMaxWidth()
            )

            // CAMPO EDITABLE DE HORA
            OutlinedTextField(
                value = startHour,
                onValueChange = { startHour = it },
                label = { Text("Hora de inicio (HH:mm)") },
                placeholder = { Text("Ej. 08:00") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    val frequencyInt = frequency.toIntOrNull()
                    val durationInt = duration.toIntOrNull()
                    val medId = selectedMed?.id

                    if (selectedMed != null && medId != null && dose.isNotBlank() && frequencyInt != null && durationInt != null && startHour.isNotBlank()) {
                        Log.d("TreatmentMedsScreen", "📤 Enviando nuevo tratamiento con medicina: ${selectedMed?.name}")
                        viewModel.createTreatmentMed(
                            treatmentId = treatmentId,
                            medId = medId,
                            dose = dose,
                            frequencyHours = frequencyInt,
                            durationDays = durationInt,
                            startHour = startHour
                        ) {
                            selectedMed = null
                            dose = ""
                            frequency = ""
                            duration = ""
                            startHour = ""
                        }
                    } else {
                        Log.w("TreatmentMedsScreen", "⚠️ Campos incompletos o ID de medicina nulo")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("➕ Añadir medicamento")
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text("💊 Medicamentos añadidos", fontWeight = FontWeight.Bold)

            LazyColumn {
                items(treatmentMeds) { tm ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("🧪 Medicamento: ${tm.medName}", fontWeight = FontWeight.SemiBold)
                            Text("Dosis: ${tm.dose}")
                            Text("Cada ${tm.frequencyHours}h por ${tm.durationDays} días")
                            Text("Hora de inicio: ${tm.startHour}")
                            IconButton(
                                onClick = {
                                    tm.id?.let { viewModel.delete(it, treatmentId) }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Eliminar",
                                    tint = Color.Red
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
