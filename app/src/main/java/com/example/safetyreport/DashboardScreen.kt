package com.example.safetyreport

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.activity.compose.BackHandler
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.example.safetyreport.ImageCompressor
import com.example.safetyreport.ui.theme.RiskHighColor
import com.example.safetyreport.ui.theme.RiskMediumColor
import com.example.safetyreport.ui.theme.RiskLowColor
import com.example.safetyreport.ui.theme.SafetyGreen
import com.example.safetyreport.ui.theme.Elevation
import com.example.safetyreport.ui.theme.Spacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import java.util.Calendar

// Global cache to persist dashboard data across tab switches
object DashboardDataCache {
    var cachedReports: List<SafetyReport> = emptyList()
    var lastRefreshTime: Long = 0L
    var isInitialLoad: Boolean = true
}

// Splash screen data loading state
object AppLoadingCache {
    var isDataLoaded: Boolean = false
    var isLoading: Boolean = false
}

// Track viewed reports to show "new" badge with persistence
object ViewedReportsCache {
    private var context: android.content.Context? = null
    private var viewedReportIds = mutableSetOf<String>()
    private const val PREF_NAME = "viewed_reports"
    private const val KEY_VIEWED_IDS = "viewed_ids"
    
    fun init(ctx: android.content.Context) {
        context = ctx
        loadFromPreferences()
    }
    
    private fun loadFromPreferences() {
        context?.let { ctx ->
            val prefs = ctx.getSharedPreferences(PREF_NAME, android.content.Context.MODE_PRIVATE)
            val savedIds = prefs.getStringSet(KEY_VIEWED_IDS, emptySet()) ?: emptySet()
            viewedReportIds = savedIds.toMutableSet()
        }
    }
    
    private fun saveToPreferences() {
        context?.let { ctx ->
            val prefs = ctx.getSharedPreferences(PREF_NAME, android.content.Context.MODE_PRIVATE)
            prefs.edit().putStringSet(KEY_VIEWED_IDS, viewedReportIds).apply()
        }
    }
    
    fun markAsViewed(reportId: String) {
        viewedReportIds.add(reportId)
        saveToPreferences()
    }
    
    fun isViewed(reportId: String): Boolean {
        return viewedReportIds.contains(reportId)
    }
    
    fun clearAll() {
        viewedReportIds.clear()
        saveToPreferences()
    }
}

