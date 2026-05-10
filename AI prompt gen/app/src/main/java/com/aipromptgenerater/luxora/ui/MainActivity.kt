package com.aipromptgenerater.luxora.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aipromptgenerater.luxora.data.model.PromptType
import com.aipromptgenerater.luxora.ui.auth.AuthScreen
import com.aipromptgenerater.luxora.ui.auth.AuthViewModel
import com.aipromptgenerater.luxora.ui.generate.GenerateScreen
import com.aipromptgenerater.luxora.ui.history.HistoryScreen
import com.aipromptgenerater.luxora.ui.home.HomeScreen
import com.aipromptgenerater.luxora.ui.navigation.Screen
import com.aipromptgenerater.luxora.ui.navigation.bottomNavItems
import com.aipromptgenerater.luxora.ui.profile.ProfileScreen
import com.aipromptgenerater.luxora.ui.theme.LuxoraTheme
import com.aipromptgenerater.luxora.ui.wallet.WalletScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LuxoraTheme {
                LuxoraApp()
            }
        }
    }
}

@Composable
fun LuxoraApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.uiState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Routes that show bottom bar
    val bottomBarRoutes = listOf(
        Screen.Home.route, Screen.History.route,
        Screen.Wallet.route, Screen.Profile.route
    )
    val showBottomBar = currentRoute in bottomBarRoutes && authState.isLoggedIn

    val startDestination = if (authState.isLoggedIn) Screen.Home.route else Screen.Auth.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                NavigationBar(
                    tonalElevation = 0.dp,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = navBackStackEntry?.destination?.hierarchy?.any {
                            it.route == item.route
                        } == true

                        NavigationBarItem(
                            icon = {
                                Icon(
                                    if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = {
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(
                bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp
            )
        ) {
            composable(Screen.Auth.route) {
                AuthScreen(
                    onAuthSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    onGenerateApp = {
                        navController.navigate(Screen.Generate.createRoute("app"))
                    },
                    onGenerateWebsite = {
                        navController.navigate(Screen.Generate.createRoute("website"))
                    },
                    onOpenHistory = {
                        navController.navigate(Screen.History.route)
                    },
                    onOpenWallet = {
                        navController.navigate(Screen.Wallet.route)
                    }
                )
            }

            composable(
                route = Screen.Generate.route,
                arguments = listOf(navArgument("type") { type = NavType.StringType })
            ) { backStackEntry ->
                val type = backStackEntry.arguments?.getString("type") ?: "app"
                val promptType = if (type == "app") PromptType.APP else PromptType.WEBSITE
                GenerateScreen(
                    promptType = promptType,
                    onNavigateToWallet = {
                        navController.navigate(Screen.Wallet.route)
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.History.route) {
                HistoryScreen()
            }

            composable(Screen.Wallet.route) {
                WalletScreen()
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    onSignOut = {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
