package com.pucetec.timeformed.ui.treatments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pucetec.timeformed.model.domain.Treatment
import com.pucetec.timeformed.viewmodel.TreatmentViewModel
import com.pucetec.timeformed.viewmodel.UserViewModel

@Composable
fun TreatmentsScreen(
    navController: NavController,
    viewModel: TreatmentViewModel,
    userViewModel: UserViewModel
) {
    val treatments by viewModel.treatments.collectAsState()
    val user = userViewModel.user.collectAsState().value

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    LaunchedEffect(user?.id) {
        user?.id?.let { viewModel.loadTreatmentsForUser(it) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Tratamientos", style = MaterialTheme.typography.headlineSmall)

        Spacer(Modifier.height(16.dp))

        // Formulario
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        user?.id?.let {
                            val treatment = Treatment(name = name, description = description, userId = it)
                            viewModel.createTreatment(treatment) {
                                name = ""
                                description = ""
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Crear tratamiento")
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Lista
        LazyColumn {
            items(treatments) { treatment ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(treatment.name, fontWeight = FontWeight.Bold)
                        Text(treatment.description)

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    navController.navigate("treatmentMeds/${treatment.id}")
                                }
                            ) {
                                Icon(Icons.Default.Medication, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Medicamentos")
                            }

                            OutlinedButton(
                                onClick = {
                                    viewModel.deleteTreatment(treatment.id, treatment.userId)
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }
}
