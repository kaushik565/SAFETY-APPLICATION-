package com.example.safetyreport.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// Standardized Risk Level Colors
val RiskHighColor = Color(0xFFF44336)      // Red
val RiskMediumColor = Color(0xFFFF9800)    // Orange
val RiskLowColor = Color(0xFF4CAF50)       // Green
val SafetyGreen = Color(0xFF43A047)        // Safe state
val WarningAmber = Color(0xFFFFA726)       // Warning

// Semantic Colors
val SuccessColor = Color(0xFF4CAF50)       // Success state
val SuccessGreen = Color(0xFF4CAF50)       // Alias for SuccessColor
val InfoColor = Color(0xFF2196F3)          // Information
val WarningColor = Color(0xFFFF9800)       // Warning state
val CriticalColor = Color(0xFFD32F2F)      // Critical/Danger

// State Colors for Report Status
val DraftColor = Color(0xFF9E9E9E)         // Draft reports
val PendingColor = Color(0xFFFFB300)       // Pending review
val InProgressColor = Color(0xFF039BE5)    // In progress
val ResolvedColor = Color(0xFF43A047)      // Resolved/Closed

// Glassmorphism Colors
val GlassBackground = Color(0x80FFFFFF)     // Semi-transparent white
val GlassDark = Color(0x40000000)           // Semi-transparent black

// Standardized Spacing (Material 3 - 4dp increments)
object Spacing {
    val ExtraSmall = 4.dp
    val Small = 8.dp
    val Medium = 12.dp
    val Large = 16.dp
    val ExtraLarge = 20.dp
    val ExtraExtraLarge = 24.dp
    val Huge = 32.dp
}

// Standardized Elevation
object Elevation {
    val None = 0.dp
    val Small = 1.dp
    val Medium = 2.dp
    val Large = 4.dp
}

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFE53935),           // Safety Red (more vibrant)
    secondary = Color(0xFFFFA726),         // Warning Orange
    tertiary = Color(0xFF43A047),          // Safe Green
    background = Color(0xFFFAFAFA),
    surface = Color(0xFFFFFFFF),
    error = RiskHighColor,
    onPrimary = Color.White,
    onSecondary = Color(0xFF1C1B1F),
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFF49454F)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFEF5350),           // Lighter safety red for dark mode
    secondary = Color(0xFFFFB74D),         // Lighter orange
    tertiary = Color(0xFF66BB6A),          // Lighter green
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    error = Color(0xFFEF5350),
    onPrimary = Color(0xFF1C1B1F),
    onSecondary = Color(0xFF1C1B1F),
    onTertiary = Color(0xFF1C1B1F),
    onBackground = Color(0xFFE6E1E5),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF2B2B2B),
    onSurfaceVariant = Color(0xFFCAC4D0)
)

@Composable
fun SafetyReportTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true, // Enable Material You dynamic colors
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // Material You Dynamic Colors (Android 12+)
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        // Fallback to static color schemes
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
