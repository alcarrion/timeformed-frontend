package com.pucetec.timeformed.ui.treatments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    // paleta (lowerCamel para evitar warnings)
    val green = Color(0xFF10B981)
    val greenDark = Color(0xFF059669)
    val greenSoft = Color(0xFFE6FFF4)
    val cardBg = Color(0xFFFFFFFF)

    // VM state
    val treatments by viewModel.treatments.collectAsState()
    val selectedState by viewModel.selectedTreatment.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    // usuario
    val user = userViewModel.user.collectAsState().value

    // form
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val snackbar = remember { SnackbarHostState() }

    // cargar al entrar
    LaunchedEffect(user?.id) { user?.id?.let(viewModel::setUserId) }

    // copiar a local para permitir smart-cast
    val selected: Treatment? = selectedState

    // sincronizar formulario con selección
    LaunchedEffect(selected) {
        selected?.let {
            name = it.name
            description = it.description
        } ?: run {
            name = ""
            description = ""
        }
    }

    // errores
    LaunchedEffect(error) { error?.let { snackbar.showSnackbar(it) } }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(greenSoft)
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // header
                Text(
                    if (selected == null) "Todos los Tratamientos" else "Editar tratamiento",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1B1B1B)
                )
                Text(
                    if (selected == null) "Crea, visualiza y vincula medicamentos"
                    else "Modifica los datos y guarda los cambios",
                    color = Color(0xFF4E4E4E),
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(16.dp))

                // formulario
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            if (selected == null) "Nuevo tratamiento" else "Editar tratamiento",
                            fontWeight = FontWeight.SemiBold,
                            color = greenDark
                        )
                        Spacer(Modifier.height(10.dp))

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nombre", color = Color(0xFF1B1B1B)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Descripción", color = Color(0xFF1B1B1B)) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (selected == null) {
                                Button(
                                    onClick = {
                                        val uid = user?.id ?: return@Button
                                        val treatment = Treatment(
                                            id = 0L,
                                            name = name.trim(),
                                            description = description.trim(),
                                            userId = uid
                                        )
                                        viewModel.createTreatment(treatment) {
                                            name = ""
                                            description = ""
                                        }
                                    },
                                    enabled = name.isNotBlank(),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = green,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(Icons.Default.Medication, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Crear tratamiento")
                                }
                            } else {
                                Button(
                                    onClick = {
                                        val uid = user?.id ?: return@Button
                                        val updated = selected.copy(
                                            name = name.trim(),
                                            description = description.trim(),
                                            userId = uid
                                        )
                                        viewModel.updateTreatment(updated) {
                                            name = ""
                                            description = ""
                                        }
                                    },
                                    enabled = name.isNotBlank(),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = green,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(Icons.Default.Medication, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Guardar cambios")
                                }

                                OutlinedButton(
                                    onClick = {
                                        viewModel.clearSelection()
                                        name = ""
                                        description = ""
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Cancelar")
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // lista
                if (treatments.isEmpty()) {
                    EmptyState(
                        hint = "Aún no tienes tratamientos",
                        sub = "Crea tu primer tratamiento para empezar",
                        accent = green
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(treatments, key = { it.id }) { treatment ->
                            TreatmentCard(
                                treatment = treatment,
                                accent = green,
                                accentDark = greenDark,
                                onOpenMeds = {
                                    navController.navigate("treatmentMeds/${treatment.id}")
                                },
                                onEdit = { viewModel.selectTreatment(treatment) },
                                onDelete = {
                                    if (treatment.id > 0) {
                                        viewModel.deleteTreatment(treatment.id, treatment.userId)
                                    } else {
                                        // opcional: mostrar error local si id==0
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // overlay loading
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.06f)),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
            }
        }
    }
}

@Composable
private fun TreatmentCard(
    treatment: Treatment,
    accent: Color,
    accentDark: Color,
    onOpenMeds: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Medication, contentDescription = null, tint = accentDark)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        treatment.name,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = Color(0xFF1B1B1B)
                    )
                    Text(
                        treatment.description.ifBlank { "Sin descripción" },
                        color = Color(0xFF4E4E4E),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusPill(text = "Activo", color = accent)
            }

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(onClick = onOpenMeds, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.Medication, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Medicamentos", color = Color(0xFF1B1B1B))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onEdit, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Editar", color = Color(0xFF1B1B1B))
                    }
                    OutlinedButton(
                        onClick = onDelete,
                        enabled = treatment.id > 0, // evita intentar borrar sin ID real
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 12.sp, color = Color(0xFF1B1B1B))
    }
}

@Composable
private fun EmptyState(hint: String, sub: String, accent: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Medication, contentDescription = null, tint = accent)
        }
        Spacer(Modifier.height(12.dp))
        Text(hint, fontWeight = FontWeight.SemiBold, color = Color(0xFF1B1B1B))
        Text(sub, color = Color(0xFF4E4E4E), fontSize = 13.sp)
    }
}
