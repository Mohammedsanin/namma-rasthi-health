package com.namma.raste.health.ui.screens.detail

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.namma.raste.health.R
import com.namma.raste.health.domain.model.*
import com.namma.raste.health.ui.components.*
import com.namma.raste.health.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadDetailScreen(
    viewModel: RoadDetailViewModel = hiltViewModel(),
    onBack: () -> Unit,
    onReportDamage: (Int) -> Unit,
    onContractorClick: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ENGINEERING REPORT", style = MaterialTheme.typography.labelLarge, letterSpacing = 2.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryEmerald)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepSlate, titleContentColor = TextPrimary)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onReportDamage(uiState.road?.id ?: 1) },
                containerColor = AlertRed,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("LOG ANOMALY", fontWeight = FontWeight.Bold) }
            )
        },
        containerColor = DeepSlate
    ) { padding ->
        uiState.road?.let { road ->
            Column(modifier = Modifier.padding(padding).fillMaxSize()) {
                Box(modifier = Modifier.height(300.dp)) {
                    RoadImage(
                        model = if (road.photoPath != null) road.photoPath.toUri() else road.photoResId ?: R.drawable.road_hero,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, DeepSlate))))
                    
                    // Floating Badge
                    Surface(
                        color = Color.Black.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.align(Alignment.BottomStart).padding(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).background(PrimaryEmerald, androidx.compose.foundation.shape.CircleShape))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ACTIVE MONITORING", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    }
                }

                RoadDetailContent(road, uiState, onContractorClick)
            }
        } ?: Column(modifier = Modifier.padding(padding).padding(20.dp).fillMaxSize()) {
            SkeletonShimmer(modifier = Modifier.fillMaxWidth().height(250.dp), shape = RoundedCornerShape(32.dp))
            Spacer(modifier = Modifier.height(24.dp))
            SkeletonShimmer(modifier = Modifier.fillMaxWidth().height(80.dp))
            Spacer(modifier = Modifier.height(16.dp))
            SkeletonShimmer(modifier = Modifier.fillMaxWidth().height(200.dp))
        }
    }
}

@Composable
fun RoadDetailContent(road: Road, uiState: RoadDetailUiState, onContractorClick: (Int) -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("TELEMETRY", "ANOMALIES", "LOGS")

    Column {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = DeepSlate,
            contentColor = PrimaryEmerald,
            divider = {},
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = PrimaryEmerald,
                    height = 3.dp
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.sp) }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> InfoTab(road, uiState, onContractorClick)
                1 -> ReportsTab(uiState.reports)
                2 -> HistoryTab(uiState.logs)
            }
        }
    }
}

@Composable
fun InfoTab(road: Road, uiState: RoadDetailUiState, onContractorClick: (Int) -> Unit) {
    Column(modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HealthScoreRing(score = road.healthScore)
            Spacer(modifier = Modifier.width(24.dp))
            Column {
                Text(text = road.name, style = MaterialTheme.typography.headlineSmall, color = TextPrimary, fontWeight = FontWeight.ExtraBold)
                Text(text = "ID: ${road.talukaName.uppercase()}-${100 + road.id}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Predictive Analytics Card
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, null, tint = InsightCyan)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("AI MAINTENANCE PREDICTION", style = MaterialTheme.typography.labelSmall, color = InsightCyan)
                    Text(
                        "Resurfacing required in approx. 8 months based on current deterioration curve.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "GOVERNANCE & TRANSPARENCY", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Spacer(modifier = Modifier.height(12.dp))
        
        uiState.contractor?.let { contractor ->
            Surface(
                onClick = { onContractorClick(contractor.id) },
                color = GlassSurface,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Engineering, null, tint = PrimaryEmerald)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(contractor.companyName, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text("Active Warranty | Grade A+", color = SoftTeal, style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ChevronRight, null, tint = TextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        ParameterGrid(road)
    }
}

@Composable
fun ParameterGrid(road: Road) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ParameterRow("Warranty Milestone", road.warrantyEndDate, SoftTeal)
        ParameterRow("Total Length", "${road.lengthKm} KM", TextPrimary)
        ParameterRow("Commission Year", "${road.constructionYear}", TextSecondary)
        ParameterRow("District Sector", road.districtName, TextPrimary)
    }
}

@Composable
fun ParameterRow(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ReportsTab(reports: List<DamageReport>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(reports) { report ->
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val severityColor = when(report.severity) {
                        Severity.CRITICAL -> AlertRed
                        Severity.HIGH -> Color.Magenta
                        Severity.MEDIUM -> WarningAmber
                        else -> SoftTeal
                    }
                    Box(modifier = Modifier.size(4.dp, 40.dp).background(severityColor, RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(report.damageType.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(report.timestamp.take(10), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        color = severityColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            report.severity.name, 
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = severityColor,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                if (!report.photoPath.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    RoadImage(
                        model = report.photoPath.toUri(),
                        modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp))
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(report.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                
                if (!report.address.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(report.address, style = MaterialTheme.typography.labelSmall, color = PrimaryEmerald, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun HistoryTab(logs: List<MaintenanceLog>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        items(logs) { log ->
            Row {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(12.dp).background(PrimaryEmerald, androidx.compose.foundation.shape.CircleShape))
                    Box(modifier = Modifier.width(2.dp).height(80.dp).background(GlassBorder))
                }
                Spacer(modifier = Modifier.width(20.dp))
                Column {
                    Text(log.workType, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text("${log.startDate} - ${log.endDate}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("COST: ₹${log.costLakh} L", color = SoftTeal, fontWeight = FontWeight.ExtraBold)
                    Text(log.notes, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }
}
