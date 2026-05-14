package com.namma.raste.health.ui.screens.report

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.namma.raste.health.R
import com.namma.raste.health.domain.model.DamageType
import com.namma.raste.health.domain.model.Severity
import com.namma.raste.health.ui.components.CameraPreview
import com.namma.raste.health.ui.components.RoadImage
import com.namma.raste.health.ui.components.captureImage
import com.namma.raste.health.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DamageReportScreen(
    viewModel: DamageReportViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val haptic = LocalHapticFeedback.current

    if (uiState.isSubmitted) {
        LaunchedEffect(Unit) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ANOMALY AUDIT", style = MaterialTheme.typography.labelLarge, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryEmerald)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepSlate, titleContentColor = TextPrimary)
            )
        },
        containerColor = DeepSlate
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(20.dp)
        ) {
            StepProgressBar(currentStep = uiState.currentStep)
            Spacer(modifier = Modifier.height(32.dp))

            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = uiState.currentStep,
                    transitionSpec = {
                        slideInHorizontally { if (targetState > initialState) it else -it } + fadeIn() togetherWith 
                        slideOutHorizontally { if (targetState > initialState) -it else it } + fadeOut()
                    },
                    label = "step_nav"
                ) { step ->
                    when (step) {
                        1 -> LocationStep(
                            roadId = uiState.roadId,
                            siteName = uiState.siteName,
                            onSiteNameChanged = viewModel::setSiteName,
                            onLocationSelected = viewModel::setLocation
                        )
                        2 -> DamageTypeStep(selectedType = uiState.damageType, onTypeSelected = viewModel::setDamageType)
                        3 -> SeverityStep(selectedSeverity = uiState.severity, onSeveritySelected = viewModel::setSeverity)
                        4 -> PhotoStep(photoPath = uiState.photoPath, onPhotoCaptured = viewModel::setPhotoPath)
                        5 -> DescriptionStep(description = uiState.description, onDescriptionChanged = viewModel::setDescription)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val canGoBack = if (uiState.roadId != 0) uiState.currentStep > 2 else uiState.currentStep > 1
                if (canGoBack) {
                    TextButton(
                        onClick = { viewModel.previousStep() },
                        colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                    ) {
                        Text("PREVIOUS", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Button(
                    onClick = {
                        if (uiState.currentStep < 5) viewModel.nextStep() else viewModel.submitReport()
                    },
                    modifier = Modifier.height(56.dp).widthIn(min = 160.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.currentStep == 5) AlertRed else PrimaryEmerald
                    ),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !uiState.isSubmitting && when (uiState.currentStep) {
                        1 -> true
                        2 -> uiState.damageType != null
                        3 -> uiState.severity != null
                        4 -> uiState.photoPath != null
                        5 -> uiState.description.length >= 20
                        else -> false
                    }
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = TextOnEmerald, strokeWidth = 2.dp)
                    } else {
                        Text(
                            if (uiState.currentStep < 5) "CONTINUE" else "TRANSMIT DATA", 
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepProgressBar(currentStep: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (i in 1..5) {
            val isActive = i <= currentStep
            val color = if (isActive) PrimaryEmerald else GlassBorder
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .weight(1f)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(color)
                    .animateContentSize()
            )
        }
    }
}

@Composable
fun LocationStep(
    roadId: Int,
    siteName: String,
    onSiteNameChanged: (String) -> Unit,
    onLocationSelected: (Double, Double, String?) -> Unit
) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    val dharwad = LatLng(15.4589, 75.0078)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(dharwad, 15f)
    }

    var searchQuery by remember { mutableStateOf("") }
    var currentAddress by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val performSearch = {
        if (searchQuery.isNotBlank()) {
            scope.launch {
                try {
                    val geocoder = android.location.Geocoder(context)
                    val addresses = withContext(Dispatchers.IO) {
                        geocoder.getFromLocationName(searchQuery, 1)
                    }
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        currentAddress = addr.getAddressLine(0)
                        cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(LatLng(addr.latitude, addr.longitude), 15f))
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    Column {
        if (roadId == 0) {
            Text("SITE IDENTIFICATION", style = MaterialTheme.typography.labelSmall, color = PrimaryEmerald)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = siteName,
                onValueChange = onSiteNameChanged,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g., Kelageri Lake Road Extension", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryEmerald,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        Text("GEO-LOCATION", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(modifier = Modifier.height(12.dp))
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(zoomControlsEnabled = false)
            ) {
                Marker(
                    state = MarkerState(position = cameraPositionState.position.target),
                    title = "Audit Point"
                )
            }
            
            // Engineering HUD Overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 2.dp.toPx()
                val cornerSize = 40.dp.toPx()
                
                // Top-Left Corner
                drawPath(
                    path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, cornerSize)
                        lineTo(0f, 0f)
                        lineTo(cornerSize, 0f)
                    },
                    color = PrimaryEmerald.copy(alpha = 0.5f),
                    style = Stroke(width = strokeWidth)
                )
                
                // Bottom-Right Corner
                drawPath(
                    path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width - cornerSize, size.height)
                        lineTo(size.width, size.height)
                        lineTo(size.width, size.height - cornerSize)
                    },
                    color = PrimaryEmerald.copy(alpha = 0.5f),
                    style = Stroke(width = strokeWidth)
                )
            }

            // Overlay HUD Controls
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 8.dp)
                ) {
                    IconButton(onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                            fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                                loc?.let {
                                    scope.launch {
                                        cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(LatLng(it.latitude, it.longitude), 16f))
                                    }
                                }
                            }
                        }
                    }) {
                        Icon(Icons.Default.MyLocation, null, tint = SoftTeal)
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = currentAddress ?: "Pinpoint audit location on map",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        LaunchedEffect(cameraPositionState.position.target) {
            onLocationSelected(
                cameraPositionState.position.target.latitude, 
                cameraPositionState.position.target.longitude,
                currentAddress
            )
        }
    }
}

