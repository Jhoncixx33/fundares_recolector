package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.model.CollectionRouteModel
import com.example.presentation.enruta.CollectorStreamState
import com.example.presentation.enruta.EnRutaViewModel
import com.example.presentation.enruta.LocationState
import com.example.ui.FundaresViewModel
import com.example.ui.Screen
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnRutaScreen(
    viewModel: FundaresViewModel,
    routeId: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val enRutaViewModel: EnRutaViewModel = viewModel()

    val routes by viewModel.routes.collectAsState()
    val route = routes.find { it.id == routeId } ?: routes.firstOrNull() ?: CollectionRouteModel(
        id = 1,
        name = "Sector Norte - Bloque B",
        destinationName = "TechCorp",
        address = "Av. Industrial #405, Sector 7",
        arrivalTimeEstMin = 8,
        distanceKm = 1.2,
        materialTypes = "Plástico & Papel",
        isPriority = true,
        status = "PENDIENTE",
        nextStopDesc = "Próxima parada: 10:30 AM"
    )

    val userLocationState by enRutaViewModel.userLocationState.collectAsState()
    val collectorStreamState by enRutaViewModel.collectorStreamState.collectAsState()

    // ── Location permission launcher ──────────────────────────────────────────
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            enRutaViewModel.fetchUserLocation()
        } else {
            enRutaViewModel.onLocationPermissionDenied()
        }
    }

    // ── Request location permission on first composition ─────────────────────
    LaunchedEffect(Unit) {
        val hasFine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        when {
            hasFine || hasCoarse -> enRutaViewModel.fetchUserLocation()
            else -> locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // ── Start collector tracking once user position is known ──────────────────
    LaunchedEffect(userLocationState) {
        val state = userLocationState
        if (state is LocationState.Available) {
            enRutaViewModel.startCollectorTracking(state.lat, state.lng)
        }
    }

    // ── Pause tracking when screen goes to background, resume on foreground ───
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> enRutaViewModel.stopCollectorTracking()
                Lifecycle.Event.ON_START -> {
                    val state = enRutaViewModel.userLocationState.value
                    if (state is LocationState.Available) {
                        enRutaViewModel.startCollectorTracking(state.lat, state.lng)
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // ── Pulse animation for "Tú" marker ───────────────────────────────────────
    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "PulseScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "PulseAlpha"
    )

    // ── Smooth animated collector marker offset (interpolated) ────────────────
    val collectorOffsetX = remember { androidx.compose.animation.core.Animatable(0.75f) }
    val collectorOffsetY = remember { androidx.compose.animation.core.Animatable(0.22f) }

    LaunchedEffect(collectorStreamState) {
        if (collectorStreamState is CollectorStreamState.Streaming) {
            val streaming = collectorStreamState as CollectorStreamState.Streaming
            val userLat = (userLocationState as? LocationState.Available)?.lat ?: return@LaunchedEffect
            val userLng = (userLocationState as? LocationState.Available)?.lng ?: return@LaunchedEffect

            // Map coordinates to canvas [0..1] fractions for the static map image
            val latRange = 0.022  // ~2.4 km lat spread
            val lngRange = 0.022
            val rawX = ((streaming.lng - (userLng - lngRange / 2)) / lngRange).toFloat()
                .coerceIn(0.05f, 0.95f)
            val rawY = (1f - ((streaming.lat - (userLat - latRange / 2)) / latRange).toFloat())
                .coerceIn(0.05f, 0.95f)
            collectorOffsetX.animateTo(rawX, animationSpec = tween(800))
            collectorOffsetY.animateTo(rawY, animationSpec = tween(800))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Fundares",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(
                            imageVector = Icons.Outlined.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notificaciones",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFE8E8E8))
        ) {
            // ── Map viewport ──────────────────────────────────────────────────
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data("https://lh3.googleusercontent.com/aida-public/AB6AXuDciFenlWSgrFg-viSz5ZPpw8c40UNM6SpCo_GfhKxhvhgFxuCgdTEhkjJETjrhO3kshc7FVXHgdZ2TneO9I-dRd_wLqv63hNYuoQsVosqighC57ejsznqQpqQ7sKK0Id5HJBEDZIl-cQYmeyTE87lxGGlZ6DvLBxNQbvhR54WbHtrZAuc0M_7hFWP9JuAuH-zKXTdVjoA71HYT1jtoJd1DwFjQt1jFnvXsy1WFjerhtEZpU0tVrSc1naiHPWoV5K8IlKNGUI5pC4s")
                        .crossfade(true)
                        .build(),
                    contentDescription = "Mapa Satelital de Navegación",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.85f
                )

                // Route path overlay
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val start = Offset(w * 0.3f, h * 0.65f)
                    val end = Offset(w * collectorOffsetX.value, h * collectorOffsetY.value)

                    drawPath(
                        path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(start.x, start.y)
                            quadraticTo(w * 0.45f, h * 0.55f, end.x, end.y)
                        },
                        color = Color(0xFF00450D).copy(alpha = 0.2f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 12f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                        )
                    )
                    drawPath(
                        path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(start.x, start.y)
                            quadraticTo(w * 0.45f, h * 0.55f, end.x, end.y)
                        },
                        color = Color(0xFFACF4A4),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
                    )
                }

                // ── "Tú" marker (user / truck) ────────────────────────────────
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = 100.dp, y = (-220).dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size((48.dp.value * pulseScale).dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00450D).copy(alpha = pulseAlpha))
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalShipping,
                                contentDescription = "Camión",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.9f))
                                .border(1.dp, Color(0xFFC0C9BB), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (userLocationState is LocationState.Available) "Tú" else "···",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // ── Collector marker (animated position) ──────────────────────
                if (collectorStreamState is CollectorStreamState.Streaming) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val markerX = (maxWidth * collectorOffsetX.value).coerceIn(0.dp, maxWidth - 60.dp)
                        val markerY = (maxHeight * collectorOffsetY.value).coerceIn(0.dp, maxHeight - 80.dp)
                        Box(
                            modifier = Modifier
                                .offset(x = markerX - 30.dp, y = markerY)
                                .clickable {
                                    val speed = (collectorStreamState as CollectorStreamState.Streaming).speedKmh
                                    Toast.makeText(
                                        context,
                                        "Recolector: %.1f km/h".format(speed),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF055F18))
                                        .border(2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DirectionsBike,
                                        contentDescription = "Recolector",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White)
                                        .border(1.dp, Color(0xFFC0C9BB), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "Recolector",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1A1C1C)
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Destination factory marker (fixed) ────────────────────────
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-80).dp, y = 140.dp)
                        .clickable {
                            Toast.makeText(context, "Entidad: ${route.destinationName}", Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF055F18))
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Business, contentDescription = "Destino", tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .border(1.dp, Color(0xFFC0C9BB), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                Text(text = route.destinationName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1C))
                            }
                        }
                    }
                }
            }

            // ── Status / stream indicator banner ──────────────────────────────
            val bannerText = when (collectorStreamState) {
                is CollectorStreamState.Disconnected -> "GPS DESCONECTADO"
                is CollectorStreamState.Connecting -> "CONECTANDO..."
                is CollectorStreamState.Reconnecting -> "ACTUALIZANDO..."
                is CollectorStreamState.Streaming -> {
                    val spd = (collectorStreamState as CollectorStreamState.Streaming).speedKmh
                    "RUTA EN PROGRESO · %.0f km/h".format(spd)
                }
            }
            val bannerColor = if (collectorStreamState is CollectorStreamState.Streaming)
                Color(0xFFBDEFBE) else Color(0xFFFFF3CD)

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(bannerColor.copy(alpha = 0.95f))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (collectorStreamState is CollectorStreamState.Streaming)
                                    MaterialTheme.colorScheme.primary else Color(0xFFFF8F00)
                            )
                    )
                    Text(
                        text = bannerText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF002109),
                        letterSpacing = 1.sp
                    )
                }
            }

            // ── GPS location status (top-right when not yet acquired) ─────────
            if (userLocationState is LocationState.Loading || userLocationState is LocationState.Timeout || userLocationState is LocationState.PermissionDenied) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 16.dp, top = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.92f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    val gpsMsg = when (userLocationState) {
                        LocationState.Loading -> "Obteniendo GPS..."
                        LocationState.Timeout -> "GPS sin señal"
                        LocationState.PermissionDenied -> "GPS denegado"
                        else -> ""
                    }
                    Text(text = gpsMsg, fontSize = 11.sp, color = Color(0xFF41493E), fontWeight = FontWeight.Medium)
                }
            }

            // ── Map controls (zoom / recenter) ────────────────────────────────
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = {
                        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        if (hasFine) enRutaViewModel.fetchUserLocation()
                        else Toast.makeText(context, "Centrando mapa...", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFC0C9BB), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = "Mi ubicación", tint = Color(0xFF41493E))
                }

                IconButton(
                    onClick = { Toast.makeText(context, "Cambiando capas...", Toast.LENGTH_SHORT).show() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFC0C9BB), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Default.Layers, contentDescription = "Capas del mapa", tint = Color(0xFF41493E))
                }
            }

            // ── Bottom destination card ───────────────────────────────────────
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp, start = 20.dp, end = 20.dp, top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFC0C9BB))
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text(
                                text = "PROXIMA PARADA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF1B5E20).copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Business, contentDescription = null, tint = Color(0xFF00450D), modifier = Modifier.size(16.dp))
                                }
                                Text(text = "Empresa: ${route.destinationName}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1C))
                            }
                            Row(
                                modifier = Modifier.padding(top = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color(0xFF41493E), modifier = Modifier.size(16.dp))
                                Text(text = route.address, fontSize = 13.sp, color = Color(0xFF41493E))
                            }

                            // ── Show user's GPS coordinates if available ──────
                            if (userLocationState is LocationState.Available) {
                                val loc = userLocationState as LocationState.Available
                                Row(
                                    modifier = Modifier.padding(top = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.GpsFixed, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "GPS: %.4f, %.4f".format(loc.lat, loc.lng),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.padding(top = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Llegada estimada: ${route.arrivalTimeEstMin} min",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFEEEEEE)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.7f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp, horizontal = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "DISTANCIA", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF41493E), letterSpacing = 0.5.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = String.format(Locale.US, "%.1f km", route.distanceKm),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFBDEFBE))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Inventory, contentDescription = null, tint = Color(0xFF00450D), modifier = Modifier.size(14.dp))
                                Text(text = route.materialTypes, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF002109))
                            }
                        }
                        if (route.isPriority) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFEEEEEE))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.PriorityHigh, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                                    Text(text = "Recolección Prioritaria", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1C))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.navigateTo(Screen.DetalleRecoleccion(route.id)) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("arrival_button"),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "LLEGUÉ AL PUNTO DE RECOLECCIÓN", fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                        }
                    }
                }
            }
        }
    }
}
