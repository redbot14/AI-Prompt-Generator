package com.aipromptgenerater.luxora.ui.generate

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aipromptgenerater.luxora.data.model.PromptType
import com.aipromptgenerater.luxora.ui.components.CreditBadge
import com.aipromptgenerater.luxora.ui.components.GradientButton
import com.aipromptgenerater.luxora.ui.components.LoadingOverlay
import com.aipromptgenerater.luxora.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerateScreen(
    promptType: PromptType,
    onNavigateToWallet: () -> Unit,
    onBack: () -> Unit,
    viewModel: GenerateViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    var showCopiedSnackbar by remember { mutableStateOf(false) }

    LaunchedEffect(promptType) { viewModel.setPromptType(promptType) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.error) {
        uiState.error?.let { snackbarHostState.showSnackbar(it); viewModel.clearError() }
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            if (promptType == PromptType.APP) "App Prompt" else "Website Prompt",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } },
                    actions = { CreditBadge(uiState.credits) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            }
        ) { padding ->
            if (uiState.generatedPrompt.isNotEmpty()) {
                // Result View
                ResultView(
                    prompt = uiState.generatedPrompt,
                    onCopy = {
                        clipboardManager.setText(AnnotatedString(uiState.generatedPrompt))
                        showCopiedSnackbar = true
                    },
                    onRegenerate = { viewModel.regeneratePrompt() },
                    onNewPrompt = { viewModel.clearResult() },
                    credits = uiState.credits,
                    modifier = Modifier.padding(padding)
                )
            } else {
                // Input View
                InputView(
                    uiState = uiState,
                    promptType = promptType,
                    onNameChange = viewModel::updateName,
                    onIdeaChange = viewModel::updateIdeaDescription,
                    onTechStackChange = viewModel::updateTechStack,
                    onFeaturesChange = viewModel::updateFeatures,
                    onToggleAdvanced = viewModel::toggleAdvancedFields,
                    onGenerate = viewModel::generatePrompt,
                    onNavigateToWallet = onNavigateToWallet,
                    modifier = Modifier.padding(padding)
                )
            }
        }

        LoadingOverlay(uiState.isGenerating, "AI is crafting your prompt...")

        // Insufficient credits dialog
        if (uiState.insufficientCredits) {
            AlertDialog(
                onDismissRequest = { viewModel.clearError() },
                icon = { Icon(Icons.Default.Warning, "Warning", tint = MaterialTheme.colorScheme.error) },
                title = { Text("Insufficient Credits") },
                text = { Text("You need 5 credits to generate a prompt. Buy more credits to continue.") },
                confirmButton = {
                    Button(onClick = { viewModel.clearError(); onNavigateToWallet() }) { Text("Buy Credits") }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.clearError() }) { Text("Cancel") }
                }
            )
        }

        // Copied snackbar
        LaunchedEffect(showCopiedSnackbar) {
            if (showCopiedSnackbar) {
                snackbarHostState.showSnackbar("Prompt copied to clipboard!")
                showCopiedSnackbar = false
            }
        }
    }
}

@Composable
fun InputView(
    uiState: GenerateUiState, promptType: PromptType,
    onNameChange: (String) -> Unit, onIdeaChange: (String) -> Unit,
    onTechStackChange: (String) -> Unit, onFeaturesChange: (String) -> Unit,
    onToggleAdvanced: () -> Unit, onGenerate: () -> Unit,
    onNavigateToWallet: () -> Unit, modifier: Modifier = Modifier
) {
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Type indicator
        Card(
            Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = if (promptType == PromptType.APP) Blue90 else Cyan90)
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (promptType == PromptType.APP) Icons.Outlined.PhoneAndroid else Icons.Outlined.Language,
                    "Type", tint = if (promptType == PromptType.APP) Blue40 else Cyan40
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        if (promptType == PromptType.APP) "Mobile App Prompt" else "Website Prompt",
                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold
                    )
                    Text("5 credits per generation", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Name field
        OutlinedTextField(
            value = uiState.name, onValueChange = onNameChange,
            label = { Text("Project Name (Optional)") },
            leadingIcon = { Icon(Icons.Outlined.Edit, "Name") },
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), singleLine = true
        )

        // Idea description
        OutlinedTextField(
            value = uiState.ideaDescription, onValueChange = onIdeaChange,
            label = { Text("Describe Your Idea *") },
            leadingIcon = { Icon(Icons.Outlined.Lightbulb, "Idea") },
            placeholder = { Text("E.g., A fitness tracking app with social features...") },
            modifier = Modifier.fillMaxWidth().height(150.dp), shape = RoundedCornerShape(16.dp),
            maxLines = 6
        )

        // Advanced fields toggle
        TextButton(onClick = onToggleAdvanced, Modifier.fillMaxWidth()) {
            Icon(if (uiState.showAdvancedFields) Icons.Default.ExpandLess else Icons.Default.ExpandMore, "Toggle")
            Spacer(Modifier.width(8.dp))
            Text(if (uiState.showAdvancedFields) "Hide Advanced Options" else "Show Advanced Options")
        }

        AnimatedVisibility(uiState.showAdvancedFields) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = uiState.techStack, onValueChange = onTechStackChange,
                    label = { Text("Tech Stack (Optional)") },
                    leadingIcon = { Icon(Icons.Outlined.Code, "Tech") },
                    placeholder = { Text("E.g., Kotlin, Firebase, Jetpack Compose") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), maxLines = 3
                )
                OutlinedTextField(
                    value = uiState.features, onValueChange = onFeaturesChange,
                    label = { Text("Key Features (Optional)") },
                    leadingIcon = { Icon(Icons.Outlined.FeaturedPlayList, "Features") },
                    placeholder = { Text("E.g., Authentication, real-time chat, payments") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), maxLines = 4
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        GradientButton(
            text = "Generate Prompt",
            onClick = onGenerate,
            modifier = Modifier.fillMaxWidth(),
            enabled = uiState.ideaDescription.isNotBlank() && !uiState.isGenerating,
            isLoading = uiState.isGenerating,
            icon = Icons.Default.AutoAwesome
        )

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun ResultView(
    prompt: String, onCopy: () -> Unit, onRegenerate: () -> Unit,
    onNewPrompt: () -> Unit, credits: Int, modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().padding(20.dp)) {
        // Success header
        Card(
            Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SuccessGreen.copy(alpha = 0.1f))
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, "Done", tint = SuccessGreen)
                Spacer(Modifier.width(12.dp))
                Text("Prompt Generated Successfully!", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = SuccessGreen)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Prompt content
        Card(
            Modifier.fillMaxWidth().weight(1f), shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
        ) {
            Column(Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
                Text(prompt, style = MaterialTheme.typography.bodyMedium, lineHeight = MaterialTheme.typography.bodyMedium.lineHeight)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Action buttons
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onCopy, Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Icon(Icons.Default.ContentCopy, "Copy", Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Copy") }

            OutlinedButton(
                onClick = onRegenerate, Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(14.dp), enabled = credits >= 5
            ) { Icon(Icons.Default.Refresh, "Regen", Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Regenerate") }
        }

        Spacer(Modifier.height(10.dp))

        GradientButton(
            text = "New Prompt", onClick = onNewPrompt,
            modifier = Modifier.fillMaxWidth(), icon = Icons.Default.Add
        )
    }
}
