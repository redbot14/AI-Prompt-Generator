package com.aipromptgenerater.luxora.ui.wallet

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aipromptgenerater.luxora.data.model.CreditPlan
import com.aipromptgenerater.luxora.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(viewModel: WalletViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { snackbarHostState.showSnackbar(it); viewModel.clearError() }
    }
    LaunchedEffect(uiState.paymentSuccess) {
        if (uiState.paymentSuccess) {
            snackbarHostState.showSnackbar("Credits added successfully!")
            viewModel.clearPaymentSuccess()
        }
    }

    // Payment method dialog
    if (uiState.showPaymentMethodDialog) {
        PaymentMethodDialog(
            onSelectMethod = { viewModel.selectPaymentMethod(it) },
            onDismiss = { viewModel.dismissPaymentDialog() }
        )
    }

    // Transaction ID dialog
    if (uiState.showPaymentDialog) {
        TransactionDialog(
            plan = uiState.selectedPlan,
            method = uiState.selectedPaymentMethod,
            isProcessing = uiState.isProcessingPayment,
            onConfirm = { viewModel.processPayment(it) },
            onDismiss = { viewModel.dismissPaymentDialog() }
        )
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding)
                .verticalScroll(rememberScrollState()).padding(20.dp)
        ) {
            Text("Wallet", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))

            // Balance card
            Card(
                Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    Modifier.fillMaxWidth().background(
                        Brush.linearGradient(
                            listOf(GradientStart, GradientMid, GradientEnd),
                            start = Offset.Zero, end = Offset(800f, 400f)
                        ), RoundedCornerShape(24.dp)
                    ).padding(28.dp)
                ) {
                    Column {
                        Text("Available Credits", style = MaterialTheme.typography.titleSmall, color = Color.White.copy(alpha = 0.7f))
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("${uiState.credits}", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text("credits", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 8.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("5 credits = 1 prompt generation", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.5f))
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            Text("Buy Credits", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Choose a plan that works for you", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))

            // Plans
            uiState.plans.forEach { plan ->
                PlanCard(plan = plan, onClick = { viewModel.selectPlan(plan) })
                Spacer(Modifier.height(14.dp))
            }

            // Payment info
            Spacer(Modifier.height(20.dp))
            Card(
                Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Info, "Info", Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("How it works", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(12.dp))
                    InfoRow("1.", "Select a credit plan above")
                    InfoRow("2.", "Choose BKash or Nagad")
                    InfoRow("3.", "Send payment to our number")
                    InfoRow("4.", "Enter transaction ID to verify")
                    InfoRow("5.", "Credits are added instantly!")
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun InfoRow(num: String, text: String) {
    Row(Modifier.padding(vertical = 3.dp)) {
        Text(num, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun PlanCard(plan: CreditPlan, onClick: () -> Unit) {
    val borderColor = if (plan.isPopular) GradientStart else MaterialTheme.colorScheme.outlineVariant

    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        onClick = onClick,
        border = BorderStroke(if (plan.isPopular) 2.dp else 1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(if (plan.isPopular) 4.dp else 1.dp)
    ) {
        Box {
            if (plan.isPopular) {
                Surface(
                    Modifier.align(Alignment.TopEnd).padding(top = 12.dp, end = 12.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = GradientStart
                ) {
                    Text("BEST VALUE", Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(52.dp).clip(RoundedCornerShape(14.dp))
                        .background(if (plan.isPopular) GradientStart.copy(alpha = 0.1f) else MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Bolt, "Credits", tint = if (plan.isPopular) GradientStart else MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(plan.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${plan.credits} credits", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    Text(plan.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("৳${plan.price.toInt()}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                    Text("BDT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun PaymentMethodDialog(onSelectMethod: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Payment Method", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PaymentMethodButton("bKash", "01XXXXXXXXX", Color(0xFFE2136E), onClick = { onSelectMethod("bkash") })
                PaymentMethodButton("Nagad", "01XXXXXXXXX", Color(0xFFFF6A00), onClick = { onSelectMethod("nagad") })
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun PaymentMethodButton(name: String, number: String, color: Color, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick, Modifier.fillMaxWidth().height(60.dp),
        shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(color), contentAlignment = Alignment.Center) {
            Text(name.first().toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
            Text(name, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text("Send to: $number", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Default.ChevronRight, "Select", tint = color)
    }
}

@Composable
fun TransactionDialog(
    plan: CreditPlan?, method: String, isProcessing: Boolean,
    onConfirm: (String) -> Unit, onDismiss: () -> Unit
) {
    var transactionId by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        title = { Text("Verify Payment", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Plan: ${plan?.name ?: ""}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("Amount: ৳${plan?.price?.toInt() ?: 0}", style = MaterialTheme.typography.bodyMedium)
                        Text("Credits: ${plan?.credits ?: 0}", style = MaterialTheme.typography.bodyMedium)
                        Text("Method: ${method.replaceFirstChar { it.uppercase() }}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                OutlinedTextField(
                    value = transactionId, onValueChange = { transactionId = it },
                    label = { Text("Transaction ID") },
                    placeholder = { Text("Enter your $method transaction ID") },
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    singleLine = true, enabled = !isProcessing
                )
                Text("Enter the transaction ID from your ${method.replaceFirstChar { it.uppercase() }} payment", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(transactionId) },
                enabled = transactionId.isNotBlank() && !isProcessing,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isProcessing) CircularProgressIndicator(Modifier.size(18.dp), Color.White, strokeWidth = 2.dp)
                else Text("Verify & Add Credits")
            }
        },
        dismissButton = {
            if (!isProcessing) TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
