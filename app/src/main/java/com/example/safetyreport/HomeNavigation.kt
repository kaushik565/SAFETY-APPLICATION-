package com.example.safetyreport

import android.graphics.Bitmap
import android.view.View
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import com.example.safetyreport.ui.components.ThemeOptionButton
import com.example.safetyreport.ui.components.LegalSection
import com.example.safetyreport.ui.components.AchievementBadge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.safetyreport.ui.theme.Elevation
import com.example.safetyreport.ui.theme.Spacing
import com.example.safetyreport.ui.analytics.AnalyticsDashboardScreen
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale

// Global cache for Profile data
object ProfileDataCache {
    var cachedUserReports: List<SafetyReport> = emptyList()
    var lastCachedEmail: String? = null
    var isInitialLoad: Boolean = true
}

enum class BottomTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Home("Home", Icons.Filled.Home),
    Report("Report", Icons.Filled.AddCircle),
    Profile("Profile", Icons.Filled.Person)
}

@Composable
fun HomeScaffold(authViewModel: AuthViewModel, onThemeChange: (Boolean) -> Unit = {}) {
    var selectedTab by rememberSaveable { mutableStateOf(BottomTab.Home) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var backPressedTime by remember { mutableStateOf(0L) }
    var showBottomBar by remember { mutableStateOf(true) }
    var currentScreen by remember { mutableStateOf<String?>(null) } // Track current screen for navigation
    
    // Back button handler for analytics screen
    BackHandler(enabled = currentScreen == "analytics") {
        currentScreen = null // Return to dashboard
    }

    // Handle back press
    BackHandler {
        when {
            currentScreen == "analytics" -> {
                // Go back from analytics to dashboard
                currentScreen = null
            }
            selectedTab == BottomTab.Home -> {
                // Double back press to exit
                val currentTime = System.currentTimeMillis()
                if (currentTime - backPressedTime < 2000) {
                    // Exit app
                    (context as? Activity)?.finish()
                } else {
                    backPressedTime = currentTime
                    scope.launch {
                        snackbarHostState.showSnackbar("Press back again to exit")
                    }
                }
            }
            else -> {
                // Navigate back to Home tab
                selectedTab = BottomTab.Home
            }
        }
    }

    // Simple NavController wrapper for passing navigation function
    val navController = object : com.example.safetyreport.SimpleNavController {
        override fun navigate(route: String) {
            currentScreen = route
        }
    }

    Scaffold(
        bottomBar = {
            // Hide bottom bar when showing analytics
            if (showBottomBar && currentScreen != "analytics") {
                NavigationBar {
                    BottomTab.values().forEach { tab ->
                        NavigationBarItem(
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            selected = selectedTab == tab,
                            onClick = { selectedTab = tab }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
            
            // Show analytics if requested, otherwise show tab content
            if (currentScreen == "analytics") {
            AnalyticsDashboardScreen(
                reports = DashboardDataCache.cachedReports,
                onBackClick = { currentScreen = null } // Go back to dashboard
            )
        } else {
            when (selectedTab) {
                BottomTab.Home -> DashboardScreen(
                    authViewModel,
                    navController = navController,
                    modifier = contentModifier,
                    onToggleNav = { showBottomBar = it }
                )
            BottomTab.Report -> ReportFormScreen(
                modifier = contentModifier,
                onSubmit = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Report captured. Wire this to Firestore next.")
                    }
                },
                onToggleNav = { showBottomBar = it }
            )
                BottomTab.Profile -> ProfileScreen(
                    authViewModel = authViewModel,
                    modifier = contentModifier,
                    onLogout = { authViewModel.logout() },
                    onThemeChange = onThemeChange
                )
            }
        }
    }
}

// Department list for autocomplete (shared in DepartmentData.kt)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportFormScreen(modifier: Modifier = Modifier, onSubmit: () -> Unit, onToggleNav: (Boolean) -> Unit = {}) {
    val context = androidx.compose.ui.platform.LocalContext.current
    
    // All form fields
    var findingType by remember { mutableStateOf("") }
    var findingTypeExpanded by remember { mutableStateOf(false) }
    var riskCategory by remember { mutableStateOf("") }
    var riskCategoryExpanded by remember { mutableStateOf(false) }
    var siteDepartment by remember { mutableStateOf("") }
    var siteDepartmentExpanded by remember { mutableStateOf(false) }
    var siteDeptSuggestions by remember { mutableStateOf(departmentList) }
    
    var siteLocation by remember { mutableStateOf("") }
    var agencyContractor by remember { mutableStateOf("") }
    var responsibleDept by remember { mutableStateOf("") }
    var responsibleDeptExpanded by remember { mutableStateOf(false) }
    var respDeptSuggestions by remember { mutableStateOf(departmentList) }
    
    var findingDescription by remember { mutableStateOf("") }
    var actionRecommended by remember { mutableStateOf("") }
    
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var tempPhotoFile by remember { mutableStateOf<java.io.File?>(null) }
    var showImagePreview by remember { mutableStateOf(false) }
    var captureStatus by remember { mutableStateOf("none") } // "none", "success", or "failed"
    
    var showReview by remember { mutableStateOf(false) }
    var showShare by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var reviewScreenshotBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var savedReportId by remember { mutableStateOf("") }
    var savedReportState by remember { mutableStateOf<SafetyReport?>(null) }
    
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Image picker launchers - declare cameraLauncher first
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        android.util.Log.d("ReportForm", "Camera result: success=$success, photoUri=$photoUri")
        if (success) {
            // Photo captured successfully
            tempPhotoFile?.let { file ->
                // Add delay to ensure file is fully written by camera
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    if (file.exists() && file.length() > 0) {
                        android.util.Log.d("ReportForm", "Photo file exists: ${file.absolutePath}, size: ${file.length()} bytes")
                        // Force recomposition by creating a new URI reference
                        val newUri = FileProvider.getUriForFile(
                            context,
                            "com.example.safetyreport.fileprovider",
                            file
                        )
                        photoUri = newUri
                        captureStatus = "success"
                        android.util.Log.d("ReportForm", "Updated photoUri: $photoUri")
                    } else {
                        android.util.Log.e("ReportForm", "Photo file problem: exists=${file.exists()}, size=${file.length()}")
                        photoUri = null
                        tempPhotoFile = null
                        captureStatus = "failed"
                    }
                }, 1500)
            }
        } else {
            // Photo capture failed or was cancelled, clean up
            android.util.Log.d("ReportForm", "Photo capture failed or cancelled")
            photoUri = null
            tempPhotoFile = null
            captureStatus = "failed"
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        photoUri = uri
    }

    // Camera permission launcher - uses cameraLauncher so must be declared after
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted, launch camera
            tempPhotoFile?.let { file ->
                val uri = FileProvider.getUriForFile(
                    context,
                    "com.example.safetyreport.fileprovider",
                    file
                )
                photoUri = uri
                cameraLauncher.launch(uri)
            }
        } else {
            android.widget.Toast.makeText(
                context,
                "Camera permission is required to take photos",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    // Hide/show bottom navigation based on share screen visibility
    LaunchedEffect(showShare) {
        onToggleNav(!showShare)
    }

    if (showReview) {
        ReviewReportScreen(
            findingType = findingType,
            riskCategory = riskCategory,
            siteDepartment = siteDepartment,
            siteLocation = siteLocation,
            agencyContractor = agencyContractor,
            responsibleDept = responsibleDept,
            findingDescription = findingDescription,
            actionRecommended = actionRecommended,
            photoUri = photoUri,
            isSaving = isSaving,
            onScreenshotCaptured = { bitmap ->
                reviewScreenshotBitmap = bitmap
            },
            onSubmit = {
                isSaving = true
                scope.launch {
                    try {
                        // Check network before attempting save
                        if (!NetworkUtils.isNetworkAvailable(context)) {
                            android.widget.Toast.makeText(
                                context, 
                                "No internet connection. Please connect to WiFi or mobile data.", 
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                            isSaving = false
                            return@launch
                        }
                        
                        android.util.Log.d("ReportForm", "Starting to save report...")
                        val result = ReportManager.saveReport(
                            context = context,
                            findingType = findingType,
                            riskCategory = riskCategory,
                            siteDepartment = siteDepartment,
                            siteLocation = siteLocation,
                            agencyContractor = agencyContractor,
                            responsibleDept = responsibleDept,
                            findingDescription = findingDescription,
                            actionRecommended = actionRecommended,
                            photoUri = photoUri
                        )
                        
                        if (result.isSuccess) {
                            val savedReport = result.getOrNull()
                            savedReportId = savedReport?.id ?: ""
                            android.util.Log.d("ReportForm", "Report saved successfully: $savedReportId")
                            android.widget.Toast.makeText(context, "Report saved successfully!", android.widget.Toast.LENGTH_SHORT).show()
                            
                            // Show notification for new report
                            NotificationManager.showReportNotification(
                                context,
                                "New Report Logged",
                                "${savedReport?.findingType} reported at ${savedReport?.siteLocation}",
                                savedReport?.id
                            )
                            
                            android.util.Log.d("ReportForm", "Google Sheets sync in progress (background)...")
                            showReview = false
                            
                            // Auto-share screenshot to WhatsApp
                            if (reviewScreenshotBitmap != null && savedReport != null) {
                                scope.launch {
                                    try {
                                        android.util.Log.d("ReportForm", "Auto-sharing screenshot to WhatsApp...")
                                        val uri = ShareReportManager.saveBitmapToFile(
                                            context,
                                            reviewScreenshotBitmap!!,
                                            "report_review_${savedReport.id}.jpg"
                                        )
                                        if (uri != null) {
                                            ShareReportManager.shareViaWhatsApp(context, uri, savedReport.id, savedReport)
                                            android.util.Log.d("ReportForm", "WhatsApp share triggered")
                                        }
                                    } catch (e: Exception) {
                                        android.util.Log.e("ReportForm", "Error auto-sharing to WhatsApp", e)
                                    }
                                }
                            }
                            
                            showShare = true
                            // Keep the saved report for the share screen
                            savedReportState = savedReport
                        } else {
                            val error = result.exceptionOrNull()?.message ?: "Unknown error"
                            android.util.Log.e("ReportForm", "Failed to save report: $error")
                            android.widget.Toast.makeText(context, "Failed to save: $error", android.widget.Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("ReportForm", "Exception saving report", e)
                        android.widget.Toast.makeText(context, "Error: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                    } finally {
                        isSaving = false
                    }
                }
            },
            onBack = { showReview = false }
        )
    } else if (showShare && savedReportState != null) {
        ShareReportScreen(
            report = savedReportState!!,
            localPhotoUri = photoUri,
            onClose = { 
                showShare = false
                // Reset all fields
                findingType = ""
                riskCategory = ""
                siteDepartment = ""
                siteLocation = ""
                agencyContractor = ""
                responsibleDept = ""
                findingDescription = ""
                actionRecommended = ""
                photoUri = null
                savedReportState = null
            }
        )
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "New Safety Report",
                        style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Complete all required fields to submit your safety observation",
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Form Content
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Finding Details Section
                SectionHeader(title = "Finding Details")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Small)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Finding Type
                        ExposedDropdownMenuBox(
                            expanded = findingTypeExpanded,
                            onExpandedChange = { findingTypeExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = findingType,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Finding Type *") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = findingTypeExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                            )
                            ExposedDropdownMenu(
                                expanded = findingTypeExpanded,
                                onDismissRequest = { findingTypeExpanded = false }
                            ) {
                                listOf("Unsafe Act", "Unsafe Condition", "Near Miss").forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(type) },
                                        onClick = {
                                            findingType = type
                                            findingTypeExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Risk Category
                        ExposedDropdownMenuBox(
                            expanded = riskCategoryExpanded,
                            onExpandedChange = { riskCategoryExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = riskCategory,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Category of Risk *") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = riskCategoryExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                            )
                            ExposedDropdownMenu(
                                expanded = riskCategoryExpanded,
                                onDismissRequest = { riskCategoryExpanded = false }
                            ) {
                                listOf("Low", "Medium", "High").forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text(category) },
                                        onClick = {
                                            riskCategory = category
                                            riskCategoryExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Site Department
                        ExposedDropdownMenuBox(
                            expanded = siteDepartmentExpanded,
                            onExpandedChange = { siteDepartmentExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = siteDepartment,
                                onValueChange = { newVal ->
                                    siteDepartment = newVal
                                    siteDeptSuggestions = if (newVal.isBlank()) {
                                        departmentList
                                    } else {
                                        departmentList.filter { it.startsWith(newVal, ignoreCase = true) }
                                    }
                                    siteDepartmentExpanded = true
                                },
                                label = { Text("Site Department *") },
                                placeholder = { Text("Type to search...") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = siteDepartmentExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                            )
                            if (siteDeptSuggestions.isNotEmpty()) {
                                ExposedDropdownMenu(
                                    expanded = siteDepartmentExpanded,
                                    onDismissRequest = { siteDepartmentExpanded = false }
                                ) {
                                    siteDeptSuggestions.forEach { dept ->
                                        DropdownMenuItem(
                                            text = { Text(dept) },
                                            onClick = {
                                                siteDepartment = dept
                                                siteDepartmentExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Location & Responsibility Section
                SectionHeader(title = "Location & Responsibility")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Small)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = siteLocation,
                            onValueChange = { siteLocation = it },
                            label = { Text("Site Location *") },
                            placeholder = { Text("Enter location...") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = agencyContractor,
                            onValueChange = { agencyContractor = it },
                            label = { Text("Agency / Contractor *") },
                            placeholder = { Text("Enter agency or contractor name...") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        ExposedDropdownMenuBox(
                            expanded = responsibleDeptExpanded,
                            onExpandedChange = { responsibleDeptExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = responsibleDept,
                                onValueChange = { newVal ->
                                    responsibleDept = newVal
                                    respDeptSuggestions = if (newVal.isBlank()) {
                                        departmentList
                                    } else {
                                        departmentList.filter { it.startsWith(newVal, ignoreCase = true) }
                                    }
                                    responsibleDeptExpanded = true
                                },
                                label = { Text("Responsible Department *") },
                                placeholder = { Text("Type to search...") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = responsibleDeptExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                            )
                            if (respDeptSuggestions.isNotEmpty()) {
                                ExposedDropdownMenu(
                                    expanded = responsibleDeptExpanded,
                                    onDismissRequest = { responsibleDeptExpanded = false }
                                ) {
                                    respDeptSuggestions.forEach { dept ->
                                        DropdownMenuItem(
                                            text = { Text(dept) },
                                            onClick = {
                                                responsibleDept = dept
                                                responsibleDeptExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Observation Details Section
                SectionHeader(title = "Observation Details")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Small)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OutlinedTextField(
                            value = findingDescription,
                            onValueChange = { findingDescription = it },
                            label = { Text("Finding Description *") },
                            placeholder = { Text("Describe what you observed in detail...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            singleLine = false,
                            supportingText = { Text("Provide comprehensive details of the observation") }
                        )

                        OutlinedTextField(
                            value = actionRecommended,
                            onValueChange = { actionRecommended = it },
                            label = { Text("Action Recommended *") },
                            placeholder = { Text("Suggest corrective or preventive actions...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            singleLine = false,
                            supportingText = { Text("What steps should be taken to address this finding?") }
                        )
                    }
                }

                // Visual Proof Section
                SectionHeader(title = "Visual Proof (Optional)")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = Elevation.Small)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Show status for camera captures, image preview for gallery
                        if (captureStatus == "success") {
                            // Camera captured successfully
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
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
                                        contentDescription = "Capture successful",
                                        tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "Image captured successfully",
                                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                        color = androidx.compose.material3.MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { showImagePreview = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Filled.ZoomIn, contentDescription = "View", modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text("View Image")
                                }
                                Button(
                                    onClick = { 
                                        photoUri = null
                                        tempPhotoFile = null
                                        captureStatus = "none"
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.errorContainer,
                                        contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onErrorContainer
                                    )
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove", modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text("Remove")
                                }
                            }
                        } else if (captureStatus == "failed") {
                            // Camera capture failed
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.errorContainer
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
                                        imageVector = Icons.Filled.Error,
                                        contentDescription = "Capture failed",
                                        tint = androidx.compose.material3.MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "Image capture failed - Please try again",
                                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                        color = androidx.compose.material3.MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                            Button(
                                onClick = { captureStatus = "none" },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Try Again")
                            }
                        } else if (photoUri != null && captureStatus == "none") {
                            // Gallery image selected - show preview
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clickable { showImagePreview = true }
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    AsyncImage(
                                        model = coil.request.ImageRequest.Builder(context)
                                            .data(photoUri)
                                            .crossfade(true)
                                            .diskCachePolicy(coil.request.CachePolicy.DISABLED)
                                            .memoryCachePolicy(coil.request.CachePolicy.DISABLED)
                                            .build(),
                                        contentDescription = "Selected photo",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize(),
                                        onError = { error ->
                                            android.util.Log.e("ReportForm", "Image load error: ${error.result.throwable.message}")
                                        },
                                        error = androidx.compose.ui.graphics.painter.ColorPainter(
                                            androidx.compose.material3.MaterialTheme.colorScheme.errorContainer
                                        ),
                                        placeholder = androidx.compose.ui.graphics.painter.ColorPainter(
                                            androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                            .size(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = androidx.compose.material.icons.Icons.Filled.ZoomIn,
                                            contentDescription = "View full size",
                                            tint = Color.White,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Tap image to view full size • Gallery image",
                                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { 
                                    photoUri = null
                                    tempPhotoFile = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Remove Photo")
                            }
                        } else {
                            // No photo selected
                            Text(
                                text = "Upload or capture a photo as evidence",
                                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        // Check if permission is granted
                                        val permissionCheck = androidx.core.content.ContextCompat.checkSelfPermission(
                                            context,
                                            android.Manifest.permission.CAMERA
                                        )
                                        
                                        // Create photo file
                                        val photoFile = java.io.File(
                                            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                                            "safety_report_${System.currentTimeMillis()}.jpg"
                                        )
                                        tempPhotoFile = photoFile
                                        
                                        if (permissionCheck == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                            // Permission already granted, launch camera
                                            val uri = FileProvider.getUriForFile(
                                                context,
                                                "com.example.safetyreport.fileprovider",
                                                photoFile
                                            )
                                            photoUri = uri
                                            cameraLauncher.launch(uri)
                                        } else {
                                            // Request permission
                                            cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Filled.PhotoCamera, contentDescription = "Camera", modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text("Camera")
                                }

                                Button(
                                    onClick = { galleryLauncher.launch("image/*") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Filled.PhotoLibrary, contentDescription = "Gallery", modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text("Gallery")
                                }
                            }
                        }
                    }
                }

                // Submit Button
                Button(
                    onClick = { showReview = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = findingType.isNotBlank() && riskCategory.isNotBlank() && 
                              siteDepartment.isNotBlank() && siteLocation.isNotBlank() && 
                              agencyContractor.isNotBlank() && responsibleDept.isNotBlank() &&
                              findingDescription.isNotBlank() && actionRecommended.isNotBlank()
                ) {
                    Text("Review & Submit", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Full-screen image preview dialog
    if (showImagePreview && photoUri != null) {
        AlertDialog(
            onDismissRequest = { showImagePreview = false },
            title = null,
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AsyncImage(
                        model = coil.request.ImageRequest.Builder(context)
                            .data(photoUri)
                            .crossfade(true)
                            .diskCachePolicy(coil.request.CachePolicy.DISABLED)
                            .memoryCachePolicy(coil.request.CachePolicy.DISABLED)
                            .build(),
                        contentDescription = "Full size photo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(400.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showImagePreview = false }) {
                    Icon(Icons.Filled.Close, contentDescription = "Close")
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = androidx.compose.material3.MaterialTheme.colorScheme.primary
    )
}

private fun isStep1Valid(findingType: String, riskCategory: String, siteDepartment: String): Boolean {
    return findingType.isNotBlank() && riskCategory.isNotBlank() && siteDepartment.isNotBlank()
}

@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier,
    onLogout: () -> Unit,
    onThemeChange: (Boolean) -> Unit = {}
) {
    val user = authViewModel.currentUser
    val userProfile = authViewModel.userProfile
    var showUpdateDialog by remember { mutableStateOf(false) }
    var userReports by remember { mutableStateOf(ProfileDataCache.cachedUserReports) }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val scrollState = rememberScrollState()
    var isDarkMode by remember { mutableStateOf(ThemePreferences.isDarkModeEnabled(context)) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    
    // Theme mode state (0 = System, 1 = Light, 2 = Dark)
    var themeMode by remember { mutableStateOf(
        if (ThemePreferences.isDarkModeEnabled(context)) 2 else 1
    ) }
    
    // Expandable sections state
    var expandedPrivacy by remember { mutableStateOf(false) }
    var expandedTerms by remember { mutableStateOf(false) }
    var expandedAbout by remember { mutableStateOf(false) }

    // Load user's reports for statistics
    LaunchedEffect(user?.email) {
        // Check if we need to reload data
        if (user?.email != ProfileDataCache.lastCachedEmail || ProfileDataCache.isInitialLoad) {
            scope.launch {
                val result = GoogleSheetsManager.fetchReportsFromSheet()
                val filteredReports = result.getOrNull()?.filter { 
                    it.reporterEmail.equals(user?.email, ignoreCase = true) 
                } ?: emptyList()
                
                // Update cache
                userReports = filteredReports
                ProfileDataCache.cachedUserReports = filteredReports
                ProfileDataCache.lastCachedEmail = user?.email
                ProfileDataCache.isInitialLoad = false
            }
        } else {
            // Use cached data
            userReports = ProfileDataCache.cachedUserReports
        }
    }

    val userStats = remember(userReports) {
        mapOf(
            "total" to userReports.size,
            "open" to userReports.count { it.status.equals("Open", ignoreCase = true) },
            "closed" to userReports.count { it.status.equals("Closed", ignoreCase = true) },
            "high" to userReports.count { it.riskCategory.equals("High", ignoreCase = true) }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        // Header Section with Gradient Background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            // Gradient Background
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
            ) {}
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Avatar
                Surface(
                    modifier = Modifier.size(80.dp),
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    tonalElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = ((userProfile["displayName"] as? String) ?: user?.displayName ?: "U")
                                .take(2).uppercase(),
                            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = (userProfile["displayName"] as? String) ?: user?.displayName ?: "User",
                    style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer
                )
                
                Text(
                    text = user?.email ?: "No email",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
            
            // Edit button in top right
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                IconButton(
                    onClick = { showUpdateDialog = true },
                    modifier = Modifier
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit Profile",
                        tint = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Stats Cards Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "My Activity",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileStatCard(
                    title = "Total Reports",
                    value = userStats["total"].toString(),
                    icon = Icons.Filled.AddCircle,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                ProfileStatCard(
                    title = "Open",
                    value = userStats["open"].toString(),
                    icon = Icons.Filled.Error,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileStatCard(
                    title = "Closed",
                    value = userStats["closed"].toString(),
                    icon = Icons.Filled.CheckCircle,
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f)
                )
                ProfileStatCard(
                    title = "High Risk",
                    value = userStats["high"].toString(),
                    icon = Icons.Filled.Error,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Account Information Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Account Information",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            ProfileInfoCard(
                icon = Icons.Filled.Person,
                label = "Full Name",
                value = (userProfile["displayName"] as? String) ?: user?.displayName ?: "Not set"
            )
            
            ProfileInfoCard(
                icon = Icons.Filled.Email,
                label = "Email Address",
                value = user?.email ?: "Not set"
            )
            
            ProfileInfoCard(
                icon = Icons.Filled.Business,
                label = "Department",
                value = (userProfile["department"] as? String) ?: "Not set"
            )
            
            ProfileInfoCard(
                icon = Icons.Filled.CalendarToday,
                label = "Member Since",
                value = user?.metadata?.creationTimestamp?.let {
                    val date = java.util.Date(it)
                    java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault()).format(date)
                } ?: "Not available"
            )
        }

        // Settings Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Settings",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // Theme Selector Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = null,
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "App Theme",
                                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = when (themeMode) {
                                    0 -> "Follow System"
                                    1 -> "Light Mode"
                                    2 -> "Dark Mode"
                                    else -> "Light Mode"
                                },
                                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Theme Options
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeOptionButton(
                            icon = Icons.Filled.Brightness4,
                            label = "System",
                            selected = themeMode == 0,
                            onClick = {
                                themeMode = 0
                                val isSystemDark = (context.resources.configuration.uiMode and 
                                    android.content.res.Configuration.UI_MODE_NIGHT_MASK) == 
                                    android.content.res.Configuration.UI_MODE_NIGHT_YES
                                onThemeChange(isSystemDark)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        
                        ThemeOptionButton(
                            icon = Icons.Filled.LightMode,
                            label = "Light",
                            selected = themeMode == 1,
                            onClick = {
                                themeMode = 1
                                onThemeChange(false)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        
                        ThemeOptionButton(
                            icon = Icons.Filled.DarkMode,
                            label = "Dark",
                            selected = themeMode == 2,
                            onClick = {
                                themeMode = 2
                                onThemeChange(true)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            
            // Notifications Setting
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Notifications",
                                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Push notifications enabled",
                                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = true,
                        onCheckedChange = { },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                            checkedTrackColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
            
            // Language Setting
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { },
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = null,
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Language",
                                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "English (United States)",
                                style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        
        // Achievement Badges Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Achievements",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AchievementBadge(
                    icon = "🏆",
                    title = "First Report",
                    description = "Submitted your first safety report",
                    unlocked = userStats["total"] ?: 0 > 0,
                    modifier = Modifier.weight(1f)
                )
                
                AchievementBadge(
                    icon = "⚡",
                    title = "Quick Responder",
                    description = "10 reports submitted",
                    progress = ((userStats["total"] ?: 0) / 10f).coerceAtMost(1f),
                    unlocked = userStats["total"] ?: 0 >= 10,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AchievementBadge(
                    icon = "🎯",
                    title = "Problem Solver",
                    description = "20 closed reports",
                    progress = ((userStats["closed"] ?: 0) / 20f).coerceAtMost(1f),
                    unlocked = userStats["closed"] ?: 0 >= 20,
                    modifier = Modifier.weight(1f)
                )
                
                AchievementBadge(
                    icon = "🛡️",
                    title = "Safety Champion",
                    description = "50 reports submitted",
                    progress = ((userStats["total"] ?: 0) / 50f).coerceAtMost(1f),
                    unlocked = userStats["total"] ?: 0 >= 50,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Logout Button
        OutlinedButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(56.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = androidx.compose.material3.MaterialTheme.colorScheme.error
            ),
            border = BorderStroke(1.5.dp, androidx.compose.material3.MaterialTheme.colorScheme.error)
        ) {
            Icon(
                imageVector = Icons.Filled.Logout,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Sign Out",
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Privacy & Info Section with Expandable Buttons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Legal & Info",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Privacy Policy Button & Expandable Content
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedPrivacy = !expandedPrivacy }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Policy,
                                contentDescription = null,
                                tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Privacy Policy",
                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = if (expandedPrivacy) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    if (expandedPrivacy) {
                        HorizontalDivider()
                        Text(
                            text = "NKora respects your privacy and is committed to protecting your personal information. This Privacy Policy explains how we collect, use, and safeguard information when you use our applications.\n\n" +
                                    "1. Information We Collect\n" +
                                    "NKora apps may collect the following types of information:\n" +
                                    "• Basic user-provided information (such as name or email, if required by the app)\n" +
                                    "• App usage data for performance and improvement\n" +
                                    "• Images or files uploaded by users within the app (only when required for app functionality)\n" +
                                    "We do not collect sensitive personal data unless explicitly required and clearly communicated.\n\n" +
                                    "2. How We Use Information\n" +
                                    "Information collected is used only to:\n" +
                                    "• Provide and improve app functionality\n" +
                                    "• Enhance user experience\n" +
                                    "• Fix bugs and improve performance\n" +
                                    "• Ensure app security and reliability\n\n" +
                                    "3. Data Storage and Security\n" +
                                    "We take reasonable measures to protect your data using industry-standard security practices. Data is stored only as long as necessary for app functionality.\n\n" +
                                    "4. Third-Party Services\n" +
                                    "NKora apps may use trusted third-party services (such as Google services) that may collect information in accordance with their own privacy policies. NKora is not responsible for how third-party services handle user data.\n\n" +
                                    "5. Data Sharing\n" +
                                    "We do not sell, trade, or rent users' personal data to third parties.\n\n" +
                                    "6. Children's Privacy\n" +
                                    "NKora apps are not intended for children under the age of 13. We do not knowingly collect personal information from children.\n\n" +
                                    "7. Changes to This Policy\n" +
                                    "This Privacy Policy may be updated from time to time. Any changes will be reflected within the app or on the Play Store listing.\n\n" +
                                    "8. Contact Us\n" +
                                    "If you have any questions regarding this Privacy Policy, you may contact us through the app's official contact details.",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            // Terms & Conditions Button & Expandable Content
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedTerms = !expandedTerms }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Description,
                                contentDescription = null,
                                tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Terms & Conditions",
                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = if (expandedTerms) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    if (expandedTerms) {
                        HorizontalDivider()
                        Text(
                            text = "By downloading or using NKora applications, you agree to the following terms and conditions.\n\n" +
                                    "1. Use of the App\n" +
                                    "You agree to use the app only for lawful purposes and in a manner that does not violate any applicable laws or regulations.\n\n" +
                                    "2. Intellectual Property\n" +
                                    "All content, design elements, logos, and trademarks used in NKora apps are the property of NKora unless otherwise stated. Unauthorized use is prohibited.\n\n" +
                                    "3. User Responsibilities\n" +
                                    "You are responsible for:\n" +
                                    "• Maintaining the confidentiality of your data\n" +
                                    "• Ensuring the accuracy of information you provide\n" +
                                    "• Using the app responsibly\n\n" +
                                    "4. App Availability\n" +
                                    "NKora does not guarantee uninterrupted access to the app. Features may be updated, modified, or discontinued without prior notice.\n\n" +
                                    "5. Limitation of Liability\n" +
                                    "NKora shall not be liable for any direct or indirect damages resulting from the use or inability to use the app.\n\n" +
                                    "6. Third-Party Links\n" +
                                    "The app may contain links or integrations with third-party services. NKora is not responsible for the content or practices of these services.\n\n" +
                                    "7. Termination\n" +
                                    "NKora reserves the right to suspend or terminate access to the app if these terms are violated.\n\n" +
                                    "8. Changes to Terms\n" +
                                    "Terms and Conditions may be updated at any time. Continued use of the app indicates acceptance of the updated terms.",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            // About Button & Expandable Content
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedAbout = !expandedAbout }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = null,
                                tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "About This App",
                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = if (expandedAbout) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    if (expandedAbout) {
                        HorizontalDivider()
                        Text(
                            text = "This app is developed by NKora, a digital innovation brand focused on creating reliable and user-friendly applications.\n\n" +
                                    "Our goal is to transform ideas into impactful digital solutions that improve productivity, safety, and everyday workflows.\n\n" +
                                    "Each NKora app is designed with:\n" +
                                    "• Simplicity and ease of use\n" +
                                    "• Performance and reliability\n" +
                                    "• Real-world usability\n\n" +
                                    "NKora — Ideas to Impact",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Footer
        Text(
            text = "© Designed and Developed by NKora - 2026",
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
    }

    // Logout Confirmation Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Logout,
                    contentDescription = null,
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Sign Out?",
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to sign out? You'll need to log in again to access your reports.",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Sign Out")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Update Profile Dialog
    if (showUpdateDialog) {
        UpdateProfileDialog(
            currentName = (userProfile["displayName"] as? String) ?: user?.displayName ?: "",
            currentDepartment = (userProfile["department"] as? String) ?: "",
            isLoading = authViewModel.isLoading,
            onDismiss = { showUpdateDialog = false },
            onUpdate = { name, department ->
                authViewModel.updateProfile(name, department) {
                    showUpdateDialog = false
                }
            }
        )
    }
}

@Composable
private fun UpdateProfileDialog(
    currentName: String,
    currentDepartment: String,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onUpdate: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var department by remember { mutableStateOf(currentDepartment) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Update Profile",
                style = androidx.compose.material3.MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    singleLine = true
                )

                OutlinedTextField(
                    value = department,
                    onValueChange = { department = it },
                    label = { Text("Department") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading,
                    singleLine = true,
                    placeholder = { Text("e.g., Operations, Maintenance") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onUpdate(name, department)
                    }
                },
                enabled = !isLoading && name.isNotBlank()
            ) {
                if (isLoading) {
                    Text("Updating...")
                } else {
                    Text("Update")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ProfileStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(110.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = value,
                    style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    maxLines = 1
                )
                Text(
                    text = title,
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
private fun ProfileInfoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = title,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = null,
                tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(180f)
            )
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun ReviewReportScreen(
    findingType: String,
    riskCategory: String,
    siteDepartment: String,
    siteLocation: String,
    agencyContractor: String,
    responsibleDept: String,
    findingDescription: String,
    actionRecommended: String,
    photoUri: Uri?,
    isSaving: Boolean = false,
    onScreenshotCaptured: (Bitmap) -> Unit = {},
    onSubmit: () -> Unit,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var captureScreenshot by remember { mutableStateOf(false) }
    
    // Capture screenshot when requested
    LaunchedEffect(captureScreenshot) {
        if (captureScreenshot) {
            try {
                // Find the root view
                val activity = context as? android.app.Activity
                val rootView = activity?.window?.decorView?.rootView
                if (rootView != null) {
                    val bitmap = Bitmap.createBitmap(
                        rootView.width,
                        rootView.height,
                        Bitmap.Config.ARGB_8888
                    )
                    val canvas = android.graphics.Canvas(bitmap)
                    rootView.draw(canvas)
                    onScreenshotCaptured(bitmap)
                    android.util.Log.d("ReviewScreen", "Screenshot captured successfully")
                }
            } catch (e: Exception) {
                android.util.Log.e("ReviewScreen", "Error capturing screenshot", e)
            }
            captureScreenshot = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 80.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Review Report",
            style = androidx.compose.material3.MaterialTheme.typography.headlineLarge
        )

        // Summary of all details
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ReviewRow("Finding Type", findingType)
                ReviewRow("Risk Category", riskCategory)
                ReviewRow("Site Department", siteDepartment)
                ReviewRow("Site Location", siteLocation)
                ReviewRow("Agency/Contractor", agencyContractor)
                ReviewRow("Responsible Department", responsibleDept)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Finding Description", fontWeight = FontWeight.Bold)
                Text(findingDescription, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text("Action Recommended", fontWeight = FontWeight.Bold)
                Text(actionRecommended, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
            }
        }

        if (photoUri != null) {
            Text("Visual Proof", fontWeight = FontWeight.Bold)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                AsyncImage(
                    model = photoUri,
                    contentDescription = "Report photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(
                onClick = onBack,
                modifier = Modifier.weight(1f),
                enabled = !isSaving
            ) {
                Text("Back")
            }

            Button(
                onClick = {
                    // Capture screenshot first, then submit
                    captureScreenshot = true
                    scope.launch {
                        delay(100) // Small delay to ensure screenshot is captured
                        onSubmit()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                enabled = !isSaving
            ) {
                if (isSaving) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Submit Report")
                }
            }
        }
    }
}

@Composable
private fun ReviewRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f).padding(start = 8.dp)
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ShareReportScreen(
    report: SafetyReport,
    localPhotoUri: Uri?,
    onClose: () -> Unit
) {
    android.util.Log.d("ShareReportScreen", "ShareReportScreen composable entered with reportId: ${report.id}")
    val context = androidx.compose.ui.platform.LocalContext.current
    var isSharingInProgress by remember { mutableStateOf(false) }
    var generatedImageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val scope = rememberCoroutineScope()
    var proofImageBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    LaunchedEffect(report.id, localPhotoUri) {
        proofImageBitmap = ShareReportManager.loadProofImage(context, report, localPhotoUri)
    }
    
    android.util.Log.d("ShareReportScreen", "Context acquired: $context")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Share Report") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Success Message
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                color = Color(0xFFE8F5E9)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "✓ Report Submitted Successfully!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFF2E7D32)
                    )
                    Text(
                        text = "Your safety report has been saved and synced to Google Sheets.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF558B2F)
                    )
                    Text(
                        text = "Report ID: #${report.id}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF558B2F)
                    )
                }
            }

            // Report Details Preview
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp)),
                color = Color(0xFFF5F5F5),
                border = BorderStroke(1.dp, Color(0xFFE0E0E0))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Report Details",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    ShareDetailRow("Location", report.siteLocation)
                    ShareDetailRow("Finding Type", report.findingType)
                    ShareDetailRow("Severity", report.riskCategory)
                    ShareDetailRow("Department", report.siteDepartment)
                    ShareDetailRow("Status", report.status)
                    ShareDetailRow("Reporter", report.reporterName)

                    val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    ShareDetailRow("Submitted", dateFormat.format(report.createdAt))
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Share Options
            Text(
                text = "Share Report As",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            // WhatsApp Share
            Button(
                onClick = {
                    isSharingInProgress = true
                    android.util.Log.d("ShareReportScreen", "WhatsApp share button clicked for report: ${report.id}")
                    scope.launch {
                        try {
                            android.util.Log.d("ShareReportScreen", "Starting bitmap generation...")
                            val bitmap = ShareReportManager.generateSimpleReportImage(
                                context = context,
                                report = report,
                                proofImageBitmap = proofImageBitmap
                            )
                            android.util.Log.d("ShareReportScreen", "Bitmap generated, saving to file...")
                            val uri = ShareReportManager.saveBitmapToFile(
                                context,
                                bitmap,
                                "report_${report.id}.jpg"
                            )
                            android.util.Log.d("ShareReportScreen", "File saved with URI: $uri")
                            if (uri != null) {
                                android.util.Log.d("ShareReportScreen", "Launching WhatsApp share intent...")
                                ShareReportManager.shareViaWhatsApp(context, uri, report.id, report)
                                generatedImageUri = uri
                                android.util.Log.d("ShareReportScreen", "Share intent launched")
                            } else {
                                android.util.Log.e("ShareReportScreen", "Failed to save bitmap - URI is null")
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("ShareReportScreen", "Error in share process", e)
                            e.printStackTrace()
                        }
                        isSharingInProgress = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = !isSharingInProgress,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF25D366)
                )
            ) {
                if (isSharingInProgress) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        painter = rememberVectorPainter(Icons.Default.Share),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share via WhatsApp (Image + Details)")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF6F00)
                )
            ) {
                Text("Done & Return Home")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ShareDetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF757575)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF212121),
            modifier = Modifier.padding(top = 2.dp)
        )
        HorizontalDivider(
            modifier = Modifier.padding(top = 8.dp),
            color = Color(0xFFEEEEEE),
            thickness = 0.5.dp
        )
    }
}

private fun showSimpleShare(context: Context, message: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    context.startActivity(Intent.createChooser(intent, "Share Report"))
}

