# Quick Integration Examples

## 🚀 How to Use the New Features

### 1. Pull-to-Refresh on Dashboard

Replace your dashboard LazyColumn wrapper:

```kotlin
// Before
LazyColumn {
    items(reports) { report ->
        ReportCard(report)
    }
}

// After
var isRefreshing by remember { mutableStateOf(false) }

PullToRefreshBox(
    isRefreshing = isRefreshing,
    onRefresh = {
        isRefreshing = true
        scope.launch {
            loadReports()
            isRefreshing = false
        }
    }
) {
    LazyColumn {
        items(reports) { report ->
            ReportCard(report)
        }
    }
}
```

### 2. Add Shimmer Loading to Dashboard

```kotlin
@Composable
fun DashboardScreen(...) {
    var isLoading by remember { mutableStateOf(true) }
    
    LazyColumn {
        if (isLoading) {
            item {
                ShimmerLoadingList(
                    itemCount = 5,
                    itemHeight = 120.dp
                )
            }
        } else {
            items(reports) { report ->
                EnhancedReportCard(report)
            }
        }
    }
}
```

### 3. Enhance Stat Cards with Animations

Replace static numbers in your dashboard stats:

```kotlin
// Before
Text(text = stats.openCount.toString())

// After  
AnimatedCounter(
    targetValue = stats.openCount,
    textStyle = MaterialTheme.typography.headlineLarge.copy(
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
)
```

### 4. Add Charts to Analytics Screen

```kotlin
@Composable
fun AnalyticsDashboardScreen(reports: List<SafetyReport>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            RiskDistributionChart(
                highCount = reports.count { it.riskCategory == "High" },
                mediumCount = reports.count { it.riskCategory == "Medium" },
                lowCount = reports.count { it.riskCategory == "Low" }
            )
        }
        
        item {
            ReportsOverTimeChart(reports = reports)
        }
        
        item {
            DepartmentBarChart(reports = reports)
        }
        
        item {
            MonthlyComparisonChart(reports = reports)
        }
    }
}
```

### 5. Add Trend Indicators to Stats

```kotlin
@Composable
fun StatCardWithTrend(
    title: String,
    currentValue: Int,
    previousValue: Int
) {
    Card {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                
                if (previousValue > 0) {
                    val change = ((currentValue - previousValue).toFloat() / previousValue) * 100
                    TrendIndicator(percentage = change)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            AnimatedCounter(
                targetValue = currentValue,
                textStyle = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
            
            // Add sparkline for weekly trend
            SparklineChart(
                data = getLast7DaysData(),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
```

### 6. Empty State with Lottie

```kotlin
// In your dashboard or list screens
if (reports.isEmpty()) {
    LottieEmptyState(
        title = "No Reports Yet",
        subtitle = "Create your first safety report to get started",
        animationResId = R.raw.empty_state // Optional: Add Lottie JSON
    )
}

// For no internet
if (!NetworkUtils.isNetworkAvailable(context)) {
    NoInternetAnimation(
        animationResId = R.raw.no_internet, // Optional
        onRetry = { loadReports() }
    )
}
```

### 7. Enhanced Notifications

Update your notification handling:

```kotlin
// Create notifications with new features
val notification = ReportNotification(
    reportId = report.id,
    title = "High Risk Report Submitted",
    message = "${report.findingType} at ${report.siteLocation}",
    type = NotificationType.HIGH_PRIORITY,
    priority = NotificationPriority.URGENT,
    actionable = true,
    actions = listOf(
        NotificationAction(
            id = "view",
            label = "View Report",
            actionType = ActionType.VIEW_REPORT,
            metadata = mapOf("reportId" to report.id)
        ),
        NotificationAction(
            id = "close",
            label = "Close",
            actionType = ActionType.CLOSE_REPORT
        )
    )
)

// Show in NotificationBell component
NotificationBell(
    notifications = notificationList,
    unreadCount = unreadCount,
    onNotificationClick = { notification ->
        // Handle click
        navigateToReport(notification.reportId)
    },
    onMarkAllAsRead = {
        markAllNotificationsAsRead()
    },
    onClearAll = {
        clearAllNotifications()
    }
)
```

### 8. Add Leaderboard to Navigation

Add a new tab or menu item:

```kotlin
// In your navigation setup
enum class BottomTab {
    Home("Home", Icons.Filled.Home),
    Report("Report", Icons.Filled.AddCircle),
    Leaderboard("Leaderboard", Icons.Filled.TrendingUp), // NEW
    Profile("Profile", Icons.Filled.Person)
}

// In your scaffold
when (selectedTab) {
    BottomTab.Home -> DashboardScreen(...)
    BottomTab.Report -> ReportFormScreen(...)
    BottomTab.Leaderboard -> LeaderboardScreen(
        reports = allReports,
        currentUserId = currentUser?.id
    )
    BottomTab.Profile -> ProfileScreen(...)
}
```

### 9. Glassmorphic Cards

Replace regular cards with glass effect:

```kotlin
// Before
Card {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Content")
    }
}

// After
GlassmorphicCard(
    backgroundColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
    blurRadius = 10.dp
) {
    Text("Content with glass effect")
}
```

### 10. Animated Gradient Header

```kotlin
@Composable
fun DashboardHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        // Animated background
        AnimatedGradientBackground(
            colors = listOf(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
            ),
            duration = 3000
        )
        
        // Content on top
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Safety Dashboard",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
```

## 📱 Test the Showcase

To see all features in action, add this to your app:

```kotlin
// Add to your navigation or settings
Button(onClick = { 
    navController.navigate("showcase") 
}) {
    Text("View Modern Features")
}

// In your navigation setup
composable("showcase") {
    ModernFeaturesShowcase(
        onBack = { navController.popBackStack() }
    )
}
```

## 🎨 Material You Dynamic Colors

Your theme now automatically adapts to user's wallpaper on Android 12+:

```kotlin
// In MainActivity.kt - Already implemented!
SafetyReportTheme(
    darkTheme = darkTheme,
    dynamicColor = true // Enables Material You
) {
    // Your app content
}
```

## ⚡ Performance Tips

1. **Use Shimmer Sparingly**: Only for initial loads
2. **Limit Animations**: Don't animate everything
3. **Cache Data**: Use remember for expensive calculations
4. **Lazy Loading**: Use LazyColumn/Row for lists
5. **Image Optimization**: Continue using Coil with proper sizing

## 🔄 Migration Steps

1. ✅ Sync Gradle (dependencies updated)
2. ⚠️ Test build (resolve any conflicts)
3. ⚠️ Add Lottie files (optional, for animations)
4. ⚠️ Update splash theme (for new Splash API)
5. ⚠️ Test on Android 12+ (Material You)
6. ⚠️ Integrate features one screen at a time
7. ⚠️ Update existing components gradually

---

**All features are backwards compatible and will gracefully degrade on older Android versions!**
