package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.model.CollectionRouteModel
import com.example.ui.FundaresViewModel
import com.example.ui.Screen
import com.example.ui.Tab
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: FundaresViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val profile by viewModel.profile.collectAsState()
    val routes by viewModel.routes.collectAsState()
    val logs by viewModel.logs.collectAsState()

    // Calculate dynamic stats
    val completedRoutes = routes.filter { it.status == "COMPLETADO" }
    val completedCount = completedRoutes.size

    val extraWeight = logs.sumOf { it.weightKg }
    val totalWeightKg = 450 + extraWeight
    val totalKm = 12.4 + (completedCount - 1).coerceAtLeast(0) * 4.2

    // Environmental impacts
    val treesSaved = 12 + (extraWeight * 0.02).toInt()
    val co2Avoided = 85 + (extraWeight * 0.15).toInt()
    val waterSaved = 1200 + (extraWeight * 2.5).toInt()

    // Dialog for logging out
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Cerrar Sesión") },
            text = { Text("¿Deseas reiniciar la aplicación y borrar todos los datos locales?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    }
                ) {
                    Text("Reiniciar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .border(1.dp, Color(0xFFC0C9BB), CircleShape)
                                .clickable { showLogoutDialog = true }
                        ) {
                            // User avatar matching image 3 (Hispanic male coordinator)
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data("https://lh3.googleusercontent.com/aida-public/AB6AXuBsK-xG2w4IVhSFaR-_a4Tw2N7x6qpLclnGUuogn05RiA-1IXS6OwyYtUupoPithkbgKlu1rrNMhXK0cTWsDHf5Entk9M1-6o7ULcSJIV0IYcAxjxufI-92x9WZR-_eotMonBkLZKgrR5Y-trOmYdfxhOnmRRtb5qub4jJjJonp7G_QKM3rZVSzmAXvrkXHTzdj39txfgyxWJXsa4vrO6mjby0hMO3XWiDNbIkntw2RVx7dLvr1G-U2Yv8HrpjD8g0_jJUBYFSwipY")
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Perfil del Coordinador",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Text(
                            text = "Fundares",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 20.sp
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { /* Notification action */ },
                        modifier = Modifier.testTag("notification_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notificaciones",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                modifier = Modifier.border(0.dp, Color.Transparent) // Border controlled externally
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF9F9F9))
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            // Welcome Section
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Hola, ${profile?.fullName ?: "Juan"}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1C1C)
                    )
                    // Status Badge row
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFBDEFBE))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Realizado",
                            tint = Color(0xFF00450D),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$completedCount Recolecciones completadas hoy",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF002109)
                        )
                    }
                }
            }

            // Bento Grid: CTA Box & Compact Boxes
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    
                    // Large Bento: Acción Rápida
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B5E20)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .border(1.dp, Color(0xFF717A6D), RoundedCornerShape(16.dp))
                            .clickable {
                                // Find first pending route and navigate, or default to Route 1
                                val firstPending = routes.firstOrNull { it.status == "PENDIENTE" }
                                val targetId = firstPending?.id ?: 1
                                viewModel.navigateTo(Screen.EnRuta(targetId))
                            },
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Large background recycling icon rotated matching image
                            Icon(
                                imageVector = Icons.Default.Recycling,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.08f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 16.dp, y = 16.dp)
                                    .size(140.dp)
                            )
                            
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "ACCIÓN RÁPIDA",
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.9f),
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "INICIAR NUEVA RECOLECCIÓN",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color.White
                                    )
                                }
                                
                                Button(
                                    onClick = {
                                        val firstPending = routes.firstOrNull { it.status == "PENDIENTE" }
                                        val targetId = firstPending?.id ?: 1
                                        viewModel.navigateTo(Screen.EnRuta(targetId))
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Color(0xFF00450D)
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "COMENZAR RUTA",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.ArrowForward,
                                            contentDescription = "Ir",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Stats row (2 columns)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Stats Box 1: Distance
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, Color(0xFFC0C9BB).copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Distancia",
                                    tint = Color(0xFF055F18),
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = "Km Recorridos",
                                        fontSize = 12.sp,
                                        color = Color(0xFF41493E),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = String.format(Locale.US, "%.1f km", totalKm),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1A1C1C)
                                    )
                                }
                            }
                        }

                        // Stats Box 2: Total Weight
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, Color(0xFFC0C9BB).copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Eco,
                                    contentDescription = "Peso",
                                    tint = Color(0xFF055F18),
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = "Peso Total",
                                        fontSize = 12.sp,
                                        color = Color(0xFF41493E),
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${totalWeightKg.toInt()} kg",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1A1C1C)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Horizontal Scroll Tu Impacto Ambiental
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Tu Impacto Ambiental",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1C1C)
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Impact Card 1
                        ImpactItem(
                            icon = Icons.Default.Forest,
                            label = "Árboles Salvados",
                            value = "$treesSaved árboles",
                            backgroundColor = Color(0xFFBDEFBE)
                        )

                        // Impact Card 2
                        ImpactItem(
                            icon = Icons.Default.CloudDone,
                            label = "CO2 Evitado",
                            value = "$co2Avoided kg",
                            backgroundColor = Color(0xFFBDEFBE)
                        )

                        // Impact Card 3
                        ImpactItem(
                            icon = Icons.Default.WaterDrop,
                            label = "Agua Ahorrada",
                            value = String.format(Locale.US, "%,d L", waterSaved),
                            backgroundColor = Color(0xFFBDEFBE)
                        )
                    }
                }
            }

            // Routes of Today Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rutas de Hoy",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1C1C)
                    )
                    TextButton(onClick = { viewModel.selectTab(Tab.Routes) }) {
                        Text(
                            text = "Ver todo",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // List of today's routes
            items(routes) { route ->
                RouteListItem(
                    route = route,
                    onClick = {
                        if (route.status == "PENDIENTE" || route.status == "EN_PROGRESO") {
                            viewModel.navigateTo(Screen.EnRuta(route.id))
                        } else {
                            // Already completed, toast or log detail
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ImpactItem(
    icon: ImageVector,
    label: String,
    value: String,
    backgroundColor: Color
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        modifier = Modifier
            .width(140.dp)
            .height(110.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF00450D),
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = Color(0xFF002109).copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF002109)
                )
            }
        }
    }
}

@Composable
fun RouteListItem(
    route: CollectionRouteModel,
    onClick: () -> Unit
) {
    val isCompleted = route.status == "COMPLETADO"
    val containerBg = if (isCompleted) Color(0xFFBDEFBE).copy(alpha = 0.2f) else Color.White

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFC0C9BB).copy(alpha = 0.8f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerBg),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Circle icon background matching status
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isCompleted) Color(0xFFBDEFBE) else Color(0xFFEEEEEE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Default.CheckCircle else if (route.name.contains("Compostaje")) Icons.Default.Recycling else Icons.Default.Map,
                        contentDescription = "Status Icon",
                        tint = if (isCompleted) Color(0xFF00450D) else Color(0xFF00450D),
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = route.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1C1C),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isCompleted) "Completado ${route.completedTimeDesc}" else route.nextStopDesc,
                        fontSize = 12.sp,
                        color = Color(0xFF41493E),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Status Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isCompleted) Color(0xFFBDEFBE) else Color(0xFFE2E2E2))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isCompleted) "Completado" else "Pendiente",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isCompleted) Color(0xFF426E47) else Color(0xFF41493E)
                    )
                }
                
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Ver Ruta",
                    tint = Color(0xFF41493E),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
