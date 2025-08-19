package com.pucetec.timeformed.ui.treatments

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
import androidx.compose.ui.window.DialogProperties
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
    // Tu paleta de colores consistente
    val brandPrimary = Color(0xFF10B59A)
    val brandSecondary = Color(0xFF12C2B1)
    val bgLight = Color(0xFFF8F9FA)

    // Estados del ViewModel
    val treatments by viewModel.treatments.collectAsState()
    val selectedTreatment by viewModel.selectedTreatment.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    // Usuario actual
    val user = userViewModel.user.collectAsState().value

    // Estados locales
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var treatmentToDelete by remember { mutableStateOf<Treatment?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }

    // Cargar tratamientos
    LaunchedEffect(user?.id) {
        user?.id?.let { viewModel.setUserId(it) }
    }

    // Mostrar errores
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    // Filtrar tratamientos
    val filteredTreatments = remember(treatments, searchQuery) {
        if (searchQuery.isBlank()) {
            treatments
        } else {
            treatments.filter { treatment ->
                treatment.name.contains(searchQuery, ignoreCase = true) ||
                        treatment.description.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgLight)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header hermoso con gradiente - ARREGLADO
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(brandSecondary, brandPrimary)
                        )
                    )
            ) {
                // Efectos decorativos
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 40.dp, y = (-30).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .blur(40.dp)
                )

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.TopStart)
                        .offset(x = (-20).dp, y = (-10).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .blur(30.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top bar - ICONOS ARREGLADOS
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier
                                .size(44.dp) // Más grande
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Volver",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp) // Más grande
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = "Tratamientos",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        // Botón de cerrar sesión - ARREGLADO
                        IconButton(
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier
                                .size(44.dp) // Más grande
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                Icons.Default.ExitToApp,
                                contentDescription = "Cerrar sesión",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp) // Más grande
                            )
                        }
                    }

                    // Campo de búsqueda
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("🔍 Buscar tratamientos...", color = Color(0xFF666666)) },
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

            // Contenido principal
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-10).dp)
            ) {
                if (filteredTreatments.isEmpty()) {
                    // Estado vacío hermoso
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            Color(0xFFFF6B6B).copy(alpha = 0.2f),
                                            Color(0xFFFF6B6B).copy(alpha = 0.1f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.LocalHospital,
                                contentDescription = null,
                                tint = Color(0xFFFF6B6B),
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (searchQuery.isBlank()) "No hay tratamientos" else "Sin resultados",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1A1A1A)
                        )

                        Text(
                            text = if (searchQuery.isBlank()) "Crea tu primer tratamiento médico" else "Intenta con otro término",
                            fontSize = 14.sp,
                            color = Color(0xFF666666),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        items(filteredTreatments, key = { it.id }) { treatment ->
                            TreatmentCard(
                                treatment = treatment,
                                onEdit = {
                                    viewModel.selectTreatment(treatment)
                                    showEditDialog = true
                                },
                                onDelete = {
                                    treatmentToDelete = treatment
                                    showDeleteDialog = true
                                },
                                onOpenMeds = {
                                    navController.navigate("treatmentMeds/${treatment.id}")
                                }
                            )
                        }
                    }
                }
            }
        }

        // FAB extendido para crear
        ExtendedFloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = Color(0xFFFF6B6B),
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(8.dp)
        ) {
            Icon(
                Icons.Default.LocalHospital,
                contentDescription = "Crear",
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Crear",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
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

    // Dialog para agregar tratamiento - ARREGLADO
    if (showAddDialog) {
        TreatmentDialog(
            title = "Nuevo Tratamiento",
            onDismiss = { showAddDialog = false },
            onSave = { name, description ->
                val userId = user?.id ?: return@TreatmentDialog
                val treatment = Treatment(
                    id = 0L,
                    name = name,
                    description = description,
                    userId = userId
                )
                viewModel.createTreatment(treatment) {
                    showAddDialog = false
                }
            }
        )
    }

    // Dialog para editar tratamiento - ARREGLADO
    if (showEditDialog && selectedTreatment != null) {
        TreatmentDialog(
            title = "Editar Tratamiento",
            initialName = selectedTreatment!!.name,
            initialDescription = selectedTreatment!!.description,
            onDismiss = {
                showEditDialog = false
                viewModel.clearSelection()
            },
            onSave = { name, description ->
                val userId = user?.id ?: return@TreatmentDialog
                val updated = selectedTreatment!!.copy(
                    name = name,
                    description = description,
                    userId = userId
                )
                viewModel.updateTreatment(updated) {
                    showEditDialog = false
                    viewModel.clearSelection()
                }
            }
        )
    }

    // Dialog de confirmación para eliminar
    if (showDeleteDialog && treatmentToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                treatmentToDelete = null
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
                    "Eliminar tratamiento",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Text("¿Eliminar \"${treatmentToDelete!!.name}\"? También se eliminarán todos los medicamentos asociados.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        treatmentToDelete?.let {
                            viewModel.deleteTreatment(it.id, it.userId)
                        }
                        showDeleteDialog = false
                        treatmentToDelete = null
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
                        treatmentToDelete = null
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
private fun TreatmentCard(
    treatment: Treatment,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenMeds: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenMeds() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header del tratamiento
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ícono del tratamiento
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    Color(0xFFFF6B6B).copy(alpha = 0.2f),
                                    Color(0xFFFF6B6B).copy(alpha = 0.1f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.LocalHospital,
                        contentDescription = null,
                        tint = Color(0xFFFF6B6B),
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Info del tratamiento
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = treatment.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A1A)
                    )
                    Text(
                        text = if (treatment.description.isBlank()) "Sin descripción" else treatment.description,
                        fontSize = 14.sp,
                        color = Color(0xFF666666),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Badge de estado
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF10B59A).copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B59A))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Activo",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF10B59A)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Botón principal - Ver medicamentos
                Button(
                    onClick = onOpenMeds,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF6B6B)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.Medication,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Medicamentos", fontSize = 14.sp)
                }

                // Botón editar
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF6366F1).copy(alpha = 0.15f))
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = Color(0xFF6366F1),
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Botón eliminar
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(48.dp)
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

