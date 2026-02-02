package com.example.safetyreport

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.Modifier
import androidx.compose.runtime.*
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.safetyreport.services.ReportSyncWorker
import com.example.safetyreport.ui.theme.SafetyReportTheme
import com.google.firebase.FirebaseApp
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Install Splash Screen API (Android 12+)
        val splashScreen = installSplashScreen()
        
        super.onCreate(savedInstanceState)
        
        // Enable Edge-to-Edge UI (immersive display)
        enableEdgeToEdge()
        
        // For older Android versions, manually set window flags
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
        }
        
        // Make status bar transparent
        window.statusBarColor = Color.TRANSPARENT
        
        // Hide the action bar/title bar
        actionBar?.hide()
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        
        // Initialize Credentials Manager for saved login details
        CredentialsManager.init(this)
        
        // Initialize ViewedReportsCache for badge tracking
        ViewedReportsCache.init(this)
        
        // Initialize notification channels
        NotificationManager.createNotificationChannels(this)
        
        // Set up background sync worker (runs every 15 minutes)
        setupBackgroundSync()
        
        setContent {
            var darkTheme by remember { mutableStateOf(ThemePreferences.isDarkModeEnabled(this)) }
            var showSplash by remember { mutableStateOf(true) }
            
            // Update status bar icon colors based on theme
            LaunchedEffect(darkTheme) {
                val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
                // Set status bar icons to dark (for light theme) or light (for dark theme)
                windowInsetsController.isAppearanceLightStatusBars = !darkTheme
            }
            
            // Keep splash screen visible while loading
            splashScreen.setKeepOnScreenCondition { showSplash && AppLoadingCache.isLoading }
            
            SafetyReportTheme(darkTheme = darkTheme) {
                Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                    val authViewModel = remember { AuthViewModel() }
                    var showSignUp by remember { mutableStateOf(false) }
                    
                    if (showSplash) {
                        // Show splash screen with data loading
                        SplashScreen(
                            authViewModel = authViewModel,
                            onLoadingComplete = {
                                showSplash = false
                            }
                        )
                    } else if (authViewModel.isLoggedIn) {
                        // Show welcome screen if user just logged in
                        if (authViewModel.showWelcomeScreen) {
                            val userName = (authViewModel.userProfile["displayName"] as? String) ?: authViewModel.currentUser?.displayName ?: "User"
                            val userDepartment = (authViewModel.userProfile["department"] as? String) ?: ""
                            
                            WelcomeScreen(
                                userName = userName,
                                userDepartment = userDepartment,
                                onContinue = {
                                    authViewModel.showWelcomeScreen = false
                                }
                            )
                        } else {
                            HomeScaffold(
                                authViewModel = authViewModel,
                                onThemeChange = { enabled ->
                                    ThemePreferences.setDarkModeEnabled(this@MainActivity, enabled)
                                    darkTheme = enabled
                                }
                            )
                        }
                    } else {
                        if (showSignUp) {
                            SignUpScreen(
                                viewModel = authViewModel,
                                onSignUpSuccess = { /* Navigate to dashboard */ },
                                onNavigateToLogin = { showSignUp = false }
                            )
                        } else {
                            LoginScreen(
                                viewModel = authViewModel,
                                onLoginSuccess = { /* Navigate to dashboard */ },
                                onNavigateToSignUp = { showSignUp = true }
                            )
                        }
                    }
                }
            }
        }
    }
    
    private fun setupBackgroundSync() {
        // Create a periodic work request for report sync (every 15 minutes)
        val syncRequest = PeriodicWorkRequestBuilder<ReportSyncWorker>(
            15,
            TimeUnit.MINUTES
        ).build()
        
        // Enqueue the work
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "report_sync",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }
}
