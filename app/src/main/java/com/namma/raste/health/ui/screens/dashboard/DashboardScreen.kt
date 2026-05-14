package com.namma.raste.health.ui.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.namma.raste.health.domain.model.Road
import com.namma.raste.health.ui.components.*
import com.namma.raste.health.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onRoadClick: (Int) -> Unit,
    onReportDamage: () -> Unit,
    onAdminClick: () -> Unit = {},
    onMapClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    // Infinite orbit for background mesh
    val infiniteTransition = rememberInfiniteTransition(label = "mesh")
    val orbitX by infiniteTransition.animateFloat(
        initialValue = -100f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse),
        label = "x"
    )
    val orbitY by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 50f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Reverse),
        label = "y"
    )

    // Optimized Gradients
    val glow1Brush = remember {
        Brush.radialGradient(listOf(PrimaryEmerald.withAlpha(0.12f), Color.Transparent))
    }
    val glow2Brush = remember {
        Brush.radialGradient(listOf(InsightCyan.withAlpha(0.08f), Color.Transparent))
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onReportDamage,
                containerColor = PrimaryEmerald,
                contentColor = Color.White,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .size(72.dp)
                    .border(1.dp, Color.White.withAlpha(0.2f), CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Audit", modifier = Modifier.size(32.dp))
            }
        },
        containerColor = Color.Black
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Ultra-Premium Living Mesh Background
            Box(modifier = Modifier.fillMaxSize().background(Color.Black))
            
            // Orbiting Glow 1 (Hardware Accelerated)
            Box(modifier = Modifier
                .offset(x = orbitX.dp, y = orbitY.dp)
                .size(600.dp)
                .align(Alignment.TopStart)
                .graphicsLayer(renderEffect = null) // Hint to keep in a separate layer
                .background(glow1Brush)
            )

            // Orbiting Glow 2 (Hardware Accelerated)
            Box(modifier = Modifier
                .offset(x = -orbitY.dp, y = -orbitX.dp)
                .size(500.dp)
                .align(Alignment.BottomEnd)
                .graphicsLayer(renderEffect = null)
                .background(glow2Brush)
            )
            
            // Subtle Grid Pattern
            Box(modifier = Modifier.fillMaxSize().alpha(0.03f)) {
                RoadImage(
                    model = com.namma.raste.health.R.drawable.animated_mesh_background,
                    modifier = Modifier.fillMaxSize()
                )
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(1500)) + slideInVertically(tween(1200, easing = EaseOutExpo)) { it / 8 }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    Spacer(modifier = Modifier.height(40.dp)) // Extra space for the status pill
                    PremiumTopBar(onAdminClick)

                    // Unified Intelligence Header (Neural Core)
                    AssetIntelligenceHeader(uiState)

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "NETWORK FEED",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp, fontWeight = FontWeight.Bold),
                        color = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(1),
                        contentPadding = PaddingValues(20.dp, 16.dp, 20.dp, 140.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(
                            count = uiState.roads.size,
                            key = { index -> uiState.roads[index].id }
                        ) { index ->
                            RoadHealthCard(
                                road = uiState.roads[index], 
                                onClick = { onRoadClick(uiState.roads[index].id) },
                                onMapClick = onMapClick,
                                index = index
                            )
                        }
                    }
                }
            }

            // High-End Status Pill
            Box(modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp)) {
                if (uiState.isSyncing) {
                    StatusPill("NEURAL ENGINE ACTIVE", PrimaryEmerald)
                } else if (uiState.pendingSyncCount > 0) {
                    StatusPill("${uiState.pendingSyncCount} PACKETS LOCAL", WarningAmber)
                }
            }
        }
    }
}

@Composable
fun PremiumTopBar(onAdminClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "ASSET MONITOR",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1.5).sp,
                    fontSize = 32.sp
                ),
                color = Color.White
            )
            Text(
                "Real-time Infrastructure Intelligence",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.4f)
            )
        }
        
        IconButton(
            onClick = onAdminClick,
            modifier = Modifier
                .background(Color.White.withAlpha(0.05f), CircleShape)
                .border(1.dp, Color.White.withAlpha(0.1f), CircleShape)
        ) {
            Icon(Icons.Default.Tune, null, tint = Color.White)
        }
    }
}

@Composable
fun AssetIntelligenceHeader(uiState: DashboardUiState) {
    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(Color.White.withAlpha(0.03f))
            .border(1.dp, Color.White.withAlpha(0.05f), RoundedCornerShape(32.dp))
            .padding(24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HealthScoreRing(score = uiState.avgHealth, modifier = Modifier.size(90.dp))
            Spacer(modifier = Modifier.width(24.dp))
            Column {
                Text(
                    "NETWORK HEALTH",
                    style = MaterialTheme.typography.labelSmall,
                    color = PrimaryEmerald,
                    letterSpacing = 1.sp
                )
                Text(
                    "OPTIMAL",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                    color = Color.White
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = Color.White.withAlpha(0.05f))
        Spacer(modifier = Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            MetricPill("ACTIVE NODES", uiState.totalRoads.toString())
            MetricPill("ANOMALIES", uiState.openReports.toString())
        }
    }
}

@Composable
fun MetricPill(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.withAlpha(0.3f))
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
    }
}

@Composable
fun StatusPill(text: String, color: Color) {
    Surface(
        color = color.withAlpha(0.1f),
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.withAlpha(0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(6.dp).background(color, CircleShape))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
    }
}

// Extension to handle alpha correctly on Colors
fun Color.withAlpha(alpha: Float): Color = this.copy(alpha = alpha)
