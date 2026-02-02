package com.example.safetyreport

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.safetyreport.departmentList
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
    var isLoggedIn by mutableStateOf(false)
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var currentUser by mutableStateOf(FirebaseAuthManager.currentUser)
    var userProfile by mutableStateOf<Map<String, Any>>(emptyMap())
    var savedAccounts by mutableStateOf<Set<String>>(emptySet())
    var lastEmail by mutableStateOf<String?>(null)
    var showWelcomeScreen by mutableStateOf(false)

    init {
        currentUser = FirebaseAuthManager.currentUser
        isLoggedIn = currentUser != null
        if (isLoggedIn) {
            loadUserProfile()
        }
        // Load saved accounts
        savedAccounts = CredentialsManager.getSavedEmails()
        lastEmail = CredentialsManager.getLastEmail()
    }

    private fun loadUserProfile() {
        currentUser?.uid?.let { uid ->
            viewModelScope.launch {
                FirestoreManager.getUserProfile(uid).onSuccess { profile ->
                    userProfile = profile
                }
            }
        }
    }

    fun updateProfile(displayName: String, department: String, onSuccess: () -> Unit) {
        currentUser?.uid?.let { uid ->
            isLoading = true
            errorMessage = null
            viewModelScope.launch {
                val result = FirestoreManager.updateUserProfile(uid, displayName, department)
                isLoading = false
                
                result.onSuccess {
                    loadUserProfile()
                    onSuccess()
                }.onFailure { exception ->
                    errorMessage = exception.message ?: "Failed to update profile"
                }
            }
        }
    }

    fun login(email: String, password: String, rememberMe: Boolean = true) {
        if (email.isEmpty() || password.isEmpty()) {
            errorMessage = "Email and password cannot be empty"
            return
        }

        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            val result = FirebaseAuthManager.login(email, password)
            isLoading = false

            result.onSuccess { user ->
                currentUser = user
                isLoggedIn = true
                
                // Save credentials if remember me is checked
                if (rememberMe) {
                    CredentialsManager.saveCredentials(email, password)
                    savedAccounts = CredentialsManager.getSavedEmails()
                    lastEmail = email
                }
                
                loadUserProfile()
                // Show welcome screen after a short delay
                showWelcomeScreen = true
            }.onFailure { exception ->
                errorMessage = exception.message ?: "Login failed"
            }
        }
    }

    fun loginWithSavedEmail(email: String) {
        val savedPassword = CredentialsManager.getSavedPassword(email)
        if (savedPassword != null) {
            login(email, savedPassword, rememberMe = true)
        } else {
            errorMessage = "No saved password for this email"
        }
    }

    fun forgetAccount(email: String) {
        CredentialsManager.deleteCredentials(email)
        savedAccounts = CredentialsManager.getSavedEmails()
        if (lastEmail == email) {
            lastEmail = null
        }
    }

    fun register(email: String, password: String, confirmPassword: String, displayName: String = "", department: String = "") {
        when {
            email.isEmpty() || password.isEmpty() -> {
                errorMessage = "Email and password cannot be empty"
            }
            password != confirmPassword -> {
                errorMessage = "Passwords do not match"
            }
            password.length < 6 -> {
                errorMessage = "Password must be at least 6 characters"
            }
            displayName.isEmpty() -> {
                errorMessage = "Name cannot be empty"
            }
            department.isEmpty() -> {
                errorMessage = "Department cannot be empty"
            }
            else -> {
                isLoading = true
                errorMessage = null

                viewModelScope.launch {
                    val result = FirebaseAuthManager.register(email, password)
                    isLoading = false

                    result.onSuccess { user ->
                        val profileResult = FirestoreManager.createUserProfile(
                            uid = user.uid,
                            email = email,
                            displayName = displayName,
                            department = department
                        )
                        profileResult.onSuccess {
                            currentUser = user
                            isLoggedIn = true
                            loadUserProfile()
                        }.onFailure { exception ->
                            errorMessage = exception.message ?: "Failed to save user profile"
                            FirebaseAuthManager.logout()
                        }
                    }.onFailure { exception ->
                        errorMessage = exception.message ?: "Registration failed"
                    }
                }
            }
        }
    }

    fun logout() {
        FirebaseAuthManager.logout()
        currentUser = null
        isLoggedIn = false
        userProfile = emptyMap()
        // Don't clear saved accounts on logout - they should persist
    }

    fun resetPassword(email: String) {
        if (email.isEmpty()) {
            errorMessage = "Email cannot be empty"
            return
        }

        isLoading = true
        viewModelScope.launch {
            val result = FirebaseAuthManager.resetPassword(email)
            isLoading = false

            result.onSuccess {
                errorMessage = "Password reset email sent"
            }.onFailure { exception ->
                errorMessage = exception.message ?: "Failed to send reset email"
            }
        }
    }

    /**
     * Reset password with email and name verification
     */
    fun resetPasswordWithVerification(
        email: String,
        displayName: String,
        newPassword: String,
        onSuccess: () -> Unit
    ) {
        if (email.isEmpty() || displayName.isEmpty()) {
            errorMessage = "Email and name are required"
            return
        }

        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            // Step 1: Verify user identity in Firestore
            val verifyResult = FirestoreManager.verifyUserIdentity(email, displayName)
            
            if (verifyResult.isFailure) {
                isLoading = false
                errorMessage = verifyResult.exceptionOrNull()?.message ?: "Verification failed"
                return@launch
            }
            
            // Step 2: Send password reset email
            val resetResult = FirebaseAuthManager.resetPassword(email)
            isLoading = false

            resetResult.onSuccess {
                errorMessage = "Verification successful! Password reset email sent to $email. Please check your inbox."
                onSuccess()
            }.onFailure { exception ->
                errorMessage = exception.message ?: "Failed to send reset email"
            }
        }
    }
}