@Composable
fun SplashScreen(
    authViewModel: AuthViewModel,
    onLoadingComplete: () -> Unit
) {
    var loadingProgress by remember { mutableStateOf(0f) }
    var loadingText by remember { mutableStateOf("Initializing...") }
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                AppLoadingCache.isLoading = true
                
                // Step 1: Load Dashboard Data
                loadingText = "Loading reports..."
                loadingProgress = 0.3f
                delay(500)
                
                val dashboardResult = GoogleSheetsManager.fetchReportsFromSheet()
                DashboardDataCache.cachedReports = dashboardResult.getOrNull() ?: emptyList()
                DashboardDataCache.lastRefreshTime = System.currentTimeMillis()
                DashboardDataCache.isInitialLoad = false
                
                // Step 2: Load Profile Data (if user is available)
                loadingText = "Loading profile..."
                loadingProgress = 0.6f
                delay(300)
                
                // Load all reports for profile stats
                val profileResult = GoogleSheetsManager.fetchReportsFromSheet()
                ProfileDataCache.cachedUserReports = profileResult.getOrNull() ?: emptyList()
                ProfileDataCache.isInitialLoad = false
                
                // Step 3: Complete
                loadingText = "Ready!"
                loadingProgress = 1f
                delay(500)
                
                AppLoadingCache.isDataLoaded = true
                AppLoadingCache.isLoading = false
                onLoadingComplete()
                
            } catch (e: Exception) {
                AppLoadingCache.isLoading = false
                AppLoadingCache.isDataLoaded = true
                onLoadingComplete()
            }
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
    ) {
        // Main Content - Centered
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            // User Greeting
            val userName = (authViewModel.userProfile["displayName"] as? String) 
                ?: authViewModel.currentUser?.displayName 
                ?: "User"
            
            Text(
                text = "Hello, $userName",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // App Logo / Icon
            Image(
                painter = painterResource(id = R.mipmap.ic_launcher),
                contentDescription = "App Logo",
                modifier = Modifier.size(120.dp),
                contentScale = ContentScale.Fit
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // App Title
            Text(
                text = "Safety Report",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Spacer(modifier = Modifier.height(48.dp))
            
            // Loading Bar
            LinearProgressIndicator(
                progress = { loadingProgress },
                modifier = Modifier
                    .width(200.dp)
                    .height(6.dp),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = Color.White.copy(alpha = 0.3f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Loading Text
            Text(
                text = loadingText,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Loading Animation
            CircularProgressIndicator(
                modifier = Modifier.size(32.dp),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f)
            )
        }
        
        // Footer - Bottom
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Design & Developed By NKora",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Version 1.0.0",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "© 2026 Safety Report App",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

// Simple navigation interface for Dashboard navigation
interface SimpleNavController {
    fun navigate(route: String)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    @Suppress("UNUSED_PARAMETER") authViewModel: AuthViewModel,
    navController: SimpleNavController? = null,
    modifier: Modifier = Modifier,
    onToggleNav: (Boolean) -> Unit = {}
) {
    var reports by remember { mutableStateOf(DashboardDataCache.cachedReports) }
    var isLoading by remember { mutableStateOf(DashboardDataCache.isInitialLoad) }
    var isBackgroundRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showAllReports by remember { mutableStateOf(false) }
    var selectedReport by remember { mutableStateOf<SafetyReport?>(null) }
    var refreshTrigger by remember { mutableStateOf(0) }
    var recentReportsFilter by remember { mutableStateOf("All") } // Filter for recent reports
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val stats = remember(reports) { calculateDashboardStats(reports) }
    
    // Collect notifications from NotificationManager
    val notifications by com.example.safetyreport.utils.NotificationManager.notifications.collectAsState()
    val unreadCount by com.example.safetyreport.utils.NotificationManager.unreadCount.collectAsState()

    fun loadReports(isBackgroundRefresh: Boolean = false) {
        // Only show loading indicator on initial load, not on background refresh
        if (!isBackgroundRefresh) {
            isLoading = true
        } else {
            isBackgroundRefreshing = true
        }
        
        errorMessage = null
        scope.launch {
            // Check network first
            if (!NetworkUtils.isNetworkAvailable(context)) {
                errorMessage = "No internet connection"
                isLoading = false
                isBackgroundRefreshing = false
                return@launch
            }
            
            // Fetch reports from Google Sheets instead of Firestore
            val result = GoogleSheetsManager.fetchReportsFromSheet()
            val newReports = result.getOrNull() ?: emptyList()
            
            // Update reports only if we got valid data
            if (newReports.isNotEmpty() || result.isSuccess) {
                reports = newReports
                
                // Cache the reports
                DashboardDataCache.cachedReports = newReports
                DashboardDataCache.lastRefreshTime = System.currentTimeMillis()
                DashboardDataCache.isInitialLoad = false
            }
            
            if (result.isFailure && !isBackgroundRefresh) {
                errorMessage = "Failed to load reports. Please check your connection."
            }
            
            isLoading = false
            isBackgroundRefreshing = false
        }
    }

    // Load data on first composition only
    LaunchedEffect(Unit) {
        if (DashboardDataCache.isInitialLoad) {
            loadReports()
        } else {
            // Use cached data on subsequent compositions
            reports = DashboardDataCache.cachedReports
        }
    }

    LaunchedEffect(refreshTrigger) {
        if (refreshTrigger > 0) { // Only load on manual refresh
            loadReports(isBackgroundRefresh = true) // Manual refresh as background
        }
    }

    // Hide bottom navigation while in full list view or detailed view
    LaunchedEffect(showAllReports, selectedReport) {
        onToggleNav(!showAllReports && selectedReport == null)
    }

    // Poll Sheets periodically to keep dashboard updated (every 15 minutes for battery efficiency)
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(900_000) // 15 minutes
            // Check if 15 minutes have passed since last refresh
            if (System.currentTimeMillis() - DashboardDataCache.lastRefreshTime >= 900_000) {
                loadReports(isBackgroundRefresh = true) // Auto-refresh as background
            }
        }
    }

    // Show detailed report view
    if (selectedReport != null) {
        DetailedReportView(
            report = selectedReport!!,
            onBack = { wasModified ->
                selectedReport = null
                // Only refresh if the report was modified (e.g., closed)
                if (wasModified) {
                    refreshTrigger++
                }
            }
        )
        return
    }

    // Show all reports view
    if (showAllReports) {
        AllReportsView(
            reports = reports,
            onBack = { showAllReports = false },
            onReportClick = { selectedReport = it }
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        // Modern Header with Gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Safety Dashboard",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4CAF50))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Live Sync",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                    
                    // Notification Bell
                    com.example.safetyreport.ui.components.NotificationBell(
                        notifications = notifications,
                        unreadCount = unreadCount,
                        onNotificationClick = { notification ->
                            com.example.safetyreport.utils.NotificationManager.markAsRead(notification.id)
                        },
                        onMarkAllAsRead = {
                            com.example.safetyreport.utils.NotificationManager.markAllAsRead()
                        },
                        onClearAll = {
                            com.example.safetyreport.utils.NotificationManager.clearAllNotifications()
                        }
                    )
                }
            }
        }

        // Statistics Section with Pull-to-Refresh
        PullToRefreshBox(
            isRefreshing = isLoading || isBackgroundRefreshing,
            onRefresh = { refreshTrigger++ },
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
            // Critical Alert Banner
            if (stats.hasHighRiskOpen || stats.openOver7Days > 0) {
                item {
                    val alertMessage = when {
                        stats.openOver7Days > 0 && stats.hasHighRiskOpen -> 
                            "🚨 CRITICAL: ${stats.openOver7Days} reports open >7 days + high-risk items"
                        stats.openOver7Days > 0 -> 
                            "⚠️ WARNING: ${stats.openOver7Days} reports open for more than 7 days"
                        stats.hasHighRiskOpen -> 
                            "🔴 ATTENTION: ${stats.highCount} high-risk reports need attention"
                        else -> null
                    }
                    
                    if (alertMessage != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (stats.openOver7Days > 0) 
                                    Color(0xFFFFEBEE) else Color(0xFFFFF3E0),
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = BorderStroke(2.dp, 
                                if (stats.openOver7Days > 0) Color(0xFFD32F2F) else Color(0xFFFF9800))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = "Alert",
                                    tint = if (stats.openOver7Days > 0) Color(0xFFD32F2F) else Color(0xFFFF9800),
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = alertMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (stats.openOver7Days > 0) Color(0xFFD32F2F) else Color(0xFFFF9800),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
            
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Overview",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        
                        Button(
                            onClick = {
                                navController?.navigate("analytics")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = "Analytics",
                                modifier = Modifier
                                    .size(18.dp)
                                    .padding(end = 6.dp)
                            )
                            Text(
                                text = "Analytics",
                                fontSize = 12.sp
                            )
                        }
                    }
                    
                    // Status Overview Cards - Top Row (Open & Closed)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EnhancedStatCard(
                            title = "Open",
                            value = stats.openCount.toString(),
                            icon = Icons.Filled.Error,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                        EnhancedStatCard(
                            title = "Closed",
                            value = stats.closedCount.toString(),
                            icon = Icons.Filled.CheckCircle,
                            color = Color(0xFF4CAF50),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Bottom Row - Total Logged (Right Aligned)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        EnhancedStatCard(
                            title = "Total Logged",
                            value = stats.totalCount.toString(),
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(0.48f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "Risk Analysis",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    
                    // Risk Level Cards
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        item {
                            RiskCard(
                                level = "High",
                                count = stats.highCount,
                                color = RiskHighColor,
                                icon = Icons.Filled.Error
                            )
                        }
                        item {
                            RiskCard(
                                level = "Medium",
                                count = stats.mediumCount,
                                color = RiskMediumColor,
                                icon = Icons.Filled.Warning
                            )
                        }
                        item {
                            RiskCard(
                                level = "Low",
                                count = stats.lowCount,
                                color = RiskLowColor,
                                icon = Icons.Filled.CheckCircle
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Enhanced Metrics - New Cards
                    Text(
                        text = "Performance Metrics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricCard(
                            title = "Avg. Response",
                            value = "${stats.avgResponseDays}",
                            unit = "days",
                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                            color = Color(0xFF2196F3),
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            title = "This Month",
                            value = stats.thisMonthCount.toString(),
                            unit = "reports",
                            icon = Icons.Filled.Business,
                            color = Color(0xFF9C27B0),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetricCard(
                            title = "Overdue",
                            value = stats.overdueCount.toString(),
                            unit = ">7 days",
                            icon = Icons.Filled.Warning,
                            color = RiskHighColor,
                            modifier = Modifier.weight(1f)
                        )
                        MetricCard(
                            title = "Closure Rate",
                            value = "${stats.closureRate}",
                            unit = "%",
                            icon = Icons.Filled.CheckCircle,
                            color = Color(0xFF4CAF50),
                            trend = stats.closureRate - stats.previousMonthClosureRate,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "Finding Types",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    
                    // Visual chart for finding types
                    if (stats.findingTypeCounts.isNotEmpty()) {
                        val totalFindings = stats.findingTypeCounts.sumOf { it.second }
                        
                        stats.findingTypeCounts.take(5).forEach { (type, count) ->
                            val percentage = (count.toFloat() / totalFindings * 100).toInt()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = type.take(15),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.width(60.dp)
                                )
                                LinearProgressIndicator(
                                    progress = { percentage / 100f },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = RiskHighColor.copy(alpha = 0.6f + (percentage / 100f) * 0.4f),
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Text(
                                    text = "$count ($percentage%)",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.width(50.dp),
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "No findings recorded yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Reports",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Manual Refresh Button
                            IconButton(
                                onClick = { refreshTrigger++ },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Refresh",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            TextButton(
                                onClick = { showAllReports = true },
                                enabled = reports.isNotEmpty()
                            ) {
                                Text("View All")
                            }
                        }
                    }
                    
                    // Sync timestamp
                    if (DashboardDataCache.lastRefreshTime > 0) {
                        val lastSyncMs = System.currentTimeMillis() - DashboardDataCache.lastRefreshTime
                        val lastSyncText = when {
                            lastSyncMs < 60_000 -> "Just now"
                            lastSyncMs < 3_600_000 -> "${lastSyncMs / 60_000}m ago"
                            lastSyncMs < 86_400_000 -> "${lastSyncMs / 3_600_000}h ago"
                            else -> "${lastSyncMs / 86_400_000}d ago"
                        }
                        Text(
                            text = "Last sync: $lastSyncText",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    
                    // Filter Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(listOf("All", "Open", "Closed", "High Risk")) { filter ->
                            FilterChip(
                                selected = recentReportsFilter == filter,
                                onClick = { recentReportsFilter = filter },
                                label = { Text(filter) },
                                modifier = Modifier.height(32.dp)
                            )
                        }
                    }
                }
            }
            
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (errorMessage != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = errorMessage ?: "Error loading reports",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            androidx.compose.material3.Button(
                                onClick = { 
                                    isLoading = true
                                    errorMessage = null
                                    scope.launch {
                                        if (NetworkUtils.isNetworkAvailable(context)) {
                                            val result = GoogleSheetsManager.fetchReportsFromSheet()
                                            reports = result.getOrNull() ?: emptyList()
                                            if (result.isFailure) {
                                                errorMessage = "Failed to load reports"
                                            }
                                        } else {
                                            errorMessage = "No internet connection"
                                        }
                                        isLoading = false
                                    }
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
            } else if (reports.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No reports yet",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Create your first safety report",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            } else {
                // Filter reports based on selected filter
                val filteredReports = when (recentReportsFilter) {
                    "Open" -> reports.filter { it.status.equals("Open", ignoreCase = true) }
                    "Closed" -> reports.filter { it.status.equals("Closed", ignoreCase = true) }
                    "High Risk" -> reports.filter { it.riskCategory.equals("High", ignoreCase = true) }
                    else -> reports // "All"
                }
                
                // Show last 6 reports (both open and recently closed)
                items(filteredReports.sortedByDescending { it.createdAt }.take(6)) { report ->
                    EnhancedReportCard(
                        reportId = report.id,
                        title = report.findingType,
                        severity = report.riskCategory,
                        date = ReportManager.formatDate(report.createdAt),
                        location = report.siteLocation,
                        status = report.status,
                        reporter = report.reporterName,
                        createdAtTime = report.createdAt,
                        onClick = { selectedReport = report }
                    )
                }
            }
            
            // Intelligence/Insight Cards - Shown at bottom
            item {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Text(
                    text = "Insights",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(16.dp)
                )
            }
            
            // Insight 1: Closure Achievement
            if (stats.closureRate > 0) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF0F4FF)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Team Performing Well!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${stats.closureRate}% of this month's reports have been closed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (stats.closureRate > stats.previousMonthClosureRate) {
                                    Text(
                                        text = "↑ ${stats.closureRate - stats.previousMonthClosureRate}% improvement from last month",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF4CAF50),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Insight 2: Top Reporter
            if (stats.topReporter != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF3E5F5)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = Color(0xFF9C27B0),
                                modifier = Modifier.size(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Most Active Reporter 🌟",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${stats.topReporter.first} reported ${stats.topReporter.second} issues",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            
            // Insight 3: Hotspot Alert
            if (stats.hotspotLocation != null && stats.hotspotLocation.second > 2) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF3E0)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = Color(0xFFFF9800),
                                modifier = Modifier.size(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Location Hotspot Detected ⚠️",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${stats.hotspotLocation.second} issues reported in ${stats.hotspotLocation.first}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Check for common cause",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFF9800),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
            
            // Insight 4: Average Response Time
            if (stats.avgResponseDays > 0 && stats.closedCount > 0) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE3F2FD)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Business,
                                contentDescription = null,
                                tint = Color(0xFF2196F3),
                                modifier = Modifier.size(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Average Closure Time ⏱️",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Reports are being closed in ${stats.avgResponseDays} days on average",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
        }
    }
}

data class DashboardStats(
    val openCount: Int,
    val closedCount: Int,
    val totalCount: Int,
    val lowCount: Int,
    val mediumCount: Int,
    val highCount: Int,
    val findingTypeCounts: List<Pair<String, Int>>,
    val thisMonthCount: Int = 0,
    val overdueCount: Int = 0,
    val closureRate: Int = 0,
    val avgResponseDays: Int = 0,
    val topReporter: Pair<String, Int>? = null,
    val hotspotLocation: Pair<String, Int>? = null,
    val lastMonthClosed: Int = 0,
    val openOver7Days: Int = 0,
    val hasHighRiskOpen: Boolean = false,
    val previousMonthClosureRate: Int = 0
)

data class StatDisplay(val title: String, val value: Int)

private fun calculateDashboardStats(reports: List<SafetyReport>): DashboardStats {
    val open = reports.count { it.status.equals("Open", ignoreCase = true) }
    val closed = reports.count { it.status.equals("Closed", ignoreCase = true) }
    
    // Only calculate risk levels and finding types for OPEN reports
    val openReports = reports.filter { it.status.equals("Open", ignoreCase = true) }
    val low = openReports.count { it.riskCategory.equals("Low", ignoreCase = true) }
    val medium = openReports.count { it.riskCategory.equals("Medium", ignoreCase = true) }
    val high = openReports.count { it.riskCategory.equals("High", ignoreCase = true) }

    val findingCounts = openReports
        .groupingBy { it.findingType.ifBlank { "Unspecified" } }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .map { it.key to it.value }
    
    // New metrics for enhanced dashboard
    val now = System.currentTimeMillis()
    val thisMonthStart = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }.timeInMillis
    val lastMonthStart = Calendar.getInstance().apply {
        add(Calendar.MONTH, -1)
        set(Calendar.DAY_OF_MONTH, 1)
    }.timeInMillis
    val lastMonthEnd = thisMonthStart
    
    val thisMonthReports = reports.filter { it.createdAt >= thisMonthStart }
    val thisMonthClosed = thisMonthReports.count { it.status.equals("Closed", ignoreCase = true) }
    val lastMonthReports = reports.filter { it.createdAt in lastMonthStart..<lastMonthEnd }
    val lastMonthClosed = lastMonthReports.count { it.status.equals("Closed", ignoreCase = true) }
    
    val closureRate = if (thisMonthReports.isNotEmpty()) {
        (thisMonthClosed.toFloat() / thisMonthReports.size * 100).toInt()
    } else 0
    
    val previousMonthClosureRate = if (lastMonthReports.isNotEmpty()) {
        (lastMonthClosed.toFloat() / lastMonthReports.size * 100).toInt()
    } else 0
    
    val sevenDaysAgo = now - (7L * 24 * 60 * 60 * 1000)
    val openOver7Days = openReports.count { it.createdAt < sevenDaysAgo }
    
    val avgResponseDays = if (reports.isNotEmpty()) {
        val avgTime = reports.filter { it.status.equals("Closed", ignoreCase = true) }
            .map { now - it.createdAt }
            .average() / (1000 * 60 * 60 * 24)
        avgTime.toInt()
    } else 0
    
    val topReporter = reports.groupingBy { it.reporterName.ifBlank { "Unknown" } }
        .eachCount()
        .maxByOrNull { it.value }
        ?.let { it.key to it.value }
    
    val hotspotLocation = reports.groupingBy { it.siteLocation.ifBlank { "Unknown" } }
        .eachCount()
        .maxByOrNull { it.value }
        ?.let { it.key to it.value }

    return DashboardStats(
        openCount = open,
        closedCount = closed,
        totalCount = reports.size,
        lowCount = low,
        mediumCount = medium,
        highCount = high,
        findingTypeCounts = findingCounts,
        thisMonthCount = thisMonthReports.size,
        overdueCount = openOver7Days,
        closureRate = closureRate,
        avgResponseDays = avgResponseDays,
        topReporter = topReporter,
        hotspotLocation = hotspotLocation,
        lastMonthClosed = lastMonthClosed,
        openOver7Days = openOver7Days,
        hasHighRiskOpen = high > 0,
        previousMonthClosureRate = previousMonthClosureRate
    )
}

@Composable
fun StatsRow(stats: List<StatDisplay>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        stats.forEach { stat ->
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stat.value.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stat.title,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun FindingTypeList(counts: List<Pair<String, Int>>, modifier: Modifier = Modifier) {
    if (counts.isEmpty()) {
        Text(
            text = "No findings yet",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(vertical = 8.dp)
        )
        return
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        counts.take(6).forEach { (type, count) ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 1.dp,
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = type,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    unit: String = "",
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    trend: Int = 0,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(110.dp)
            .border(
                width = 2.dp,
                color = color.copy(alpha = 0.3f),
                shape = MaterialTheme.shapes.medium
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = color,
                        fontSize = 24.sp
                    )
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 8.sp
                    )
                }
                
                // Trend indicator
                if (trend != 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (trend > 0) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            tint = if (trend > 0) Color(0xFF4CAF50) else Color(0xFFFF9800),
                            modifier = Modifier
                                .size(12.dp)
                                .rotate(if (trend < 0) 180f else 0f)
                        )
                        Text(
                            text = "${if (trend > 0) "+" else ""}$trend%",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (trend > 0) Color(0xFF4CAF50) else Color(0xFFFF9800),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color.copy(alpha = 0.5f),
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

@Composable
fun EnhancedStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(110.dp)
            .border(
                width = 2.dp,
                color = color.copy(alpha = 0.3f),
                shape = MaterialTheme.shapes.medium
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    fontSize = 32.sp,
                    maxLines = 1
                )
            }
            
            Surface(
                modifier = Modifier
                    .size(50.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp),
                color = color.copy(alpha = 0.15f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RiskCard(
    level: String, 
    count: Int, 
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector = Icons.Filled.Warning
) {
    Card(
        modifier = Modifier
            .width(150.dp)
            .border(
                width = 1.5.dp,
                color = color.copy(alpha = 0.4f),
                shape = MaterialTheme.shapes.medium
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Small)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = color,
                        fontSize = 32.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = level,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = icon,
                    contentDescription = "$level risk icon",
                    tint = color,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
fun EnhancedFindingTypeList(counts: List<Pair<String, Int>>, modifier: Modifier = Modifier) {
    if (counts.isEmpty()) {
        Card(
            modifier = modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                text = "No findings recorded yet",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
                textAlign = TextAlign.Center
            )
        }
        return
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        counts.take(6).forEach { (type, count) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = type,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedReportCard(
    reportId: String,
    title: String,
    severity: String,
    date: String,
    location: String,
    status: String,
    reporter: String,
    createdAtTime: Long = 0,
    onClick: () -> Unit = {}
) {
    val severityColor = when (severity.uppercase()) {
        "HIGH" -> MaterialTheme.colorScheme.error
        "MEDIUM" -> Color(0xFFFF9800)
        else -> Color(0xFF4CAF50)
    }
    
    val isNew = !ViewedReportsCache.isViewed(reportId)
    
    // Calculate days open
    val daysOpen = if (createdAtTime > 0) {
        val currentTime = System.currentTimeMillis()
        val diffInMillis = currentTime - createdAtTime
        val diffInDays = diffInMillis / (1000 * 60 * 60 * 24)
        diffInDays.toInt()
    } else {
        0
    }
    
    val daysOpenText = when {
        daysOpen == 0 -> "Today"
        daysOpen == 1 -> "1 day ago"
        else -> "$daysOpen days ago"
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .animateContentSize(),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 4.dp
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // NEW badge at top left corner
            if (isNew) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "NEW",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 8.sp
                    )
                }
            }
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title.ifBlank { "Untitled Finding" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = severityColor.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = severity,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = severityColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = date,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (status.equals("Closed", ignoreCase = true)) 
                            "Closed since: $daysOpenText" 
                        else 
                            "Open since: $daysOpenText",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (status.equals("Open", ignoreCase = true)) 
                                    Color(0xFF4CAF50)  // Green for Open
                                else 
                                    Color(0xFF9E9E9E)  // Grey for Closed
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = status,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportCardNew(
    title: String,
    severity: String,
    date: String,
    location: String,
    status: String,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Badge(
                    containerColor = when (severity) {
                        "High" -> MaterialTheme.colorScheme.error
                        "Medium" -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.tertiary
                    }
                ) {
                    Text(severity)
                }
            }
            Text(
                text = "Location: $location",
                style = MaterialTheme.typography.bodySmall
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Date: $date",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Status: $status",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportCard(title: String, severity: String, date: String, reporter: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Badge {
                    Text(severity)
                }
            }
            Text(
                text = "Reporter: $reporter",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Date: $date",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllReportsView(
    reports: List<SafetyReport>,
    onBack: () -> Unit,
    onReportClick: (SafetyReport) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    var selectedSeverity by remember { mutableStateOf<String?>(null) }
    var sortBy by remember { mutableStateOf("newest") } // newest, oldest, severity, status
    var fromDate by remember { mutableStateOf<Long?>(null) }
    var toDate by remember { mutableStateOf<Long?>(null) }
    var showDateRangeFilter by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    
    // Collect notifications from NotificationManager
    val notifications by com.example.safetyreport.utils.NotificationManager.notifications.collectAsState()
    val unreadCount by com.example.safetyreport.utils.NotificationManager.unreadCount.collectAsState()
    
    // Handle back press
    BackHandler {
        onBack()
    }
    
    // Calculate count stats
    val openCount = reports.count { it.status.equals("Open", ignoreCase = true) }
    val closedCount = reports.count { it.status.equals("Closed", ignoreCase = true) }
    val highSevCount = reports.count { it.riskCategory == "High" }
    val mediumSevCount = reports.count { it.riskCategory == "Medium" }
    val lowSevCount = reports.count { it.riskCategory == "Low" }
    
    // Sort reports based on selection
    val sortedReports = remember(reports, sortBy) {
        when (sortBy) {
            "oldest" -> reports.sortedBy { it.createdAt }
            "severity" -> reports.sortedWith(compareBy {
                when (it.riskCategory) {
                    "High" -> 0
                    "Medium" -> 1
                    else -> 2
                }
            })
            "status" -> reports.sortedWith(compareBy { it.status })
            else -> reports.sortedByDescending { it.createdAt } // newest (default)
        }
    }
    
    // Filter reports based on search and filters
    val filteredReports = sortedReports.filter { report ->
        val matchesSearch = searchQuery.isEmpty() || 
            report.findingType.contains(searchQuery, ignoreCase = true) ||
            report.siteLocation.contains(searchQuery, ignoreCase = true) ||
            report.findingDescription.contains(searchQuery, ignoreCase = true)
        
        val matchesStatus = selectedStatus == null || report.status == selectedStatus
        val matchesSeverity = selectedSeverity == null || report.riskCategory == selectedSeverity
        
        val matchesDateRange = (fromDate == null || report.createdAt >= fromDate!!) &&
            (toDate == null || report.createdAt <= toDate!!)
        
        matchesSearch && matchesStatus && matchesSeverity && matchesDateRange
    }
    
    // Group reports by date
    val reportsByDate = remember(filteredReports) {
        filteredReports.groupBy { report ->
            val calendar = java.util.Calendar.getInstance().apply {
                timeInMillis = report.createdAt
            }
            val dateFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            dateFormat.format(calendar.time)
        }.toSortedMap(compareBy { it }).entries.toList().reversed().associate { it.key to it.value }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("All Reports") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    com.example.safetyreport.ui.components.NotificationBell(
                        notifications = notifications,
                        unreadCount = unreadCount,
                        onNotificationClick = { notification ->
                            com.example.safetyreport.utils.NotificationManager.markAsRead(notification.id)
                        },
                        onMarkAllAsRead = {
                            com.example.safetyreport.utils.NotificationManager.markAllAsRead()
                        },
                        onClearAll = {
                            com.example.safetyreport.utils.NotificationManager.clearAllNotifications()
                        }
                    )
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                placeholder = { Text("Search by type, location...") },
                leadingIcon = {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Search,
                        contentDescription = "Search"
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear"
                            )
                        }
                    }
                },
                singleLine = true
            )
            
            // Sort and Date Range Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sort Button with Dropdown
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { showSortMenu = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Sort,
                            contentDescription = "Sort",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            when (sortBy) {
                                "oldest" -> "Oldest"
                                "severity" -> "Severity"
                                "status" -> "Status"
                                else -> "Newest"
                            },
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    
                    // Dropdown Menu
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        DropdownMenuItem(text = { Text("Newest First") }, onClick = { sortBy = "newest"; showSortMenu = false })
                        DropdownMenuItem(text = { Text("Oldest First") }, onClick = { sortBy = "oldest"; showSortMenu = false })
                        DropdownMenuItem(text = { Text("By Severity") }, onClick = { sortBy = "severity"; showSortMenu = false })
                        DropdownMenuItem(text = { Text("By Status") }, onClick = { sortBy = "status"; showSortMenu = false })
                    }
                }
                
                // Date Range Filter Button
                OutlinedButton(
                    onClick = { showDateRangeFilter = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DateRange,
                        contentDescription = "Date Filter",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        if (fromDate != null || toDate != null) "Filtered" else "All Dates",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            
            // Filter Chips with Count Badges
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Status Filters with Counts
                    FilterChip(
                        selected = selectedStatus == "Open",
                        onClick = { selectedStatus = if (selectedStatus == "Open") null else "Open" },
                        label = { Text("Open ($openCount)") }
                    )
                    FilterChip(
                        selected = selectedStatus == "Closed",
                        onClick = { selectedStatus = if (selectedStatus == "Closed") null else "Closed" },
                        label = { Text("Closed ($closedCount)") }
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Severity Filters with Counts
                    FilterChip(
                        selected = selectedSeverity == "High",
                        onClick = { selectedSeverity = if (selectedSeverity == "High") null else "High" },
                        label = { Text("High ($highSevCount)") }
                    )
                    FilterChip(
                        selected = selectedSeverity == "Medium",
                        onClick = { selectedSeverity = if (selectedSeverity == "Medium") null else "Medium" },
                        label = { Text("Medium ($mediumSevCount)") }
                    )
                    FilterChip(
                        selected = selectedSeverity == "Low",
                        onClick = { selectedSeverity = if (selectedSeverity == "Low") null else "Low" },
                        label = { Text("Low ($lowSevCount)") }
                    )
                }
            }
            
            // Results count
            if (filteredReports.isNotEmpty()) {
                Text(
                    text = "${filteredReports.size} report${if (filteredReports.size != 1) "s" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            
            // Reports List with Date Dividers
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                if (filteredReports.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No reports found",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    reportsByDate.forEach { (dateKey, reportsForDate) ->
                        item {
                            DateDivider(dateString = dateKey)
                        }
                        items(reportsForDate) { report ->
                            ReportListItem(
                                report = report,
                                onClick = { onReportClick(report) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateDivider(dateString: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        HorizontalDivider(
            modifier = Modifier
                .weight(1f)
                .height(0.5.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )
        
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(
                text = formatDateForDivider(dateString),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                fontWeight = FontWeight.SemiBold
            )
        }
        
        HorizontalDivider(
            modifier = Modifier
                .weight(1f)
                .height(0.5.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}

private fun formatDateForDivider(dateString: String): String {
    return try {
        val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val outputFormat = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
        val date = inputFormat.parse(dateString) ?: return dateString
        
        // Check if date is today
        val todayCalendar = java.util.Calendar.getInstance().apply { 
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        
        val dateCalendar = java.util.Calendar.getInstance().apply { 
            time = date
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        
        when {
            todayCalendar.timeInMillis == dateCalendar.timeInMillis -> "Today"
            
            todayCalendar.timeInMillis - (24 * 60 * 60 * 1000) == dateCalendar.timeInMillis -> "Yesterday"
            
            else -> outputFormat.format(date)
        }
    } catch (e: Exception) {
        dateString
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportListItem(
    report: SafetyReport,
    onClick: () -> Unit
) {
    val isNew = !ViewedReportsCache.isViewed(report.id)
    var closureDetails by remember { mutableStateOf<GoogleSheetsManager.ClosureDetails?>(null) }
    
    LaunchedEffect(report.id, report.status) {
        if (report.status.equals("Closed", ignoreCase = true)) {
            val result = GoogleSheetsManager.getClosureDetails(report.id)
            if (result.isSuccess) {
                closureDetails = result.getOrNull()
            }
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        onClick = onClick
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // NEW badge at top left corner
            if (isNew) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "NEW",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Title and badges row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = report.findingType,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Severity Badge
                        Badge(
                            containerColor = when (report.riskCategory) {
                                "High" -> MaterialTheme.colorScheme.error
                                "Medium" -> androidx.compose.ui.graphics.Color(0xFFFFA726)
                                else -> androidx.compose.ui.graphics.Color(0xFF66BB6A)
                            }
                        ) {
                            Text(
                                text = report.riskCategory,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        
                        // Status Badge
                        Badge(
                            containerColor = when (report.status) {
                                "Open" -> MaterialTheme.colorScheme.primary
                                "Closed" -> androidx.compose.ui.graphics.Color(0xFF757575)
                                else -> MaterialTheme.colorScheme.secondary
                            }
                        ) {
                            Text(
                            text = report.status,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
            
            // Location
            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = report.siteLocation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Department
            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.Business,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = report.siteDepartment,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // Description
            if (report.findingDescription.isNotEmpty()) {
                Text(
                    text = report.findingDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 8.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            // Date and Status Duration
            val daysOpen = if (report.status.equals("Open", ignoreCase = true)) {
                val currentTime = System.currentTimeMillis()
                val diffInMillis = currentTime - report.createdAt
                val diffInDays = diffInMillis / (1000 * 60 * 60 * 24)
                diffInDays.toInt()
            } else {
                0
            }
            
            val statusText = when {
                report.status.equals("Open", ignoreCase = true) && daysOpen == 0 -> "Open since today"
                report.status.equals("Open", ignoreCase = true) && daysOpen == 1 -> "Open for 1 day"
                report.status.equals("Open", ignoreCase = true) -> "Open for $daysOpen days"
                report.status.equals("Closed", ignoreCase = true) && closureDetails != null -> "Closed on ${closureDetails!!.dateOfClosure}"
                report.status.equals("Closed", ignoreCase = true) -> "Closed"
                else -> ""
            }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = ReportManager.formatDate(report.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (statusText.isNotEmpty()) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Text(
                    text = "Tap to view details",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailedReportView(
    report: SafetyReport,
    onBack: (wasModified: Boolean) -> Unit
) {
    var isClosing by remember { mutableStateOf(false) }
    var isSharing by remember { mutableStateOf(false) }
    var evidenceBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var evidenceError by remember { mutableStateOf<String?>(null) }
    var evidenceLoading by remember { mutableStateOf(false) }
    var showTakeActionForm by remember { mutableStateOf(false) }
    var reportWasModified by remember { mutableStateOf(false) }
    var showFullscreenImage by remember { mutableStateOf(false) }
    var fullscreenImageType by remember { mutableStateOf<String?>(null) } // "evidence" or "closure"
    var closureBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var closureImageError by remember { mutableStateOf<String?>(null) }
    var expandedActionText by remember { mutableStateOf(false) }
    var expandedDescriptionText by remember { mutableStateOf(false) }
    val snackbarHostState = remember { androidx.compose.material3.SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    var closureDetails by remember { mutableStateOf<GoogleSheetsManager.ClosureDetails?>(null) }
    var isClosureDetailsLoading by remember { mutableStateOf(false) }
    var closureDetailsError by remember { mutableStateOf<String?>(null) }
    
    // Calculate if report is old (>7 days)
    val reportAge = System.currentTimeMillis() - report.createdAt
    val isReportOld = reportAge > (7 * 24 * 60 * 60 * 1000) // 7 days in milliseconds
    
    // Determine card background color based on status and age
    val cardBackgroundColor = when {
        report.status.equals("Closed", ignoreCase = true) -> androidx.compose.ui.graphics.Color(0xFFF0F0F0) // Grey
        report.status.equals("Open", ignoreCase = true) && isReportOld -> androidx.compose.ui.graphics.Color(0xFFFFEBEE) // Red
        report.status.equals("Open", ignoreCase = true) -> androidx.compose.ui.graphics.Color(0xFFE8F5E9) // Green
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    
    // Handle back press
    BackHandler {
        onBack(reportWasModified)
    }
    
    // Mark report as viewed when opened
    LaunchedEffect(report.id) {
        ViewedReportsCache.markAsViewed(report.id)
    }

    // Load evidence photo (Firebase/Drive/content) once on entry
    LaunchedEffect(report.id, report.photoUrl) {
        if (report.photoUrl.isNotBlank()) {
            evidenceLoading = true
            evidenceError = null
            android.util.Log.d("DetailedReport", "Starting to load evidence photo from URL: ${report.photoUrl}")
            evidenceBitmap = ShareReportManager.loadProofImage(context, report, null)
            if (evidenceBitmap == null) {
                evidenceError = "Unable to load evidence photo - URL: ${report.photoUrl}"
                android.util.Log.e("DetailedReport", "Failed to load bitmap, photoUrl was: ${report.photoUrl}")
            } else {
                android.util.Log.d("DetailedReport", "Successfully loaded evidence photo bitmap")
            }
            evidenceLoading = false
        }
    }

    // Load closure details if status is Closed
    LaunchedEffect(report.id, report.status) {
        if (report.status.equals("Closed", ignoreCase = true)) {
            isClosureDetailsLoading = true
            closureDetailsError = null
            val result = GoogleSheetsManager.getClosureDetails(report.id)
            if (result.isSuccess) {
                closureDetails = result.getOrNull()
                // Load closure image if available
                val cd = result.getOrNull()
                if (cd != null && cd.closureImageUri.isNotBlank()) {
                    try {
                        closureBitmap = ShareReportManager.loadProofImage(
                            context,
                            SafetyReport(
                                id = report.id,
                                photoUrl = cd.closureImageUri,
                                findingType = "",
                                riskCategory = "",
                                siteDepartment = "",
                                siteLocation = "",
                                agencyContractor = "",
                                responsibleDept = "",
                                findingDescription = "",
                                actionRecommended = "",
                                reporterName = "",
                                reporterEmail = "",
                                createdAt = 0L,
                                status = ""
                            ),
                            null
                        )
                    } catch (e: Exception) {
                        android.util.Log.e("DetailedReport", "Failed to load closure image", e)
                        closureImageError = "Failed to load closure image"
                    }
                }
            } else {
                closureDetailsError = result.exceptionOrNull()?.message ?: "Failed to load closure details"
            }
            isClosureDetailsLoading = false
        } else {
            closureDetails = null
            closureBitmap = null
        }
    }

    if (showTakeActionForm) {
        TakeActionFormDialog(
            report = report,
            onDismiss = { showTakeActionForm = false },
            onClose = { actionsTaken, remarks, closureImageUri ->
                showTakeActionForm = false
                isClosing = true
                scope.launch {
                    // Upload closure image to Drive if provided
                    var closurePhotoUrl = ""
                    if (!closureImageUri.isNullOrBlank()) {
                        closurePhotoUrl = withContext(Dispatchers.IO) {
                            try {
                                val uri = android.net.Uri.parse(closureImageUri)
                                val base64 = ImageCompressor.compressToBase64(context, uri).getOrElse {
                                    throw it
                                }
                                GoogleSheetsManager.uploadPhotoToDrive(
                                    base64,
                                    "closure_${report.id}_${System.currentTimeMillis()}.jpg"
                                ).getOrElse { "" }
                            } catch (e: Exception) {
                                android.util.Log.e("DetailedReport", "Failed to upload closure photo", e)
                                ""
                            }
                        }
                    }

                    // Close the report with details
                    // Use the signed-in user's name from FirebaseAuth with robust fallbacks
                    val currentUserName = try {
                        val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                        var name: String? = user?.displayName
                        // Try Firestore profile for full name
                        if ((name == null || name.isBlank()) && user != null) {
                            try {
                                val userDoc = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                    .collection("users")
                                    .document(user.uid)
                                    .get()
                                    .await()
                                name = userDoc.getString("displayName")
                            } catch (_: Exception) {}
                        }
                        val email = user?.email
                        val emailLocal = email?.substringBefore('@')
                        val uid = user?.uid
                        (name?.takeIf { it.isNotBlank() }
                            ?: emailLocal?.takeIf { it.isNotBlank() }
                            ?: email?.takeIf { it.isNotBlank() }
                            ?: uid?.takeIf { !it.isNullOrBlank() }
                            ?: report.reporterName).ifBlank { "Unknown" }
                    } catch (e: Exception) {
                        if (report.reporterName.isNotBlank()) report.reporterName else "Unknown"
                    }
                    val closureData = mapOf(
                        "actionsTaken" to actionsTaken,
                        "remarks" to remarks,
                        "closureImageUri" to closurePhotoUrl,
                        "dateOfClosure" to java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.getDefault()).format(java.util.Date()),
                        "personWhoClosed" to currentUserName
                    )

                    // Update report status in Google Sheets with closure details
                    val result = GoogleSheetsManager.closeReportWithDetails(report.id, closureData)

                    if (result.isSuccess) {
                        // Update status in Firestore as well
                        scope.launch {
                            try {
                                val firestoreResult = FirestoreManager.updateReportStatus(report.id, "Closed")
                                if (firestoreResult.isSuccess) {
                                    android.util.Log.d("DetailedReport", "Report status updated in Firestore to Closed")
                                } else {
                                    android.util.Log.e("DetailedReport", "Failed to update Firestore: ${firestoreResult.exceptionOrNull()?.message}")
                                }
                            } catch (e: Exception) {
                                android.util.Log.e("DetailedReport", "Exception updating Firestore status", e)
                            }
                        }
                        
                        // Add to in-app notification system
                        com.example.safetyreport.utils.NotificationManager.addNotification(
                            reportId = report.id,
                            type = com.example.safetyreport.data.model.NotificationType.REPORT_CLOSED,
                            title = "Report Closed: ${report.findingType}",
                            description = "Actions Taken: ${actionsTaken.take(50)}..."
                        )
                        
                        // Show system notification
                        NotificationManager.showReportNotification(
                            context,
                            "Report Closed",
                            "Report ${report.findingType} has been marked as closed",
                            report.id
                        )
                        snackbarHostState.showSnackbar("Report closed successfully")
                        isClosing = false
                        reportWasModified = true
                        onBack(true)
                    } else {
                        val errMsg = result.exceptionOrNull()?.message ?: "Unable to close report"
                        android.util.Log.e("DetailedReport", "Error closing report: $errMsg")
                        snackbarHostState.showSnackbar(errMsg)
                        isClosing = false
                    }
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report Details") },
                navigationIcon = {
                    IconButton(onClick = { onBack(reportWasModified) }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    // Share Icon Button
                    IconButton(
                        onClick = {
                            isSharing = true
                            scope.launch {
                                try {
                                    // Generate bitmap from report details
                                    // Try to include the user's proof photo if available
                                    val proofBitmap = ShareReportManager.loadProofImage(
                                        context = context,
                                        report = report,
                                        localPhotoUri = null
                                    )

                                    val bitmap = ShareReportManager.generateSimpleReportImage(
                                        context = context,
                                        report = report,
                                        proofImageBitmap = proofBitmap
                                    )
                                    if (bitmap != null) {
                                        val imageUri = ShareReportManager.saveBitmapToFile(context, bitmap, "report_${report.id}.jpg")
                                        if (imageUri != null) {
                                            ShareReportManager.shareViaWhatsApp(context, imageUri, report.id, report)
                                            snackbarHostState.showSnackbar("Report shared via WhatsApp")
                                        } else {
                                            snackbarHostState.showSnackbar("Failed to save report image")
                                        }
                                    } else {
                                        snackbarHostState.showSnackbar("Failed to generate report image")
                                    }
                                } catch (e: Exception) {
                                    android.util.Log.e("DetailedReport", "Error sharing report", e)
                                    snackbarHostState.showSnackbar("Error sharing report: ${e.message}")
                                } finally {
                                    isSharing = false
                                }
                            }
                        },
                        enabled = !isSharing
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "Share Report",
                            tint = if (isSharing) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) 
                                   else MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    if (report.status.equals("Open", ignoreCase = true)) {
                        TextButton(
                            onClick = { showTakeActionForm = true },
                            enabled = !isClosing
                        ) {
                            Text("Take Action")
                        }
                    }
                }
            )
        },
        snackbarHost = { androidx.compose.material3.SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Status and Severity Badges
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Badge(
                        containerColor = when (report.status) {
                            "Open" -> MaterialTheme.colorScheme.primary
                            "Closed" -> androidx.compose.ui.graphics.Color(0xFF757575)
                            else -> MaterialTheme.colorScheme.secondary
                        },
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(
                            text = "Status: ${report.status}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    
                    Badge(
                        containerColor = when (report.riskCategory) {
                            "High" -> MaterialTheme.colorScheme.error
                            "Medium" -> androidx.compose.ui.graphics.Color(0xFFFFA726)
                            else -> androidx.compose.ui.graphics.Color(0xFF66BB6A)
                        },
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(
                            text = "Risk: ${report.riskCategory}",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            
            // Evidence Photo (auto-load with fallback bitmap)
            if (report.photoUrl.isNotBlank()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 0.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Evidence Photo",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        when {
                            evidenceLoading -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                            evidenceBitmap != null -> {
                                Image(
                                    bitmap = evidenceBitmap!!.asImageBitmap(),
                                    contentDescription = "Evidence photo",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                        .clickable {
                                            fullscreenImageType = "evidence"
                                            showFullscreenImage = true
                                        },
                                    contentScale = ContentScale.Crop
                                )
                            }
                            evidenceError != null -> {
                                Text(
                                    text = evidenceError ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            else -> {
                                AsyncImage(
                                    model = report.photoUrl,
                                    contentDescription = "Evidence photo",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(220.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                        .clickable { showFullscreenImage = true },
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            }
            
            // Finding Type Card
            item {
                DetailCard(title = "Finding Type", content = report.findingType)
            }
            
            // Location Information
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Location Information",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        DetailRow(label = "Site Location", value = report.siteLocation)
                        DetailRow(label = "Department", value = report.siteDepartment)
                        DetailRow(label = "Responsible Dept", value = report.responsibleDept)
                    }
                }
            }
            
            // Reporter Information
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Reporter Information",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        DetailRow(label = "Name", value = report.reporterName)
                        DetailRow(label = "Email", value = report.reporterEmail)
                        DetailRow(label = "Date", value = ReportManager.formatDate(report.createdAt))
                    }
                }
            }
            
            // Agency/Contractor
            if (report.agencyContractor.isNotEmpty()) {
                item {
                    DetailCard(title = "Agency/Contractor", content = report.agencyContractor)
                }
            }
            
            // Finding Description
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Finding Description",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = report.findingDescription,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            
            // Action Recommended
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = cardBackgroundColor
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Action Recommended",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (report.actionRecommended.length > 100) {
                                TextButton(
                                    onClick = { expandedActionText = !expandedActionText },
                                    modifier = Modifier.size(width = 80.dp, height = 32.dp)
                                ) {
                                    Text(
                                        text = if (expandedActionText) "Show Less" else "Show More",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                        Text(
                            text = report.actionRecommended,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = if (expandedActionText) Int.MAX_VALUE else 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            
            // Closure Details
            if (report.status.equals("Closed", ignoreCase = true)) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = cardBackgroundColor
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Closure Details",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (isClosureDetailsLoading) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Loading closure details…")
                                }
                            } else if (closureDetailsError != null) {
                                Text(
                                    text = closureDetailsError ?: "Failed to load closure details",
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else if (closureDetails != null) {
                                val cd = closureDetails!!
                                DetailRow(label = "Closed On", value = cd.dateOfClosure)
                                DetailRow(label = "Closed By", value = cd.personWhoClosed)
                                DetailRow(label = "Actions Taken", value = cd.actionsTaken.ifBlank { "—" })
                                DetailRow(label = "Remarks", value = cd.remarks.ifBlank { "—" })
                                
                                // Display Closure Image
                                if (cd.closureImageUri.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Closure Photo",
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    
                                    // Load and display the closure image
                                    when {
                                        closureBitmap != null -> {
                                            Image(
                                                bitmap = closureBitmap!!.asImageBitmap(),
                                                contentDescription = "Closure photo",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(220.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                                    .clickable {
                                                        fullscreenImageType = "closure"
                                                        showFullscreenImage = true
                                                    },
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                        closureImageError != null -> {
                                            Text(
                                                text = closureImageError ?: "Failed to load closure image",
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                        else -> {
                                            AsyncImage(
                                                model = cd.closureImageUri,
                                                contentDescription = "Closure photo",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(220.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                                    .clickable {
                                                        fullscreenImageType = "closure"
                                                        showFullscreenImage = true
                                                    },
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(cd.closureImageUri))
                                                context.startActivity(intent)
                                            },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary
                                            )
                                        ) {
                                            Icon(imageVector = Icons.Filled.ZoomIn, contentDescription = null, modifier = Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("View Photo")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                                    setDataAndType(Uri.parse(cd.closureImageUri), "image/*")
                                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                }
                                                try {
                                                    context.startActivity(intent)
                                                } catch (e: Exception) {
                                                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(cd.closureImageUri))
                                                    context.startActivity(browserIntent)
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(imageVector = Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Download")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Closing overlay animation
    if (isClosing) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { /* Block dismiss while closing */ }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    androidx.compose.material3.CircularProgressIndicator()
                    Text(
                        text = "Closing report...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }

    // Fullscreen image viewer dialog
    val displayBitmap = when (fullscreenImageType) {
        "closure" -> closureBitmap
        "evidence" -> evidenceBitmap
        else -> null
    }
    
    if (showFullscreenImage && displayBitmap != null) {
        Dialog(
            onDismissRequest = { showFullscreenImage = false },
            properties = DialogProperties()
        ) {
            BackHandler {
                showFullscreenImage = false
            }
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable { showFullscreenImage = false },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Close button at top
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.TopEnd
                    ) {
                        IconButton(
                            onClick = { showFullscreenImage = false },
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.7f), CircleShape)
                                .size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // Image in center
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = displayBitmap!!.asImageBitmap(),
                            contentDescription = "Fullscreen Photo",
                            modifier = Modifier
                                .fillMaxWidth(0.95f)
                                .fillMaxHeight(0.95f),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun DetailCard(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun TakeActionFormDialog(
    report: SafetyReport,
    onDismiss: () -> Unit,
    onClose: (actionsTaken: String, remarks: String, closureImageUri: String?) -> Unit
) {
    var actionsTaken by remember { mutableStateOf("") }
    var remarks by remember { mutableStateOf("") }
    var closureImageUri by remember { mutableStateOf<Uri?>(null) }
    var tempPhotoFile by remember { mutableStateOf<java.io.File?>(null) }
    var showImagePreview by remember { mutableStateOf(false) }
    var showConfirmClose by remember { mutableStateOf(false) }
    var pendingImageUrl by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    // Camera launcher
    val cameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempPhotoFile != null) {
            closureImageUri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "com.example.safetyreport.fileprovider",
                tempPhotoFile!!
            )
            showImagePreview = true
        }
    }

    // Gallery launcher
    val galleryLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            closureImageUri = uri
            showImagePreview = true
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .clip(RoundedCornerShape(16.dp)),
            color = MaterialTheme.colorScheme.surface
        ) {
            LazyColumn(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Take Action to Close Report",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Actions Taken field
                item {
                    OutlinedTextField(
                        value = actionsTaken,
                        onValueChange = { actionsTaken = it },
                        label = { Text("Actions Taken *") },
                        placeholder = { Text("Describe what actions were taken to resolve this finding") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        textStyle = MaterialTheme.typography.bodyMedium
                    )
                }

                // Remarks field
                item {
                    OutlinedTextField(
                        value = remarks,
                        onValueChange = { remarks = it },
                        label = { Text("Remarks") },
                        placeholder = { Text("Add any additional remarks or comments") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        textStyle = MaterialTheme.typography.bodyMedium
                    )
                }

                // Photo section
                item {
                    Text(
                        text = "Closure Photo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Image preview
                if (showImagePreview && closureImageUri != null) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            AsyncImage(
                                model = closureImageUri,
                                contentDescription = "Closure Photo",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                // Camera and Gallery buttons
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                val photoFile = java.io.File(
                                    context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES),
                                    "closure_${System.currentTimeMillis()}.jpg"
                                )
                                tempPhotoFile = photoFile
                                val photoUri = androidx.core.content.FileProvider.getUriForFile(
                                    context,
                                    "com.example.safetyreport.fileprovider",
                                    photoFile
                                )
                                cameraLauncher.launch(photoUri)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhotoCamera,
                                contentDescription = "Camera",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Camera")
                        }

                        Button(
                            onClick = { galleryLauncher.launch("image/*") },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhotoLibrary,
                                contentDescription = "Gallery",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gallery")
                        }
                    }
                }

                // Action buttons
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                if (actionsTaken.isNotBlank()) {
                                    pendingImageUrl = if (closureImageUri != null) {
                                        closureImageUri.toString()
                                    } else {
                                        ""
                                    }
                                    showConfirmClose = true
                                } else {
                                    android.widget.Toast.makeText(
                                        context,
                                        "Please enter actions taken",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Close Report")
                        }
                    }
                }
            }
        }
    }

    if (showConfirmClose) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showConfirmClose = false },
            title = {
                Text(text = "Confirm Close")
            },
            text = {
                Text(
                    text = "Are you sure you want to close this report? This will update the status and add closure details to the sheet.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmClose = false
                    onClose(actionsTaken, remarks, pendingImageUrl)
                }) {
                    Text("Yes, Close")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClose = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
