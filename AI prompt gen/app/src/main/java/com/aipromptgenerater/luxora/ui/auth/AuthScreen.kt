package com.aipromptgenerater.luxora.ui.auth

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aipromptgenerater.luxora.ui.theme.*
import com.google.android.gms.auth.api.identity.BeginSignInRequest
import com.google.android.gms.auth.api.identity.Identity

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val oneTapClient = remember { Identity.getSignInClient(context) }
    val signInRequest = remember {
        BeginSignInRequest.builder()
            .setGoogleIdTokenRequestOptions(
                BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                    .setSupported(true)
                    .setServerClientId("114323273118-6am21rr6kmduf48hv08iag02kdjfpc2i.apps.googleusercontent.com")
                    .setFilterByAuthorizedAccounts(false)
                    .build()
            ).setAutoSelectEnabled(false).build()
    }
    val googleSignInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val credential = oneTapClient.getSignInCredentialFromIntent(result.data)
            credential.googleIdToken?.let { viewModel.signInWithGoogle(it) }
        }
    }

    LaunchedEffect(uiState.isLoggedIn) { if (uiState.isLoggedIn) onAuthSuccess() }

    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val animOffset by infiniteTransition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse), label = "bgA"
    )

    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(
                listOf(Blue10, Indigo10.copy(alpha = 0.8f), Blue20.copy(alpha = 0.6f)),
                start = Offset(0f, animOffset * 500),
                end = Offset(1000f, 1000f + animOffset * 500)
            )
        )
    ) {
        Box(Modifier.size(300.dp).offset((-80).dp, (-40).dp).clip(CircleShape).background(GradientStart.copy(alpha = 0.08f)))
        Box(Modifier.size(200.dp).align(Alignment.TopEnd).offset(60.dp, 100.dp).clip(CircleShape).background(GradientEnd.copy(alpha = 0.06f)))

        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))
            Box(Modifier.size(80.dp).clip(RoundedCornerShape(20.dp)).background(Brush.linearGradient(listOf(GradientStart, GradientEnd))), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.AutoAwesome, "Logo", tint = Color.White, modifier = Modifier.size(40.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text("AI Prompt Generator", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
            Text("App Builder", style = MaterialTheme.typography.titleMedium, color = Blue60, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(8.dp))
            Text("Generate professional development prompts\nfor your next big project", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.6f), textAlign = TextAlign.Center, lineHeight = 22.sp)
            Spacer(Modifier.height(40.dp))

            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)), elevation = CardDefaults.cardElevation(8.dp)) {
                Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(if (uiState.isSignUpMode) "Create Account" else "Welcome Back", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                    OutlinedButton(
                        onClick = {
                            oneTapClient.beginSignIn(signInRequest).addOnSuccessListener { r ->
                                googleSignInLauncher.launch(IntentSenderRequest.Builder(r.pendingIntent.intentSender).build())
                            }
                        },
                        Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Icon(Icons.Default.AccountCircle, "Google", Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("Continue with Google", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
                    }

                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        HorizontalDivider(Modifier.weight(1f)); Text("  or  ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant); HorizontalDivider(Modifier.weight(1f))
                    }

                    AnimatedVisibility(uiState.isSignUpMode) {
                        OutlinedTextField(name, { name = it }, label = { Text("Full Name") }, leadingIcon = { Icon(Icons.Outlined.Person, "Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), singleLine = true, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }))
                    }

                    OutlinedTextField(email, { email = it }, label = { Text("Email") }, leadingIcon = { Icon(Icons.Outlined.Email, "Email") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next), keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }))
                    OutlinedTextField(password, { password = it }, label = { Text("Password") }, leadingIcon = { Icon(Icons.Outlined.Lock, "Password") }, trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, "Toggle") } }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), singleLine = true, visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }))

                    if (!uiState.isSignUpMode) TextButton(onClick = { viewModel.resetPassword(email) }, Modifier.align(Alignment.End)) { Text("Forgot Password?", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }

                    uiState.error?.let { error ->
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), shape = RoundedCornerShape(12.dp)) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { Icon(Icons.Default.ErrorOutline, "Error", tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(18.dp)); Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f)) }
                        }
                    }

                    Button(onClick = { if (uiState.isSignUpMode) viewModel.signUpWithEmail(email, password, name) else viewModel.signInWithEmail(email, password) }, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp), enabled = !uiState.isLoading) {
                        if (uiState.isLoading) CircularProgressIndicator(Modifier.size(22.dp), Color.White, strokeWidth = 2.dp)
                        else Text(if (uiState.isSignUpMode) "Create Account" else "Sign In", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }

                    TextButton(onClick = { viewModel.toggleSignUpMode() }) {
                        Text(if (uiState.isSignUpMode) "Already have an account? Sign In" else "Don't have an account? Sign Up", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
