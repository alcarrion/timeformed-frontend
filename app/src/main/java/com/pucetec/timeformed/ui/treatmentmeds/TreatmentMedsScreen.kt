package com.pucetec.timeformed.ui.treatmentmeds

import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.pucetec.timeformed.model.domain.Med
import com.pucetec.timeformed.viewmodel.MedViewModel
import com.pucetec.timeformed.viewmodel.TreatmentMedViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreatmentMedsScreen(
    navController: NavController,
    treatmentId: Long,
    viewModel: TreatmentMedViewModel,
    medViewModel: MedViewModel
) {
    val treatmentMeds by viewModel.treatmentMeds.collectAsState()
    val meds by medViewModel.meds.collectAsState()

    var selectedMed by remember { mutableStateOf<Med?>(null) }
    var dose by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var startHour by remember { mutableStateOf("") }

    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadByTreatmentId(treatmentId)
        medViewModel.loadMeds()
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Añadir medicamento al tratamiento", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        // Dropdown de medicamentos
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedMed?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Selecciona un medicamento") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.fillMaxWidth()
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

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = dose,
            onValueChange = { dose = it },
            label = { Text("Dosis") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = frequency,
            onValueChange = { frequency = it },
            label = { Text("Frecuencia (horas)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = duration,
            onValueChange = { duration = it },
            label = { Text("Duración (días)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Selector de hora (reloj)
        val context = LocalContext.current
        val calendar = Calendar.getInstance()
        val timePickerDialog = remember {
            TimePickerDialog(
                context,
                { _, hour: Int, minute: Int ->
                    startHour = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)

                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            )
        }

        OutlinedTextField(
            value = startHour,
            onValueChange = {},
            readOnly = true,
            label = { Text("Hora de inicio (HH:mm)") },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { timePickerDialog.show() }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val frequencyInt = frequency.toIntOrNull()
                val durationInt = duration.toIntOrNull()
                if (selectedMed != null && frequencyInt != null && durationInt != null && startHour.isNotBlank()) {
                    viewModel.createTreatmentMed(
                        treatmentId = treatmentId,
                        medId = selectedMed!!.id ?: 0,
                        dose = dose,
                        frequencyHours = frequencyInt,
                        durationDays = durationInt,
                        startHour = startHour
                    ) {
                        dose = ""
                        frequency = ""
                        duration = ""
                        startHour = ""
                        selectedMed = null
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Añadir medicamento")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Medicamentos añadidos", style = MaterialTheme.typography.titleMedium)
        LazyColumn {
            items(treatmentMeds) { tm ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Medicamento: ${tm.medName}")
                        Text("Dosis: ${tm.dose}")
                        Text("Cada ${tm.frequencyHours} horas por ${tm.durationDays} días")
                        Text("Hora inicio: ${tm.startHour}")
                        IconButton(onClick = {
                            tm.id?.let { id -> viewModel.delete(id, treatmentId) }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}
