package com.pucetec.timeformed.ui.treatmentmeds

import android.util.Log
import android.widget.Toast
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
    val meds by viewModel.meds.collectAsState()

    var selectedMed by remember { mutableStateOf<Med?>(null) }
    var dose by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var startHour by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current

    // Cargas iniciales
    LaunchedEffect(Unit) {
        Log.d("TreatmentMedsScreen", "🔄 Tratamiento ID recibido: $treatmentId")
        viewModel.loadByTreatmentId(treatmentId)
        viewModel.loadAllMeds()
    }

    LaunchedEffect(meds) {
        Log.d("TreatmentMedsScreen", "🟢 Medicamentos cargados: ${meds.size}")
        meds.forEach { Log.d("TreatmentMedsScreen", "   • ${it.id} - ${it.name}") }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Medicinas del Tratamiento") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("🩺 Añadir nuevo medicamento", style = MaterialTheme.typography.titleMedium)

            // Dropdown de medicamentos
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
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
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    Log.d("TreatmentMedsScreen", "🟡 Mostrando dropdown con ${meds.size} medicamentos")
                    meds.forEach { med ->
                        DropdownMenuItem(
                            text = { Text(med.name) },
                            onClick = {
                                selectedMed = med
                                expanded = false
                                Log.d("TreatmentMedsScreen", "✅ Medicamento seleccionado: id=${med.id} name=${med.name}")
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = dose,
                onValueChange = { dose = it },
                label = { Text("Dosis (ej. 500mg)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = frequency,
                onValueChange = { frequency = it },
                label = { Text("Frecuencia (horas)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it },
                label = { Text("Duración (días)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Campo editable para hora en formato HH:mm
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
                    val medId = selectedMed?.id ?: 0L
                    val frequencyInt = frequency.toIntOrNull()
                    val durationInt = duration.toIntOrNull()

                    // Validaciones
                    val errors = mutableListOf<String>()
                    if (selectedMed == null || medId <= 0L) errors += "Selecciona un medicamento válido."
                    if (dose.isBlank()) errors += "Ingresa la dosis."
                    if (frequencyInt == null || frequencyInt <= 0) errors += "Ingresa una frecuencia válida."
                    if (durationInt == null || durationInt <= 0) errors += "Ingresa una duración válida."
                    if (!isValidHour(startHour)) errors += "La hora debe ser HH:mm (00-23:00-59)."

                    if (errors.isNotEmpty()) {
                        val msg = errors.joinToString(" ")
                        Log.w("TreatmentMedsScreen", "⚠️ $msg")
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    Log.d("TreatmentMedsScreen", "📤 Creando TreatmentMed: tId=$treatmentId, medId=$medId, dose=$dose, freq=$frequencyInt, days=$durationInt, hour=$startHour")
                    viewModel.createTreatmentMed(
                        treatmentId = treatmentId,
                        medId = medId,
                        dose = dose,
                        frequencyHours = frequencyInt!!,
                        durationDays = durationInt!!,
                        startHour = startHour
                    ) {
                        Toast.makeText(context, "Añadido ✔", Toast.LENGTH_SHORT).show()
                        // limpiar
                        selectedMed = null
                        dose = ""
                        frequency = ""
                        duration = ""
                        startHour = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("➕ Añadir medicamento")
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))
            Text("💊 Medicamentos añadidos", fontWeight = FontWeight.Bold)

            LazyColumn {
                items(treatmentMeds) { tm ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text("🧪 Medicamento: ${tm.medName}", fontWeight = FontWeight.SemiBold)
                            Text("Dosis: ${tm.dose}")
                            Text("Cada ${tm.frequencyHours}h por ${tm.durationDays} días")
                            Text("Hora de inicio: ${tm.startHour}")
                            IconButton(
                                onClick = {
                                    val id = tm.id
                                    if (id != 0L) viewModel.delete(id, treatmentId)
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Valida formato HH:mm (00-23):(00-59) */
private fun isValidHour(text: String): Boolean {
    // Permite "0" al inicio del minuto/hora
    val regex = Regex("^(?:[01]\\d|2[0-3]):[0-5]\\d\$")
    return regex.matches(text)
}
