package com.pucetec.timeformed.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pucetec.timeformed.navigation.Routes
import com.pucetec.timeformed.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: UserViewModel) {
    val primaryBlue = Color(0xFF3B5998)
    val bgLight = Color(0xFFEAF6FF)

    val user = viewModel.user.collectAsState().value
    val displayName = user?.name ?: "Usuario"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TimeForMed", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryBlue),
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2E4475)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
                    }
                }
            )
        },
        containerColor = bgLight
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(bgLight)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Header con degradado + botones grandes
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF3B5998), Color(0xFF5F7BBF))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        "Hola, $displayName 👋",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Gestiona tus medicamentos y tratamientos fácilmente.",
                        fontSize = 14.sp,
                        color = Color(0xFFE7EEFF)
                    )
                    Spacer(Modifier.height(16.dp))

                    // Botones de acción grandes (3 botones ahora)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { navController.navigate(Routes.MEDS) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Medication,
                                contentDescription = null,
                                tint = Color(0xFF3B5998)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Ir a Medicamentos", color = Color(0xFF3B5998), fontSize = 16.sp)
                        }

                        OutlinedButton(
                            onClick = { navController.navigate(Routes.TREATMENTS) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.2.dp),
                            contentPadding = PaddingValues(vertical = 14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalHospital,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Ir a Tratamientos", color = Color.White, fontSize = 16.sp)
                        }

                        // ✅ NUEVO BOTÓN - MIS TOMAS
                        Button(
                            onClick = { navController.navigate(Routes.TAKES) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF10B59A),
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Mis Tomas de Hoy", color = Color.White, fontSize = 16.sp)
                        }
                    }
                }
            }

            // Tarjeta: Medicamentos
            FeatureCard(
                title = "Medicamentos",
                subtitle = "Crea, edita y elimina tus fármacos",
                icon = Icons.Default.Medication,
                primary = primaryBlue
            ) { navController.navigate(Routes.MEDS) }

            // Tarjeta: Tratamientos
            FeatureCard(
                title = "Tratamientos",
                subtitle = "Organiza tus tratamientos activos",
                icon = Icons.Default.LocalHospital,
                primary = primaryBlue
            ) { navController.navigate(Routes.TREATMENTS) }

            // ✅ NUEVA TARJETA - MIS TOMAS
            FeatureCard(
                title = "Mis Tomas",
                subtitle = "Revisa y marca tus tomas de hoy",
                icon = Icons.Default.Schedule,
                primary = Color(0xFF10B59A)
            ) { navController.navigate(Routes.TAKES) }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FeatureCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    primary: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F7FF)),
        elevation = CardDefaults.cardElevation(3.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(18.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E7FF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = primary)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = primary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF606A80))
            }
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primary)
            ) { Text("Abrir") }
        }
    }
}