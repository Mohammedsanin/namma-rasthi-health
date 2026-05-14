package com.namma.raste.health.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.namma.raste.health.R
import com.namma.raste.health.domain.model.Road
import com.namma.raste.health.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun RoadHealthCard(
    road: Road, 
    onClick: () -> Unit,
    onMapClick: (() -> Unit)? = null,
    index: Int = 0
) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(road.id) {
        delay(index * 40L)
        isVisible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f, 
        animationSpec = tween(800, easing = EaseOutExpo),
        label = "alpha"
    )
    val translateY by animateFloatAsState(
        targetValue = if (isVisible) 0f else 40f, 
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "y"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(0, translateY.toInt()) }
            .alpha(alpha)
            .clip(RoundedCornerShape(32.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(32.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // High-End Image Container
                Box {
                    RoadImage(
                        model = if (road.photoPath != null) road.photoPath.toUri() else road.photoResId ?: R.drawable.road_hero,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(24.dp))
                    )
                    
                    // Floating Score Badge
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .blur(4.dp)
                    ) {
                        Text(
                            text = "${road.healthScore}%",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            color = if (road.healthScore < 50) AlertRed else PrimaryEmerald
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(20.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = road.name.uppercase(), 
                        style = MaterialTheme.typography.titleMedium.copy(
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = Color.White
                    )
                    
                    Text(
                        text = "${road.talukaName} SECTOR", 
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.4f),
                        letterSpacing = 2.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Contractor Info Badge (Data Transparency)
                    Surface(
                        color = Color.White.copy(alpha = 0.05f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.wrapContentSize()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Engineering, null, tint = SoftTeal, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "GOV-CONTRACTOR ID: #00${road.contractorId}", 
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = SoftTeal
                            )
                        }
                    }
                }
                
                Icon(
                    Icons.Default.ChevronRight, 
                    null, 
                    tint = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Modern Progress Indicator
            LinearProgressIndicator(
                progress = { road.healthScore / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = if (road.healthScore < 50) AlertRed else PrimaryEmerald,
                trackColor = Color.White.copy(alpha = 0.05f)
            )
        }
    }
}
