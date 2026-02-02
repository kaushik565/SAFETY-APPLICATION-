package com.example.safetyreport.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.safetyreport.ui.theme.Elevation
import com.example.safetyreport.ui.theme.Spacing

/**
 * Skeleton loading components for better UX
 * Replaces circular progress indicators
 */

@Composable
fun ShimmerEffect(
    modifier: Modifier = Modifier,
    shimmerColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )

    Box(
        modifier = modifier
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        shimmerColor.copy(alpha = 0.3f),
                        shimmerColor.copy(alpha = 0.5f),
                        shimmerColor.copy(alpha = 0.3f)
                    ),
                    start = Offset(shimmerOffset - 200f, shimmerOffset - 200f),
                    end = Offset(shimmerOffset, shimmerOffset)
                )
            )
    )
}

/**
 * Skeleton for stat cards
 */
@Composable
fun StatCardSkeleton(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Small)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Small)
        ) {
            // Icon placeholder
            ShimmerEffect(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            
            Spacer(modifier = Modifier.height(Spacing.Medium))
            
            // Value placeholder
            ShimmerEffect(
                modifier = Modifier
                    .width(60.dp)
                    .height(32.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            
            Spacer(modifier = Modifier.height(Spacing.Small))
            
            // Label placeholder
            ShimmerEffect(
                modifier = Modifier
                    .width(80.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

/**
 * Skeleton for risk cards
 */
@Composable
fun RiskCardSkeleton(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.width(150.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Small)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // Count placeholder
                ShimmerEffect(
                    modifier = Modifier
                        .width(50.dp)
                        .height(40.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                
                Spacer(modifier = Modifier.height(Spacing.Small))
                
                // Label placeholder
                ShimmerEffect(
                    modifier = Modifier
                        .width(60.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
            
            // Icon placeholder
            ShimmerEffect(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
        }
    }
}

/**
 * Skeleton for report list items
 */
@Composable
fun ReportItemSkeleton(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Small)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Risk indicator placeholder
                ShimmerEffect(
                    modifier = Modifier
                        .width(60.dp)
                        .height(24.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                
                // Date placeholder
                ShimmerEffect(
                    modifier = Modifier
                        .width(80.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
            
            // Title placeholder
            ShimmerEffect(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(20.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            
            // Description placeholder
            ShimmerEffect(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
            
            // Location placeholder
            ShimmerEffect(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

/**
 * Dashboard loading skeleton
 */
@Composable
fun DashboardLoadingSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large)
    ) {
        // Stats section
        Text(
            text = "Overview",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = Spacing.Medium)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            StatCardSkeleton(modifier = Modifier.weight(1f))
            StatCardSkeleton(modifier = Modifier.weight(1f))
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            StatCardSkeleton(modifier = Modifier.weight(0.48f))
        }
        
        Spacer(modifier = Modifier.height(Spacing.Large))
        
        // Risk cards section
        Text(
            text = "Risk Analysis",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = Spacing.Small)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            RiskCardSkeleton()
            RiskCardSkeleton()
        }
        
        Spacer(modifier = Modifier.height(Spacing.Large))
        
        // Recent reports section
        Text(
            text = "Recent Reports",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(vertical = Spacing.Small)
        )
        
        repeat(3) {
            ReportItemSkeleton()
            Spacer(modifier = Modifier.height(Spacing.Small))
        }
    }
}

/**
 * Image loading skeleton
 */
@Composable
fun ImageSkeleton(modifier: Modifier = Modifier) {
    ShimmerEffect(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(8.dp))
    )
}