@Composable
fun LoginScreen(
    viewModel: AuthViewModel, 
    onLoginSuccess: () -> Unit,
    onNavigateToSignUp: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    var showSavedAccounts by remember { mutableStateOf(viewModel.savedAccounts.isNotEmpty()) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    var screenVisible by remember { mutableStateOf(false) }
    val screenAlpha by animateFloatAsState(
        targetValue = if (screenVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "screenAlpha"
    )

    val logoPulse = rememberInfiniteTransition(label = "logoPulse")
    val logoScale by logoPulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoScale"
    )

    LaunchedEffect(Unit) {
        screenVisible = true
        // Auto-fill last used email
        val lastEmail = viewModel.lastEmail
        if (!lastEmail.isNullOrEmpty()) {
            email = lastEmail
            password = CredentialsManager.getSavedPassword(lastEmail) ?: ""
        }
    }

    if (viewModel.isLoggedIn) {
        onLoginSuccess()
    }

    if (showSavedAccounts && viewModel.savedAccounts.isNotEmpty()) {
        // Show saved accounts screen (Instagram style)
        SavedAccountsScreen(
            savedAccounts = viewModel.savedAccounts,
            onSelectAccount = { selectedEmail ->
                viewModel.loginWithSavedEmail(selectedEmail)
            },
            onForgotAccount = { emailToForget ->
                viewModel.forgetAccount(emailToForget)
            },
            onLoginDifferentAccount = {
                showSavedAccounts = false
                email = ""
                password = ""
            },
            isLoading = viewModel.isLoading,
            errorMessage = viewModel.errorMessage,
            onNavigateToSignUp = onNavigateToSignUp
        )
    } else {
        // Show login form
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .graphicsLayer(alpha = screenAlpha),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.mipmap.ic_launcher),
                contentDescription = "App Logo",
                modifier = Modifier
                    .size(140.dp)
                    .graphicsLayer(
                        scaleX = logoScale,
                        scaleY = logoScale
                    )
                    .padding(bottom = 16.dp)
            )

            Text(
                text = "Safety Report App",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                singleLine = true,
                visualTransformation = if (showPassword) {
                    PasswordVisualTransformation()
                } else {
                    PasswordVisualTransformation()
                }
            )

            // Remember Me checkbox
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it },
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = "Remember me (Save login details)",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            AnimatedVisibility(
                visible = viewModel.errorMessage != null,
                enter = fadeIn(animationSpec = tween(200)),
                exit = fadeOut(animationSpec = tween(200))
            ) {
                Text(
                    text = viewModel.errorMessage ?: "",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            Button(
                onClick = { viewModel.login(email, password, rememberMe) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = !viewModel.isLoading
            ) {
                if (viewModel.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Login")
                }
            }

            // Forgot Password Button
            TextButton(
                onClick = { showForgotPasswordDialog = true },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    "Forgot Password?",
                    color = MaterialTheme.colorScheme.primary
                )
            }

            TextButton(
                onClick = onNavigateToSignUp,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Don't have an account? Sign Up")
            }
        }
    }

    // Forgot Password Dialog
    if (showForgotPasswordDialog) {
        ForgotPasswordDialog(
            viewModel = viewModel,
            onDismiss = { showForgotPasswordDialog = false }
        )
    }
}

