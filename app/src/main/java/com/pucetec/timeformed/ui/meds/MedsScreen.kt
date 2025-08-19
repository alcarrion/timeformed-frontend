package com.pucetec.timeformed.ui.meds

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.pucetec.timeformed.viewmodel.MedViewModel
import androidx.compose.foundation.BorderStroke

@Composable
fun MedsScreen(
    navController: NavController,
    userId: Long,
    viewModel: MedViewModel
) {
    // Tu paleta de colores - VERDE CARACTERÍSTICO DE TIMEFORMED
    val brandPrimary = Color(0xFF10B59A)
    val brandSecondary = Color(0xFF12C2B1)
    val bgLight = Color(0xFFF8F9FA)
    val accentPurple = Color(0xFF6366F1) // 🎨 Solo para botones y acentos

    // Estados del ViewModel
    val meds by viewModel.meds.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    // Estados locales
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var selectedMedId by remember { mutableStateOf<Long?>(null) }
    var selectedMedName by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }

    // Cargar medicamentos
    LaunchedEffect(userId) {
        viewModel.setUserId(userId)
    }

    // Mostrar errores
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    // Filtrar medicamentos
    val filteredMeds = remember(meds, searchQuery) {
        if (searchQuery.isBlank()) {
            meds
        } else {
            meds.filter { med ->
                med.name.contains(searchQuery, ignoreCase = true) ||
                        med.description.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgLight)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header perfecto - MANTIENE EL VERDE CARACTERÍSTICO DE TIMEFORMED
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(brandSecondary, brandPrimary) // 🎨 VERDE TIMEFORMED
                        )
                    )
            ) {
                // Efectos decorativos sutiles
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 30.dp, y = (-20).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .blur(25.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top bar minimalista
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                        ) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Volver",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = "Medicamentos",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        // Solo botón de cerrar sesión
                        IconButton(
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                        ) {
                            Icon(
                                Icons.Default.ExitToApp,
                                contentDescription = "Cerrar sesión",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Campo de búsqueda con ícono integrado
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("🔍 Buscar medicamentos...", color = Color(0xFF666666)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(30.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            // Lista de medicamentos con espacio perfecto
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-10).dp)
            ) {
                if (filteredMeds.isEmpty()) {
                    // Estado vacío hermoso
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            accentPurple.copy(alpha = 0.2f),
                                            accentPurple.copy(alpha = 0.05f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.LocalPharmacy, // 🎨 ÍCONO SÚPER BONITO
                                contentDescription = null,
                                tint = accentPurple,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (searchQuery.isBlank()) "No hay medicamentos" else "Sin resultados",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1A1A1A)
                        )

                        Text(
                            text = if (searchQuery.isBlank()) "Agrega tu primer medicamento" else "Intenta con otro término",
                            fontSize = 14.sp,
                            color = Color(0xFF666666),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        items(filteredMeds, key = { it.id }) { med ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(3.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Ícono del medicamento BONITO
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(
                                                        accentPurple.copy(alpha = 0.2f), // 🎨 Púrpura bonito
                                                        accentPurple.copy(alpha = 0.1f)
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Medication, // 🎨 ÍCONO BONITO
                                            contentDescription = null,
                                            tint = accentPurple,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    // Info del medicamento
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = med.name,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF1A1A1A)
                                        )
                                        Text(
                                            text = med.description,
                                            fontSize = 13.sp,
                                            color = Color(0xFF666666),
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }

                                    // Botones de acción más grandes y visibles
                                    Row {
                                        IconButton(
                                            onClick = {
                                                selectedMedId = med.id
                                                showEditDialog = true
                                            },
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(accentPurple.copy(alpha = 0.15f))
                                        ) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Editar",
                                                tint = accentPurple,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        IconButton(
                                            onClick = {
                                                selectedMedId = med.id
                                                selectedMedName = med.name
                                                showDeleteDialog = true
                                            },
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFEF4444).copy(alpha = 0.15f))
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Eliminar",
                                                tint = Color(0xFFEF4444),
                                                modifier = Modifier.size(22.dp)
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

        // FAB extendido SÚPER BONITO
        ExtendedFloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = accentPurple, // 🎨 Púrpura bonito
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(12.dp)
        ) {
            Icon(
                Icons.Default.LocalPharmacy, // 🎨 ÍCONO BONITO
                contentDescription = "Crear",
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                "Agregar Medicamento",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Loading overlay
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = brandPrimary)
            }
        }

        // Snackbar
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
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            )
        }
    }

    // Dialog para agregar medicamento
    if (showAddDialog) {
        MedDialog(
            title = "Nuevo Medicamento",
            onDismiss = { showAddDialog = false },
            onSave = { name, description ->
                viewModel.createMed(name, description, userId) {
                    showAddDialog = false
                }
            }
        )
    }

    // Dialog para editar medicamento
    if (showEditDialog && selectedMedId != null) {
        val selectedMed = meds.find { it.id == selectedMedId }
        if (selectedMed != null) {
            MedDialog(
                title = "Editar Medicamento",
                initialName = selectedMed.name,
                initialDescription = selectedMed.description,
                onDismiss = {
                    showEditDialog = false
                    selectedMedId = null
                },
                onSave = { name, description ->
                    viewModel.updateMed(selectedMedId!!, name, description, userId) {
                        showEditDialog = false
                        selectedMedId = null
                    }
                }
            )
        }
    }

    // Dialog de confirmación para eliminar
    if (showDeleteDialog && selectedMedId != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                selectedMedId = null
            },
            icon = {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    "Eliminar medicamento",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text("¿Eliminar \"$selectedMedName\"? No podrás recuperarlo.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedMedId?.let { viewModel.deleteMed(it) }
                        showDeleteDialog = false
                        selectedMedId = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEF4444)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        selectedMedId = null
                    }
                ) {
                    Text("Cancelar", color = Color(0xFF666666))
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Dialog de confirmación para cerrar sesión
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = {
                Icon(
                    Icons.Default.ExitToApp,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    "Cerrar Sesión",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text("¿Estás seguro de que quieres cerrar sesión?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEF4444)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Cerrar Sesión")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false }
                ) {
                    Text("Cancelar", color = Color(0xFF666666))
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun MedDialog(
    title: String,
    initialName: String = "",
    initialDescription: String = "",
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var description by remember { mutableStateOf(initialDescription) }
    val accentPurple = Color(0xFF6366F1)

    // Función para capitalizar texto
    fun capitalizeText(text: String): String {
        return if (text.isNotBlank()) {
            text.lowercase().replaceFirstChar { char -> char.uppercase() }
        } else {
            text
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp) // 🔧 Menos padding externo
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp), // 🔧 Padding interno consistente
                verticalArrangement = Arrangement.spacedBy(18.dp) // 🔧 Espaciado más compacto
            ) {
                // Header del modal SÚPER BONITO
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp) // 🔧 Más pequeño
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        accentPurple.copy(alpha = 0.2f),
                                        accentPurple.copy(alpha = 0.05f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (title.contains("Nuevo")) Icons.Default.LocalPharmacy else Icons.Default.EditNote,
                            contentDescription = null,
                            tint = accentPurple,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = title,
                            fontSize = 20.sp, // 🔧 Título más pequeño
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1A1A)
                        )
                        Text(
                            text = if (title.contains("Nuevo")) "Agrega un nuevo medicamento" else "Modifica la información",
                            fontSize = 13.sp,
                            color = Color(0xFF666666),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                // TextField bonito con ícono
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = capitalizeText(it)
                    },
                    label = { Text("Nombre del medicamento") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Medication,
                            contentDescription = null,
                            tint = accentPurple
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentPurple,
                        focusedLabelColor = accentPurple,
                        cursorColor = accentPurple,
                        focusedLeadingIconColor = accentPurple
                    )
                )

                // TextField bonito con ícono
                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = capitalizeText(it)
                    },
                    label = { Text("Descripción o uso") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Description,
                            contentDescription = null,
                            tint = accentPurple
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentPurple,
                        focusedLabelColor = accentPurple,
                        cursorColor = accentPurple,
                        focusedLeadingIconColor = accentPurple
                    ),
                    maxLines = 3
                )

                // 🔧 BOTONES ARREGLADOS - MÁS ESPACIO
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Botón Guardar - ARRIBA
                    Button(
                        onClick = {
                            if (name.isNotBlank() && description.isNotBlank()) {
                                onSave(name, description)
                            }
                        },
                        enabled = name.isNotBlank() && description.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp), // 🔧 Altura fija
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentPurple,
                            disabledContainerColor = accentPurple.copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        elevation = ButtonDefaults.buttonElevation(6.dp)
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Guardar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    // Botón Cancelar - ABAJO
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp), // 🔧 Altura fija
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF666666)
                        ),
                        border = BorderStroke(1.5.dp, Color(0xFF666666).copy(alpha = 0.3f))
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cancelar", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}
