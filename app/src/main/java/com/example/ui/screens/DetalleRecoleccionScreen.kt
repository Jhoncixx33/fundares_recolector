package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ArrowBack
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.domain.model.CollectionRouteModel
import com.example.ui.FundaresViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleRecoleccionScreen(
    viewModel: FundaresViewModel,
    routeId: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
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

    val isUploadingPhoto by viewModel.isUploadingPhoto.collectAsState()
    val uploadedPhotoUrl by viewModel.uploadedPhotoUrl.collectAsState()
    val photoUploadError by viewModel.photoUploadError.collectAsState()
    val selectedMaterial by viewModel.selectedMaterial.collectAsState()
    val weightText by viewModel.weightText.collectAsState()
    val notesText by viewModel.notesText.collectAsState()
    val showSuccessOverlay by viewModel.showSuccessOverlay.collectAsState()

    // ── Permission dialog state ───────────────────────────────────────────────
    var showRationaleDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    // ── Photo picker launcher ─────────────────────────────────────────────────
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onPhotoPicked(uri)
        }
    }

    // ── Permission launcher (for Android < 13) ────────────────────────────────
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        when {
            granted -> photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
            // If not granted AND rationale should no longer be shown → permanently denied
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU &&
                    !ContextCompat.checkSelfPermission(
                        context, Manifest.permission.READ_EXTERNAL_STORAGE
                    ).let { it == PackageManager.PERMISSION_GRANTED } -> {
                showSettingsDialog = true
            }
            else -> showRationaleDialog = true
        }
    }

    fun launchPhotoPicker() {
        when {
            // Android 13+ — PickVisualMedia uses the system photo picker (no permission needed)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
            // Older Android — check / request READ_EXTERNAL_STORAGE
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED -> {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
            else -> permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    // ── Rationale dialog: user denied once ───────────────────────────────────
    if (showRationaleDialog) {
        AlertDialog(
            onDismissRequest = { showRationaleDialog = false },
            icon = { Icon(Icons.Default.Photo, contentDescription = null) },
            title = { Text("Acceso a fotos") },
            text = {
                Text("Para adjuntar evidencia fotográfica del material recolectado, la app necesita acceder a tu galería.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showRationaleDialog = false
                    permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
                }) { Text("Permitir") }
            },
            dismissButton = {
                TextButton(onClick = { showRationaleDialog = false }) { Text("Ahora no") }
            }
        )
    }

    // ── Settings dialog: permission permanently denied ────────────────────────
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            title = { Text("Permiso requerido") },
            text = {
                Text("Has denegado el acceso a la galería de forma permanente. Ve a Configuración para habilitarlo manualmente.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showSettingsDialog = false
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                    )
                }) { Text("Ir a Configuración") }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // ── Show upload error as a Toast ──────────────────────────────────────────
    LaunchedEffect(photoUploadError) {
        photoUploadError?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    val scrollState = rememberScrollState()

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Detalle de Recolección - ${route.destinationName}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 16.sp,
                            maxLines = 1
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
                        IconButton(onClick = { /* Notifications */ }) {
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
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE2E2E2))
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = {
                            if (weightText.isEmpty() || weightText.toDoubleOrNull() == null) {
                                Toast.makeText(
                                    context,
                                    "Por favor ingrese un peso válido",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                viewModel.finalizeAndRegister(route.id)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("finalize_button"),
                        shape = RoundedCornerShape(28.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Registrar",
                                modifier = Modifier.size(20.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "FINALIZAR Y REGISTRAR",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF9F9F9))
                    .padding(innerPadding)
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // ── Photo frame ───────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.77f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF3F3F3))
                        .border(2.dp, Color(0xFFC0C9BB), RoundedCornerShape(12.dp))
                        .clickable {
                            if (uploadedPhotoUrl == null && !isUploadingPhoto) {
                                launchPhotoPicker()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isUploadingPhoto -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "Procesando imagen...",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        uploadedPhotoUrl != null -> {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(uploadedPhotoUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Foto Material",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp)
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.6f))
                                        .clickable { viewModel.deletePhoto() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Borrar",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        else -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1B5E20).copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddAPhoto,
                                        contentDescription = "Nueva Foto",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Text(
                                    text = "Añadir Foto del Material",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Toca para abrir la galería (JPG, PNG)",
                                    fontSize = 12.sp,
                                    color = Color(0xFF41493E)
                                )
                            }
                        }
                    }
                }

                // ── Material type grid ────────────────────────────────────────
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "TIPO DE MATERIAL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF41493E),
                        letterSpacing = 1.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MaterialButton(
                            label = "Plástico",
                            icon = Icons.Default.Layers,
                            isSelected = selectedMaterial == "Plástico",
                            onClick = { viewModel.selectedMaterial.value = "Plástico" },
                            modifier = Modifier.weight(1f)
                        )
                        MaterialButton(
                            label = "Papel",
                            icon = Icons.Default.Description,
                            isSelected = selectedMaterial == "Papel",
                            onClick = { viewModel.selectedMaterial.value = "Papel" },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MaterialButton(
                            label = "Vidrio",
                            icon = Icons.Default.LocalBar,
                            isSelected = selectedMaterial == "Vidrio",
                            onClick = { viewModel.selectedMaterial.value = "Vidrio" },
                            modifier = Modifier.weight(1f)
                        )
                        MaterialButton(
                            label = "Metal",
                            icon = Icons.Default.Construction,
                            isSelected = selectedMaterial == "Metal",
                            onClick = { viewModel.selectedMaterial.value = "Metal" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // ── Weight & notes inputs ─────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "PESO ESTIMADO (KG)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF41493E),
                            letterSpacing = 0.5.sp
                        )
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { viewModel.weightText.value = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("weight_input"),
                            placeholder = { Text("0.00") },
                            trailingIcon = {
                                Text(
                                    text = "kg",
                                    color = Color(0xFF1A1C1C),
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                unfocusedBorderColor = Color(0xFFC0C9BB),
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            singleLine = true
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "NOTAS ADICIONALES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF41493E),
                            letterSpacing = 0.5.sp
                        )
                        OutlinedTextField(
                            value = notesText,
                            onValueChange = { viewModel.notesText.value = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("notes_input"),
                            placeholder = { Text("Ej: Material pre-lavado...") },
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                unfocusedBorderColor = Color(0xFFC0C9BB),
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            ),
                            singleLine = true
                        )
                    }
                }

                // ── Validation info card ──────────────────────────────────────
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFBDEFBE).copy(alpha = 0.25f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFBDEFBE), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = Color(0xFF00450D),
                            modifier = Modifier.size(24.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Información validada",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1C1B1F)
                            )
                            Text(
                                text = "Al registrar, los datos serán enviados automáticamente a la central de Fundares para su procesamiento logístico.",
                                fontSize = 12.sp,
                                color = Color(0xFF41493E)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(60.dp))
            }
        }

        // ── Success overlay ───────────────────────────────────────────────────
        AnimatedVisibility(
            visible = showSuccessOverlay,
            enter = fadeIn(animationSpec = tween(500)),
            exit = fadeOut(animationSpec = tween(500)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Sincronizado",
                            tint = Color.White,
                            modifier = Modifier.size(96.dp)
                        )
                    }
                    Text(
                        text = "Registro Exitoso",
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Los datos han sido sincronizados con Fundares.",
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun MaterialButton(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerBg = if (isSelected) Color(0xFF1B5E20) else Color.White
    val contentColor = if (isSelected) Color.White else Color(0xFF00450D)
    val borderColor = if (isSelected) Color(0xFF1B5E20) else Color(0xFFC0C9BB)

    Card(
        modifier = modifier
            .height(52.dp)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(20.dp))
            Text(text = label, color = contentColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