@Composable
fun ForgotPasswordDialog(
    viewModel: AuthViewModel,
    onDismiss: () -> Unit
) {
    var resetEmail by remember { mutableStateOf("") }
    var resetName by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Reset Password",
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close"
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (showSuccess) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "✓ Verification Successful!",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = viewModel.errorMessage ?: "Password reset email has been sent to your email address.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Enter your email and name to verify your identity",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { 
                            resetEmail = it
                            localError = null
                        },
                        label = { Text("Email Address *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !viewModel.isLoading
                    )

                    OutlinedTextField(
                        value = resetName,
                        onValueChange = { 
                            resetName = it
                            localError = null
                        },
                        label = { Text("Full Name *") },
                        placeholder = { Text("Enter name as registered") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !viewModel.isLoading
                    )

                    // Show error message if any
                    if (localError != null || viewModel.errorMessage != null) {
                        val errorMsg = localError ?: viewModel.errorMessage
                        if (errorMsg?.contains("successful", ignoreCase = true) != true) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Text(
                                    text = errorMsg ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "ℹ️ Important:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "• Enter the email you used to register\n" +
                                       "• Enter your full name exactly as registered\n" +
                                       "• You'll receive a password reset link via email",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (showSuccess) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close")
                }
            } else {
                Button(
                    onClick = {
                        if (resetEmail.isEmpty() || resetName.isEmpty()) {
                            localError = "Please fill in all fields"
                            return@Button
                        }

                        viewModel.resetPasswordWithVerification(
                            email = resetEmail.trim(),
                            displayName = resetName.trim(),
                            newPassword = "temporary" // Not used in this flow
                        ) {
                            showSuccess = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !viewModel.isLoading
                ) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Verify & Reset Password")
                    }
                }
            }
        },
        dismissButton = {
            if (!showSuccess) {
                TextButton(
                    onClick = onDismiss,
                    enabled = !viewModel.isLoading
                ) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
fun SavedAccountsScreen(
    savedAccounts: Set<String>,
    onSelectAccount: (String) -> Unit,
    onForgotAccount: (String) -> Unit,
    onLoginDifferentAccount: () -> Unit,
    isLoading: Boolean,
    errorMessage: String?,
    onNavigateToSignUp: () -> Unit
) {
    var screenVisible by remember { mutableStateOf(false) }
    val screenAlpha by animateFloatAsState(
        targetValue = if (screenVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "screenAlpha"
    )

    LaunchedEffect(Unit) {
        screenVisible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .graphicsLayer(alpha = screenAlpha),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.mipmap.ic_launcher),
            contentDescription = "App Logo",
            modifier = Modifier
                .size(100.dp)
                .padding(bottom = 16.dp)
        )

        Text(
            text = "Select Account",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Show saved accounts
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            savedAccounts.forEach { email ->
                SavedAccountCard(
                    email = email,
                    isLoading = isLoading,
                    onSelect = { onSelectAccount(email) },
                    onForget = { onForgotAccount(email) }
                )
            }
        }

        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn(animationSpec = tween(200)),
            exit = fadeOut(animationSpec = tween(200))
        ) {
            Text(
                text = errorMessage ?: "",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Button(
            onClick = onLoginDifferentAccount,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text("Login with Different Account")
        }

        TextButton(
            onClick = onNavigateToSignUp,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Don't have an account? Sign Up")
        }
    }
}

@Composable
fun SavedAccountCard(
    email: String,
    isLoading: Boolean,
    onSelect: () -> Unit,
    onForget: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = !isLoading) { onSelect() }
            ) {
                Text(
                    text = email,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "Tap to login",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onForget,
                enabled = !isLoading,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Remove account",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    viewModel: AuthViewModel,
    onSignUpSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var deptExpanded by remember { mutableStateOf(false) }
    var deptSuggestions by remember { mutableStateOf(departmentList) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var screenVisible by remember { mutableStateOf(false) }
    val screenAlpha by animateFloatAsState(
        targetValue = if (screenVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "signupScreenAlpha"
    )

    val logoPulse = rememberInfiniteTransition(label = "signupLogoPulse")
    val logoScale by logoPulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "signupLogoScale"
    )

    LaunchedEffect(Unit) {
        screenVisible = true
    }

    if (viewModel.isLoggedIn) {
        onSignUpSuccess()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .graphicsLayer(alpha = screenAlpha),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.mipmap.ic_launcher),
            contentDescription = "App Logo",
            modifier = Modifier
                .size(120.dp)
                .graphicsLayer(
                    scaleX = logoScale,
                    scaleY = logoScale
                )
                .padding(bottom = 12.dp)
        )

        Text(
            text = "Create Account",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true
        )

        ExposedDropdownMenuBox(
            expanded = deptExpanded,
            onExpandedChange = { deptExpanded = !deptExpanded }
        ) {
            OutlinedTextField(
                value = department,
                onValueChange = { value ->
                    department = value
                    deptSuggestions = if (value.isBlank()) {
                        departmentList
                    } else {
                        departmentList.filter { it.startsWith(value, ignoreCase = true) }
                    }
                    deptExpanded = true
                },
                label = { Text("Department") },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                singleLine = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
            )

            ExposedDropdownMenu(
                expanded = deptExpanded,
                onDismissRequest = { deptExpanded = false }
            ) {
                deptSuggestions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            department = option
                            deptExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation()
        )

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm Password") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation()
        )

        AnimatedVisibility(
            visible = viewModel.errorMessage != null,
            enter = fadeIn(animationSpec = tween(200)),
            exit = fadeOut(animationSpec = tween(200))
        ) {
            Text(
                text = viewModel.errorMessage ?: "",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Button(
            onClick = { viewModel.register(email, password, confirmPassword, name, department) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = !viewModel.isLoading
        ) {
            if (viewModel.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Sign Up")
            }
        }

        TextButton(
            onClick = onNavigateToLogin,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Already have an account? Login")
        }
    }
}