@Composable
fun DamageTypeStep(selectedType: DamageType?, onTypeSelected: (DamageType) -> Unit) {
    val types = listOf(
        DamageTypeInfo(DamageType.CRACK, "Surface Crack", Icons.Default.Warning),
        DamageTypeInfo(DamageType.POTHOLE, "Pothole", Icons.Default.Report),
        DamageTypeInfo(DamageType.WATERLOGGING, "Waterlogging", Icons.Default.WaterDrop),
        DamageTypeInfo(DamageType.DRAIN_BLOCKED, "Drainage", Icons.Default.Build),
        DamageTypeInfo(DamageType.EROSION, "Erosion", Icons.Default.Terrain),
        DamageTypeInfo(DamageType.OTHER, "Other", Icons.Default.Info)
    )

    Column {
        Text("ANOMALY CLASSIFICATION", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(modifier = Modifier.height(16.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2), 
            verticalArrangement = Arrangement.spacedBy(12.dp), 
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(types) { type ->
                val isSelected = selectedType == type.type
                Box(
                    modifier = Modifier
                        .height(100.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) PrimaryEmerald.copy(alpha = 0.15f) else GlassSurface)
                        .border(1.dp, if (isSelected) PrimaryEmerald else GlassBorder, RoundedCornerShape(16.dp))
                        .clickable { onTypeSelected(type.type) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(type.icon, null, tint = if (isSelected) PrimaryEmerald else TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(type.label, style = MaterialTheme.typography.labelMedium, color = if (isSelected) TextPrimary else TextSecondary)
                    }
                }
            }
        }
    }
}

data class DamageTypeInfo(val type: DamageType, val label: String, val icon: ImageVector)

@Composable
fun SeverityStep(selectedSeverity: Severity?, onSeveritySelected: (Severity) -> Unit) {
    Column {
        Text("AI SEVERITY ANALYSIS", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(modifier = Modifier.height(16.dp))
        Severity.entries.forEach { severity ->
            val color = when(severity) {
                Severity.LOW -> SoftTeal
                Severity.MEDIUM -> WarningAmber
                Severity.HIGH -> Color.Magenta
                Severity.CRITICAL -> AlertRed
            }
            val isSelected = selectedSeverity == severity
            
            Surface(
                onClick = { onSeveritySelected(severity) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                color = if (isSelected) color.copy(alpha = 0.1f) else GlassSurface,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) color else GlassBorder)
            ) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = isSelected,
                        onClick = { onSeveritySelected(severity) },
                        colors = RadioButtonDefaults.colors(selectedColor = color)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(severity.name, color = if (isSelected) color else TextPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            text = when(severity) {
                                Severity.LOW -> "Surface level issues, no immediate risk."
                                Severity.MEDIUM -> "Structural wear starting to show."
                                Severity.HIGH -> "High risk of vehicle damage."
                                Severity.CRITICAL -> "Dangerous condition. Emergency repair needed."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PhotoStep(photoPath: String?, onPhotoCaptured: (String?) -> Unit) {
    val context = LocalContext.current
    val imageCapture = remember { ImageCapture.Builder().build() }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Column {
        Text("VISUAL EVIDENCE", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth().height(420.dp),
            shape = RoundedCornerShape(28.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
        ) {
            Box {
                if (photoPath == null) {
                    CameraPreview(modifier = Modifier.fillMaxSize(), imageCapture = imageCapture)
                    
                    // AI Scanning Overlay
                    Box(modifier = Modifier.fillMaxSize()) {
                        val infiniteTransition = rememberInfiniteTransition(label = "scan")
                        val scanY by infiniteTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
                            label = "line"
                        )
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.005f)
                                .align(Alignment.TopCenter)
                                .offset(y = 420.dp * scanY)
                                .background(Brush.horizontalGradient(listOf(Color.Transparent, InsightCyan, Color.Transparent)))
                        )
                    }
                    
                    IconButton(
                        onClick = { 
                            captureImage(
                                imageCapture = imageCapture,
                                context = context,
                                executor = ContextCompat.getMainExecutor(context),
                                onImageCaptured = { uri -> onPhotoCaptured(uri.toString()) },
                                onError = { }
                            )
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 32.dp)
                            .size(80.dp)
                            .background(PrimaryEmerald, androidx.compose.foundation.shape.CircleShape)
                    ) {
                        Icon(Icons.Default.Camera, contentDescription = "Capture", tint = TextOnEmerald, modifier = Modifier.size(36.dp))
                    }
                } else {
                    RoadImage(model = photoPath.toUri(), modifier = Modifier.fillMaxSize())
                    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)))
                    
                    IconButton(
                        onClick = { onPhotoCaptured(null) },
                        modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, null, tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun DescriptionStep(description: String, onDescriptionChanged: (String) -> Unit) {
    Column {
        Text("AUDIT LOG NOTES", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = description,
            onValueChange = onDescriptionChanged,
            placeholder = { Text("Provide detailed engineering notes for AI validation...", color = TextSecondary) },
            modifier = Modifier.fillMaxWidth().height(250.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedBorderColor = PrimaryEmerald,
                unfocusedBorderColor = GlassBorder
            ),
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    imageCapture: ImageCapture
) {
    com.namma.raste.health.ui.components.CameraPreview(modifier = modifier, imageCapture = imageCapture)
}
