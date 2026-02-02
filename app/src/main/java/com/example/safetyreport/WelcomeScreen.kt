package com.example.safetyreport

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun WelcomeScreen(
    userName: String,
    userDepartment: String,
    onContinue: () -> Unit
) {
    var showGreeting by remember { mutableStateOf(false) }
    var showUserDetails by remember { mutableStateOf(false) }

    val greetingAlpha by animateFloatAsState(
        targetValue = if (showGreeting) 1f else 0f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "greetingAlpha"
    )

    val detailsAlpha by animateFloatAsState(
        targetValue = if (showUserDetails) 1f else 0f,
        animationSpec = tween(durationMillis = 400, delayMillis = 200, easing = FastOutSlowInEasing),
        label = "detailsAlpha"
    )

    // Trigger animations and auto-navigate after 3 seconds
    LaunchedEffect(Unit) {
        showGreeting = true
        delay(200)
        showUserDetails = true
        delay(3000) // Wait for 3 seconds total
        onContinue()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Logo with animation
            Image(
                painter = painterResource(id = R.mipmap.ic_launcher),
                contentDescription = "App Logo",
                modifier = Modifier
                    .size(120.dp)
                    .padding(bottom = 32.dp)
                    .graphicsLayer(alpha = greetingAlpha)
            )

            // Greeting text with animation
            Text(
                text = "Hello,",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ),
                modifier = Modifier
                    .graphicsLayer(alpha = greetingAlpha)
                    .padding(bottom = 8.dp)
            )

            // User name with animation
            Text(
                text = userName.ifEmpty { "User" },
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                ),
                modifier = Modifier
                    .graphicsLayer(alpha = greetingAlpha)
                    .padding(bottom = 24.dp),
                textAlign = TextAlign.Center
            )

            // User details section
            AnimatedVisibility(
                visible = showUserDetails,
                enter = fadeIn(animationSpec = tween(600)) + expandVertically(
                    animationSpec = tween(600),
                    expandFrom = Alignment.Top
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer(alpha = detailsAlpha),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Department",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        )

                        Text(
                            text = userDepartment.ifEmpty { "Not Set" },
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
