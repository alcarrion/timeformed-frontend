package com.pucetec.timeformed.ui.meds

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.pucetec.timeformed.viewmodel.MedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedsScreen(
    navController: NavController,
    userId: Long, // 👈 pásalo desde la pantalla anterior / sesión
    viewModel: MedViewModel = viewModel()
) {
    // ---------- Estados del VM ----------
    val meds by viewModel.meds.collectAsState()
    val selectedMed by viewModel.selectedMed.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState(initial = false)
    val error by viewModel.error.collectAsState(initial = null)

    // ---------- Estados locales ----------
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var deletePressedId by remember { mutableStateOf<Long?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    // ---------- Paleta local ----------
    val brandPrimary = Color(0xFF10B59A)
    val brandPrimaryDark = Color(0xFF0EA07F)
    val onSurfaceFixed = Color(0xFF0F172A)
    val outline = Color(0xFFCBD5E1)

    val localColors = lightColorScheme(
        primary = brandPrimary,
        onPrimary = Color.White,
        secondary = brandPrimaryDark,
        onSecondary = Color.White,
        background = Color.White,
        onBackground = onSurfaceFixed,
        surface = Color.White,
        onSurface = onSurfaceFixed,
        outline = outline
    )

    val tfColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = onSurfaceFixed,
        unfocusedTextColor = onSurfaceFixed,
        disabledTextColor = onSurfaceFixed.copy(alpha = 0.4f),
        cursorColor = brandPrimary,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedBorderColor = brandPrimary,
        unfocusedBorderColor = outline,
        focusedLabelColor = brandPrimary,
        unfocusedLabelColor = onSurfaceFixed.copy(alpha = 0.7f)
    )

    // Cargar meds del usuario (una vez y cuando cambie userId)
    LaunchedEffect(userId) {
        viewModel.setUserId(userId)
        // setUserId ya llama loadMedsForUser(userId)
    }

    // Sincronizar el formulario al seleccionar/limpiar
    LaunchedEffect(selectedMed) {
        if (selectedMed != null) {
            name = selectedMed!!.name
            description = selectedMed!!.description
        } else {
            name = ""
            description = ""
        }
    }

    // Mostrar errores en Snackbar
    LaunchedEffect(error) {
        error?.let { snackbarHostState.showSnackbar(it) }
    }

    MaterialTheme(colorScheme = localColors) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        viewModel.clearSelection()
                        name = ""
                        description = ""
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape
                ) { Icon(Icons.Default.Add, contentDescription = "Nuevo medicamento") }
            }
        ) { padding ->

            Box(Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    // ---------- Header ----------
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF12C2B1), brandPrimaryDark)
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Medicamentos",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )

                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = null,
                                        tint = brandPrimaryDark.copy(alpha = 0.9f)
                                    )
                                },
                                placeholder = { Text("Buscar medicamentos...") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = tfColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // ---------- Contenido ----------
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                            .offset(y = (-24).dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // ---------- Formulario ----------
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FFFE)),
                            elevation = CardDefaults.cardElevation(6.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (selectedMed == null) "Añadir medicamento" else "Editar medicamento",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                )

                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Nombre") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = tfColors,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = description,
                                    onValueChange = { description = it },
                                    label = { Text("Descripción") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = tfColors,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    if (selectedMed == null) {
                                        Button(
                                            onClick = {
                                                if (name.isNotBlank() && description.isNotBlank()) {
                                                    viewModel.createMed(
                                                        name = name,
                                                        description = description,
                                                        userId = userId // 👈 importante
                                                    ) {
                                                        name = ""
                                                        description = ""
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = brandPrimary)
                                        ) { Text("Agregar") }
                                    } else {
                                        Button(
                                            onClick = {
                                                val id = selectedMed!!.id
                                                viewModel.updateMed(
                                                    id = id,
                                                    name = name,
                                                    description = description,
                                                    userId = userId // 👈 importante
                                                ) {
                                                    viewModel.clearSelection()
                                                    name = ""
                                                    description = ""
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = brandPrimary)
                                        ) { Text("Guardar cambios") }

                                        Spacer(Modifier.width(8.dp))

                                        OutlinedButton(
                                            onClick = {
                                                viewModel.clearSelection()
                                                name = ""
                                                description = ""
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = MaterialTheme.colorScheme.onSurface
                                            ),
                                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                                width = 1.dp,
                                                brush = Brush.linearGradient(listOf(outline, outline))
                                            )
                                        ) { Text("Cancelar") }
                                    }
                                }
                            }
                        }

                        // ---------- Lista ----------
                        val filtered = remember(meds, search) {
                            if (search.isBlank()) meds
                            else meds.filter {
                                it.name.contains(search, ignoreCase = true) ||
                                        it.description.contains(search, ignoreCase = true)
                            }
                        }

                        if (filtered.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Sin resultados",
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filtered, key = { it.id }) { med ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.selectMed(med.id) },
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFCFEFF)),
                                        elevation = CardDefaults.cardElevation(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(brandPrimary, brandPrimaryDark)
                                                        )
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("💊", fontWeight = FontWeight.SemiBold)
                                            }

                                            Spacer(Modifier.width(12.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    med.name,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                )
                                                Text(
                                                    med.description,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                                )
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = { viewModel.selectMed(med.id) },
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFFE6FFF8))
                                                ) {
                                                    Icon(
                                                        Icons.Default.Edit,
                                                        contentDescription = "Editar",
                                                        tint = brandPrimaryDark
                                                    )
                                                }

                                                Spacer(Modifier.width(8.dp))

                                                IconButton(
                                                    onClick = {
                                                        deletePressedId = med.id
                                                        viewModel.deleteMed(med.id)
                                                    },
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (deletePressedId == med.id) Color(0xFFFFEAEA)
                                                            else Color(0xFFF4F6F8)
                                                        )
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Eliminar",
                                                        tint = if (deletePressedId == med.id) Color(0xFFD32F2F)
                                                        else Color(0xFF5C6672)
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

                // ---------- Loading Overlay ----------
                if (isLoading) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.06f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}