@Composable
private fun TreatmentDialog(
    title: String,
    initialName: String = "",
    initialDescription: String = "",
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var description by remember { mutableStateOf(initialDescription) }

    // Función para capitalizar texto
    fun capitalizeText(text: String): String {
        return if (text.isNotBlank()) {
            text.lowercase().replaceFirstChar { char -> char.uppercase() }
        } else {
            text
        }
    }

    // DIALOG ARREGLADO - Agregamos propiedades para que no se corte
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false // Esto permite que el diálogo use el ancho completo
        )
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp) // Padding alrededor del diálogo
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp), // Padding interno reducido
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Ícono grande hermoso
                Box(
                    modifier = Modifier
                        .size(72.dp) // Reducido un poco
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    Color(0xFFFF6B6B).copy(alpha = 0.2f),
                                    Color(0xFFFF6B6B).copy(alpha = 0.05f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (title.contains("Nuevo")) Icons.Default.LocalHospital else Icons.Default.Edit,
                        contentDescription = null,
                        tint = Color(0xFFFF6B6B),
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Título hermoso
                Text(
                    text = title,
                    fontSize = 22.sp, // Reducido un poco
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1A1A1A),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Text(
                    text = if (title.contains("Nuevo")) "Crea un nuevo plan de tratamiento médico" else "Modifica la información del tratamiento",
                    fontSize = 13.sp, // Reducido
                    color = Color(0xFF666666),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp, bottom = 20.dp) // Reducido
                )

                // Campos con iconos hermosos
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = capitalizeText(it)
                    },
                    label = { Text("Nombre del tratamiento") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.LocalHospital,
                            contentDescription = null,
                            tint = Color(0xFFFF6B6B),
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFF6B6B),
                        focusedLabelColor = Color(0xFFFF6B6B),
                        cursorColor = Color(0xFFFF6B6B),
                        focusedLeadingIconColor = Color(0xFFFF6B6B)
                    )
                )

                Spacer(modifier = Modifier.height(14.dp)) // Reducido

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = capitalizeText(it)
                    },
                    label = { Text("Descripción del tratamiento") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Description,
                            contentDescription = null,
                            tint = Color(0xFFFF6B6B),
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFF6B6B),
                        focusedLabelColor = Color(0xFFFF6B6B),
                        cursorColor = Color(0xFFFF6B6B),
                        focusedLeadingIconColor = Color(0xFFFF6B6B)
                    ),
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(24.dp)) // Reducido

                // Botones hermosos - ARREGLADOS para no cortarse
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp) // Espaciado reducido
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp), // Altura reducida
                        shape = RoundedCornerShape(23.dp), // Radio proporcional
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF666666)
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            width = 1.5.dp
                        )
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp) // Reducido
                        )
                        Spacer(modifier = Modifier.width(6.dp)) // Reducido
                        Text("Cancelar", fontSize = 14.sp, fontWeight = FontWeight.Medium) // Reducido
                    }

                    Button(
                        onClick = {
                            if (name.isNotBlank() && description.isNotBlank()) {
                                onSave(name, description)
                            }
                        },
                        enabled = name.isNotBlank() && description.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp), // Altura reducida
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF6B6B),
                            disabledContainerColor = Color(0xFFFF6B6B).copy(alpha = 0.3f)
                        ),
                        shape = RoundedCornerShape(23.dp), // Radio proporcional
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 6.dp,
                            pressedElevation = 2.dp
                        )
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp) // Reducido
                        )
                        Spacer(modifier = Modifier.width(6.dp)) // Reducido
                        Text("Guardar", fontSize = 14.sp, fontWeight = FontWeight.Bold) // Reducido
                    }
                }
            }
        }
    }
}