package com.pucetec.timeformed.ui.meds

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.pucetec.timeformed.viewmodel.MedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedsScreen(
    navController: NavController,
    viewModel: MedViewModel = viewModel()
) {
    val meds by viewModel.meds.collectAsState()
    val selectedMed by viewModel.selectedMed.collectAsState()

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    // Animación del botón de basura
    var deletePressedId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(selectedMed) {
        selectedMed?.let {
            name = it.name
            description = it.description
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadMeds()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("💊 Medicamentos") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF3B5998),
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 📋 Formulario
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF3B5998),
                    focusedLabelColor = Color(0xFF3B5998)
                )
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF3B5998),
                    focusedLabelColor = Color(0xFF3B5998)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                selectedMed?.let { med ->
                    Button(
                        onClick = {
                            viewModel.updateMed(
                                med.id ?: return@Button,
                                name,
                                description
                            ) {
                                name = ""
                                description = ""
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B5998))
                    ) {
                        Text("Guardar cambios")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedButton(
                        onClick = {
                            viewModel.clearSelection()
                            name = ""
                            description = ""
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Cancelar")
                    }
                } ?: run {
                    Button(
                        onClick = {
                            if (name.isNotBlank() && description.isNotBlank()) {
                                viewModel.createMed(name, description) {
                                    name = ""
                                    description = ""
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B5998))
                    ) {
                        Text("Agregar")
                    }
                }
            }

            Divider(thickness = 1.dp, color = Color(0xFFDDDDDD))

            // 📦 Lista de medicamentos
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(meds) { med ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F7FF)),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = med.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF3B5998)
                            )
                            Text(
                                text = med.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.DarkGray
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                // ✏️ Editar
                                IconButton(
                                    onClick = { viewModel.selectMed(med.id ?: return@IconButton) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE0E7FF))
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color(0xFF3B5998))
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // 🗑 Eliminar con cambio de color al presionar
                                IconButton(
                                    onClick = {
                                        deletePressedId = med.id
                                        viewModel.deleteMed(med.id ?: return@IconButton)
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (deletePressedId == med.id)
                                                Color(0xFFFFEAEA)
                                            else
                                                Color(0xFFF5F5F5)
                                        )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Eliminar",
                                        tint = if (deletePressedId == med.id)
                                            Color(0xFFD32F2F)
                                        else
                                            Color(0xFF616161)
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
