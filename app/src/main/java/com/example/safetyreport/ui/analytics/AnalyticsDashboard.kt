package com.example.safetyreport.ui.analytics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.safetyreport.FirestoreManager
import com.example.safetyreport.SafetyReport
import com.example.safetyreport.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * Analytics Dashboard Screen
 * Provides insights and trends for safety reports from Firestore
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsDashboardScreen(
    reports: List<SafetyReport>,
    onBackClick: () -> Unit = {}
) {
    var reportsData by remember { mutableStateOf<List<SafetyReport>>(reports) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    
    // Month filter state
    val calendar = Calendar.getInstance()
    val currentMonth = calendar.get(Calendar.MONTH)
    val currentYear = calendar.get(Calendar.YEAR)
    
    var selectedMonth by remember { mutableStateOf(currentMonth) }
    var selectedYear by remember { mutableStateOf(currentYear) }
    var showMonthPicker by remember { mutableStateOf(false) }
    
    // Filter reports by selected month
    val filteredReports = remember(reportsData, selectedMonth, selectedYear) {
        reportsData.filter { report ->
            val reportCalendar = Calendar.getInstance().apply {
                timeInMillis = report.createdAt
            }
            reportCalendar.get(Calendar.MONTH) == selectedMonth &&
            reportCalendar.get(Calendar.YEAR) == selectedYear
        }
    }
    
    // Reports open for more than 7 days (regardless of month)
    val reportsOpenOver7Days = remember(reportsData) {
        val sevenDaysAgo = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000)
        reportsData.filter { report ->
            report.status.equals("Open", ignoreCase = true) &&
            report.createdAt < sevenDaysAgo
        }
    }
    
    // Fetch real data from Firestore on load
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val result = FirestoreManager.getAllReports()
                result.getOrNull()?.let { reportsList ->
                    reportsData = reportsList.map { reportMap ->
                        SafetyReport(
                            id = reportMap["id"] as? String ?: "",
                            reporterUid = reportMap["reporterUid"] as? String ?: "",
                            reporterName = reportMap["reporterName"] as? String ?: "",
                            reporterEmail = reportMap["reporterEmail"] as? String ?: "",
                            findingType = reportMap["findingType"] as? String ?: "",
                            riskCategory = reportMap["riskCategory"] as? String ?: "",
                            siteDepartment = reportMap["siteDepartment"] as? String ?: "",
                            siteLocation = reportMap["siteLocation"] as? String ?: "",
                            agencyContractor = reportMap["agencyContractor"] as? String ?: "",
                            responsibleDept = reportMap["responsibleDept"] as? String ?: "",
                            findingDescription = reportMap["findingDescription"] as? String ?: "",
                            actionRecommended = reportMap["actionRecommended"] as? String ?: "",
                            photoUrl = reportMap["photoUrl"] as? String ?: "",
                            createdAt = (reportMap["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                            status = reportMap["status"] as? String ?: "Open"
                        )
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("AnalyticsDashboard", "Error fetching reports", e)
            } finally {
                isLoading = false
            }
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analytics & Insights") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = Spacing.Large),
                verticalArrangement = Arrangement.spacedBy(Spacing.Large)
            ) {
                item {
                    Spacer(modifier = Modifier.height(Spacing.Medium))
                    Text(
                        text = "Overview",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                // Month Filter
                item {
                    MonthFilterCard(
                        selectedMonth = selectedMonth,
                        selectedYear = selectedYear,
                        onMonthSelected = { month, year ->
                            selectedMonth = month
                            selectedYear = year
                        }
                    )
                }
                
                // Key metrics
                item {
                    KeyMetricsRow(reports = filteredReports)
                }
                
                item {
                    Spacer(modifier = Modifier.height(Spacing.Medium))
                    Text(
                        text = "Trends",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                // Risk distribution
                item {
                    RiskDistributionCard(reports = filteredReports)
                }
                
                // Status breakdown
                item {
                    StatusBreakdownCard(reports = filteredReports)
                }
                
                // Response Time Metrics
                item {
                    ResponseTimeCard(reports = filteredReports)
                }
                
                // Closure Rate Card
                item {
                    ClosureRateCard(reports = filteredReports)
                }
                
                // Department analysis
                item {
                    DepartmentAnalysisCard(reports = filteredReports)
                }
                
                // Location Hotspots
                item {
                    LocationHotspotsCard(reports = filteredReports)
                }
                
                // Top Finding Types
                item {
                    TopFindingTypesCard(reports = filteredReports)
                }
                
                // Monthly Comparison
                item {
                    MonthlyComparisonCard(reports = filteredReports)
                }
                
                // Recent trends
                item {
                    RecentTrendsCard(reports = filteredReports)
                }

                // Persistent section: Reports open for more than 7 days
                if (reportsOpenOver7Days.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(Spacing.Medium))
                        HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(Spacing.Medium))
                        Text(
                            text = "All Open Reports > 7 Days",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = RiskHighColor
                        )
                        Text(
                            text = "Showing reports open for more than 7 days across all months",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    item {
                        ReportsOpenOver7DaysCard(reports = reportsOpenOver7Days)
                    }
                }
                
                // Most Active Reporters
                item {
                    TopReportersCard(reports = filteredReports)
                }
                
                item {
                    Spacer(modifier = Modifier.height(Spacing.Large))
                }
            }
        }
    }
}

@Composable
fun KeyMetricsRow(reports: List<SafetyReport>) {
    val totalReports = reports.size
    val openReports = reports.count { it.status.equals("Open", ignoreCase = true) }
    val resolvedReports = reports.count { it.status.equals("Closed", ignoreCase = true) }
    val highRiskCount = reports.count { it.riskCategory.equals("High", ignoreCase = true) }
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)
    ) {
        MetricCard(
            value = totalReports.toString(),
            label = "Total Reports",
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f)
        )
        
        MetricCard(
            value = highRiskCount.toString(),
            label = "High Risk",
            icon = Icons.Default.Warning,
            color = RiskHighColor,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun MetricCard(
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier
                .padding(Spacing.Large),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.height(Spacing.Medium))
            
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RiskDistributionCard(reports: List<SafetyReport>) {
    val highCount = reports.count { it.riskCategory.equals("High", ignoreCase = true) }
    val mediumCount = reports.count { it.riskCategory.equals("Medium", ignoreCase = true) }
    val lowCount = reports.count { it.riskCategory.equals("Low", ignoreCase = true) }
    val total = reports.size.toFloat()
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Large)
        ) {
            Text(
                text = "Risk Distribution",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            Spacer(modifier = Modifier.height(Spacing.Large))
            
            // High Risk
            RiskBar(
                label = "High",
                count = highCount,
                percentage = if (total > 0) (highCount / total * 100).toInt() else 0,
                color = RiskHighColor
            )
            
            Spacer(modifier = Modifier.height(Spacing.Medium))
            
            // Medium Risk
            RiskBar(
                label = "Medium",
                count = mediumCount,
                percentage = if (total > 0) (mediumCount / total * 100).toInt() else 0,
                color = RiskMediumColor
            )
            
            Spacer(modifier = Modifier.height(Spacing.Medium))
            
            // Low Risk
            RiskBar(
                label = "Low",
                count = lowCount,
                percentage = if (total > 0) (lowCount / total * 100).toInt() else 0,
                color = RiskLowColor
            )
        }
    }
}

@Composable
fun RiskBar(
    label: String,
    count: Int,
    percentage: Int,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(70.dp)
        )
        
        Box(
            modifier = Modifier
                .weight(1f)
                .height(24.dp)
        ) {
            // Background bar
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.small
            ) {}
            
            // Progress bar
            Surface(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(percentage / 100f),
                color = color,
                shape = MaterialTheme.shapes.small
            ) {}
        }
        
        Text(
            text = "$count ($percentage%)",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(start = Spacing.Small),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun StatusBreakdownCard(reports: List<SafetyReport>) {
    val openCount = reports.count { it.status.equals("Open", ignoreCase = true) }
    val inProgressCount = reports.count { it.status.equals("In Progress", ignoreCase = true) }
    val closedCount = reports.count { it.status.equals("Closed", ignoreCase = true) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Large)
        ) {
            Text(
                text = "Status Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            Spacer(modifier = Modifier.height(Spacing.Large))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatusPill(label = "Open", count = openCount, color = RiskHighColor)
                StatusPill(label = "In Progress", count = inProgressCount, color = RiskMediumColor)
                StatusPill(label = "Closed", count = closedCount, color = RiskLowColor)
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    count: Int,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = color.copy(alpha = 0.15f),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = color,
                modifier = Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Medium)
            )
        }
        
        Spacer(modifier = Modifier.height(Spacing.Small))
        
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun DepartmentAnalysisCard(reports: List<SafetyReport>) {
    val departmentCounts = reports
        .groupBy { it.siteDepartment }
        .mapValues { it.value.size }
        .toList()
        .sortedByDescending { it.second }
        .take(5)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Large)
        ) {
            Text(
                text = "Top Departments",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            Spacer(modifier = Modifier.height(Spacing.Large))
            
            if (departmentCounts.isEmpty()) {
                Text(
                    text = "No data available",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                departmentCounts.forEach { (department, count) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Spacing.Small),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = department,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        
                        Text(
                            text = "$count reports",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    if (department != departmentCounts.last().first) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = Spacing.Small))
                    }
                }
            }
        }
    }
}

