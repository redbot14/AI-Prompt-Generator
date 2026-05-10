package com.aipromptgenerater.luxora.ui.home

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aipromptgenerater.luxora.data.model.Prompt
import com.aipromptgenerater.luxora.data.model.PromptType
import com.aipromptgenerater.luxora.ui.components.CreditBadge
import com.aipromptgenerater.luxora.ui.components.SectionTitle
import com.aipromptgenerater.luxora.ui.theme.*
import com.aipromptgenerater.luxora.utils.toFormattedDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onGenerateApp: () -> Unit,
    onGenerateWebsite: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenWallet: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        // Welcome & Credits Row
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "Welcome back,",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    uiState.user?.displayName?.ifEmpty { "User" } ?: "User",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            CreditBadge(credits = uiState.credits, modifier = Modifier.clickable { onOpenWallet() })
        }

        Spacer(Modifier.height(24.dp))

        // Wallet Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(GradientStart, GradientMid, GradientEnd),
                            start = Offset.Zero,
                            end = Offset(800f, 400f)
                        ),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(24.dp)
            ) {
                // Decorative circle
                Box(
                    Modifier.size(120.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 30.dp, y = (-20).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                )

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBalanceWallet, "Wallet", tint = Color.White.copy(alpha = 0.8f))
                        Spacer(Modifier.width(8.dp))
                        Text("My Wallet", style = MaterialTheme.typography.titleSmall, color = Color.White.copy(alpha = 0.8f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            "${uiState.credits}",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("credits", style = MaterialTheme.typography.titleSmall, color = Color.White.copy(alpha = 0.7f), modifier = Modifier.padding(bottom = 6.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    FilledTonalButton(
                        onClick = onOpenWallet,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Add, "Add", Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Buy Credits", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        // Generate Options
        SectionTitle("Generate Prompt")
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            GenerateOptionCard(
                title = "Mobile App",
                subtitle = "Android, iOS, Flutter",
                icon = Icons.Outlined.PhoneAndroid,
                gradientColors = listOf(Blue40, Indigo40),
                onClick = onGenerateApp,
                modifier = Modifier.weight(1f)
            )
            GenerateOptionCard(
                title = "Website",
                subtitle = "Web, SaaS, Landing",
                icon = Icons.Outlined.Language,
                gradientColors = listOf(Cyan40, Blue40),
                onClick = onGenerateWebsite,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(28.dp))

        // Recent Prompts
        if (uiState.recentPrompts.isNotEmpty()) {
            SectionTitle("Recent Prompts", action = "See All", onActionClick = onOpenHistory)
            Spacer(Modifier.height(12.dp))

            uiState.recentPrompts.take(3).forEach { prompt ->
                RecentPromptItem(prompt = prompt)
                Spacer(Modifier.height(10.dp))
            }
        }

        // Quick Stats
        Spacer(Modifier.height(20.dp))
        SectionTitle("Quick Stats")
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Prompts", "${uiState.user?.totalPromptsGenerated ?: 0}", Icons.Outlined.Description, Modifier.weight(1f))
            StatCard("Credits Used", "${uiState.user?.totalCreditsUsed ?: 0}", Icons.Outlined.Bolt, Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun GenerateOptionCard(
    title: String, subtitle: String, icon: ImageVector,
    gradientColors: List<Color>, onClick: () -> Unit, modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            Modifier.fillMaxWidth()
                .background(Brush.linearGradient(gradientColors, start = Offset.Zero, end = Offset(400f, 400f)), RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Column {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    Icon(icon, title, tint = Color.White, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun RecentPromptItem(prompt: Prompt) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (prompt.type == PromptType.APP) Blue90 else Cyan90),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (prompt.type == PromptType.APP) Icons.Outlined.PhoneAndroid else Icons.Outlined.Language,
                    "Type",
                    tint = if (prompt.type == PromptType.APP) Blue40 else Cyan40,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    prompt.name.ifEmpty { prompt.ideaDescription.take(40) },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    prompt.createdAt.toFormattedDate(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Default.ChevronRight, "Open", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(12.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