@Composable
fun RecentTrendsCard(reports: List<SafetyReport>) {
    val last7Days = reports.filter {
        val sevenDaysAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000)
        it.createdAt > sevenDaysAgo
    }.size
    
    val last30Days = reports.filter {
        val thirtyDaysAgo = System.currentTimeMillis() - (30 * 24 * 60 * 60 * 1000)
        it.createdAt > thirtyDaysAgo
    }.size
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Large)
        ) {
            Text(
                text = "Recent Activity",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            Spacer(modifier = Modifier.height(Spacing.Large))
            
            TrendItem(period = "Last 7 days", count = last7Days)
            Spacer(modifier = Modifier.height(Spacing.Medium))
            TrendItem(period = "Last 30 days", count = last30Days)
        }
    }
}

@Composable
fun OverdueOpenReportsCard(reports: List<SafetyReport>) {
    val sevenDaysAgo = remember { System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000 }
    val overdueReports = remember(reports) {
        reports.filter {
            it.status.equals("Open", ignoreCase = true) && it.createdAt <= sevenDaysAgo
        }.sortedBy { it.createdAt }
    }
    val dateFormatter = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            Text(
                text = "Open > 7 days",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            if (overdueReports.isEmpty()) {
                Text(
                    text = "Great job! No open reports older than 7 days.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "${overdueReports.size} open report${if (overdueReports.size == 1) "" else "s"} pending for more than a week.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                overdueReports.take(5).forEach { report ->
                    val department = report.siteDepartment.ifBlank { report.department }
                    val location = report.siteLocation.ifBlank { report.location }
                    val subtitle = listOf(department, location)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                    val date = dateFormatter.format(Date(report.createdAt))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(Spacing.Medium),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = report.findingDescription.ifBlank { "Open safety report" },
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (subtitle.isNotBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "Opened on $date",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (overdueReports.size > 5) {
                    Text(
                        text = "+${overdueReports.size - 5} more older than 7 days",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun ResponseTimeCard(reports: List<SafetyReport>) {
    val closedReports = reports.filter { it.status.equals("Closed", ignoreCase = true) }
    val avgResponseTime = if (closedReports.isNotEmpty()) {
        val totalTime = closedReports.sumOf { 
            // Calculate time between creation and closure (approximate with current time if no closure time)
            System.currentTimeMillis() - it.createdAt
        }
        (totalTime / closedReports.size) / (1000 * 60 * 60 * 24) // Convert to days
    } else 0
    
    val openReports = reports.filter { it.status.equals("Open", ignoreCase = true) }
    val avgOpenTime = if (openReports.isNotEmpty()) {
        val totalTime = openReports.sumOf { System.currentTimeMillis() - it.createdAt }
        (totalTime / openReports.size) / (1000 * 60 * 60 * 24)
    } else 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Response Time Metrics",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            HorizontalDivider()
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$avgResponseTime days",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen
                    )
                    Text(
                        text = "Avg. Closure Time",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$avgOpenTime days",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Avg. Open Duration",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ClosureRateCard(reports: List<SafetyReport>) {
    val closedCount = reports.count { it.status.equals("Closed", ignoreCase = true) }
    val closureRate = if (reports.isNotEmpty()) {
        (closedCount.toFloat() / reports.size * 100).toInt()
    } else 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            Text(
                text = "Closure Rate",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$closureRate%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (closureRate >= 70) SuccessGreen else RiskMediumColor
                    )
                    Text(
                        text = "$closedCount of ${reports.size} reports closed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    LinearProgressIndicator(
                        progress = { closureRate / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        color = if (closureRate >= 70) SuccessGreen else RiskMediumColor,
                    )
                }
            }
        }
    }
}

@Composable
fun LocationHotspotsCard(reports: List<SafetyReport>) {
    val locationCounts = reports.groupBy { it.siteLocation }
        .mapValues { it.value.size }
        .entries
        .sortedByDescending { it.value }
        .take(5)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = RiskHighColor,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Location Hotspots",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            HorizontalDivider()
            
            if (locationCounts.isEmpty()) {
                Text(
                    text = "No location data available",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                locationCounts.forEach { (location, count) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = location.ifBlank { "Unknown" },
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = CircleShape,
                            color = RiskHighColor.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = RiskHighColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TopFindingTypesCard(reports: List<SafetyReport>) {
    val findingCounts = reports.groupBy { it.findingType }
        .mapValues { it.value.size }
        .entries
        .sortedByDescending { it.value }
        .take(5)
    
    val maxCount = findingCounts.maxOfOrNull { it.value } ?: 1

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            Text(
                text = "Top Finding Types",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            HorizontalDivider()
            
            if (findingCounts.isEmpty()) {
                Text(
                    text = "No finding types available",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                findingCounts.forEach { (type, count) ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = type.ifBlank { "Other" },
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$count reports",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { count.toFloat() / maxCount },
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyComparisonCard(reports: List<SafetyReport>) {
    val now = System.currentTimeMillis()
    val thirtyDaysAgo = now - (30L * 24 * 60 * 60 * 1000)
    val sixtyDaysAgo = now - (60L * 24 * 60 * 60 * 1000)
    
    val thisMonthReports = reports.filter { it.createdAt >= thirtyDaysAgo }
    val lastMonthReports = reports.filter { it.createdAt in sixtyDaysAgo..<thirtyDaysAgo }
    
    val thisMonthCount = thisMonthReports.size
    val lastMonthCount = lastMonthReports.size
    
    val percentageChange = if (lastMonthCount > 0) {
        ((thisMonthCount - lastMonthCount).toFloat() / lastMonthCount * 100).toInt()
    } else if (thisMonthCount > 0) {
        100
    } else {
        0
    }
    
    val isIncrease = percentageChange > 0
    val thisMonthHighRisk = thisMonthReports.count { it.riskCategory.equals("High", ignoreCase = true) }
    val lastMonthHighRisk = lastMonthReports.count { it.riskCategory.equals("High", ignoreCase = true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            Text(
                text = "Monthly Comparison",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            HorizontalDivider()
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                // This Month
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "This Month",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = thisMonthCount.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "$thisMonthHighRisk high risk",
                        style = MaterialTheme.typography.bodySmall,
                        color = RiskHighColor
                    )
                }
                
                // Arrow & Percentage
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = if (isIncrease) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        tint = if (isIncrease) RiskHighColor else SuccessGreen,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "${if (isIncrease) "+" else ""}$percentageChange%",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isIncrease) RiskHighColor else SuccessGreen
                    )
                }
                
                // Last Month
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Last Month",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = lastMonthCount.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$lastMonthHighRisk high risk",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            if (percentageChange != 0) {
                val message = if (isIncrease) {
                    "Reports increased by $percentageChange% compared to last month"
                } else {
                    "Reports decreased by ${kotlin.math.abs(percentageChange)}% compared to last month"
                }
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
fun TopReportersCard(reports: List<SafetyReport>) {
    val reporterCounts = reports.groupBy { it.reporterName.ifBlank { "Unknown" } }
        .mapValues { it.value.size }
        .entries
        .sortedByDescending { it.value }
        .take(5)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Most Active Reporters",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            
            HorizontalDivider()
            
            if (reporterCounts.isEmpty()) {
                Text(
                    text = "No reporter data available",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                reporterCounts.forEachIndexed { index, (name, count) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = when (index) {
                                    0 -> Color(0xFFFFD700) // Gold
                                    1 -> Color(0xFFC0C0C0) // Silver
                                    2 -> Color(0xFFCD7F32) // Bronze
                                    else -> MaterialTheme.colorScheme.primaryContainer
                                }
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(8.dp),
                                    color = Color.White
                                )
                            }
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (index < 3) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = SuccessGreen.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "$count reports",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TrendItem(period: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = period,
            style = MaterialTheme.typography.bodyMedium
        )
        
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.small
        ) {
            Text(
                text = "$count reports",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = Spacing.Medium, vertical = Spacing.Small)
            )
        }
    }
}

@Composable
fun MonthFilterCard(
    selectedMonth: Int,
    selectedYear: Int,
    onMonthSelected: (Int, Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val monthNames = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    
    val shortMonthNames = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )
    
    val currentCalendar = Calendar.getInstance()
    val currentMonth = currentCalendar.get(Calendar.MONTH)
    val currentYear = currentCalendar.get(Calendar.YEAR)
    
    // Generate list of available months (current month and up to 12 months back)
    val availableMonths = remember {
        mutableListOf<Pair<Int, Int>>().apply {
            val cal = Calendar.getInstance()
            for (i in 0..11) {
                add(Pair(cal.get(Calendar.MONTH), cal.get(Calendar.YEAR)))
                cal.add(Calendar.MONTH, -1)
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Filter by Month",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                
                // Month Selector Button
                FilledTonalButton(
                    onClick = { expanded = true },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(
                        text = "${shortMonthNames[selectedMonth]} $selectedYear",
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Select month"
                    )
                }
                
                // Dropdown Menu
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    availableMonths.forEach { (month, year) ->
                        DropdownMenuItem(
                            text = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${shortMonthNames[month]} $year")
                                    if (month == selectedMonth && year == selectedYear) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            },
                            onClick = {
                                onMonthSelected(month, year)
                                expanded = false
                            }
                        )
                    }
                }
            }
            
            // Show current month indicator
            if (selectedMonth == currentMonth && selectedYear == currentYear) {
                Text(
                    text = "✓ Showing current month data",
                    style = MaterialTheme.typography.bodySmall,
                    color = SuccessGreen,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            } else {
                Text(
                    text = "Viewing past month data",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun ReportsOpenOver7DaysCard(reports: List<SafetyReport>) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = RiskHighColor.copy(alpha = 0.1f),
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = androidx.compose.foundation.BorderStroke(2.dp, RiskHighColor),
        elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Medium)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = RiskHighColor,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "Critical Attention Required",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = RiskHighColor
                        )
                        Text(
                            text = "${reports.size} reports open for >7 days",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            HorizontalDivider(color = RiskHighColor.copy(alpha = 0.3f))
            
            if (reports.isEmpty()) {
                Text(
                    text = "✓ No reports open for more than 7 days",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SuccessGreen,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(vertical = Spacing.Medium)
                )
            } else {
                // Group by how old they are
                val criticalReports = reports.filter { 
                    System.currentTimeMillis() - it.createdAt > (14L * 24 * 60 * 60 * 1000) 
                }
                val standardOverdue = reports.filter { 
                    val age = System.currentTimeMillis() - it.createdAt
                    age >= (7L * 24 * 60 * 60 * 1000) && age <= (14L * 24 * 60 * 60 * 1000)
                }
                
                if (criticalReports.isNotEmpty()) {
                    Surface(
                        color = RiskHighColor.copy(alpha = 0.2f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.Medium)
                        ) {
                            Text(
                                text = "⚠️ CRITICAL: Open > 14 Days (${criticalReports.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = RiskHighColor
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            criticalReports.take(5).forEach { report ->
                                val daysOpen = ((System.currentTimeMillis() - report.createdAt) / (24 * 60 * 60 * 1000)).toInt()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = report.findingType.ifBlank { "Safety Issue" },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = report.siteLocation.ifBlank { "Location not specified" },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = RiskHighColor,
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = "$daysOpen days",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            
                            if (criticalReports.size > 5) {
                                Text(
                                    text = "+${criticalReports.size - 5} more critical reports",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RiskHighColor,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(Spacing.Medium))
                }
                
                if (standardOverdue.isNotEmpty()) {
                    Text(
                        text = "Open 7-14 Days (${standardOverdue.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = RiskMediumColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    standardOverdue.take(3).forEach { report ->
                        val daysOpen = ((System.currentTimeMillis() - report.createdAt) / (24 * 60 * 60 * 1000)).toInt()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = report.findingType.ifBlank { "Safety Issue" },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = report.siteLocation.ifBlank { "Location not specified" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = RiskMediumColor.copy(alpha = 0.3f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "$daysOpen days",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RiskMediumColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    
                    if (standardOverdue.size > 3) {
                        Text(
                            text = "+${standardOverdue.size - 3} more overdue reports",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

