package com.mindmatrix.spenndsense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mindmatrix.spenndsense.ui.navigation.Screen
import com.mindmatrix.spenndsense.ui.theme.SpenndsenseTheme
import com.mindmatrix.spenndsense.viewmodel.SpendViewModel
import com.mindmatrix.spenndsense.HomeScreen
import androidx.navigation.navArgument
import com.mindmatrix.spenndsense.AddRecordScreen

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SpenndsenseTheme {
                val navController = rememberNavController()
                val viewModel: SpendViewModel = viewModel()

                val bottomNavItems = listOf(
                    BottomNavItem("Home", Icons.Filled.Home, Screen.Home.route),
                    BottomNavItem("Analytics", Icons.Filled.PieChart, Screen.Analytics.route),
                    BottomNavItem("Budget", Icons.Filled.Savings, Screen.Budget.route),
                    BottomNavItem("Profile", Icons.Filled.AccountCircle, Screen.Profile.route)
                )

                Scaffold(
                    bottomBar = {
                        BottomNavigationBar(
                            navController = navController,
                            items = bottomNavItems
                        )
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route, // Added missing comma here
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Home.route) {
                            HomeScreen(
                                navController = navController,
                                viewModel = viewModel
                            )
                        }
                        composable(Screen.Analytics.route) {
                            PlaceholderScreen("Analytics")
                        }
                        composable(Screen.Budget.route) {
                            PlaceholderScreen("Budget")
                        }
                        composable(Screen.Profile.route) {
                            PlaceholderScreen("Profile")
                        }
                        composable(
                            route = "${Screen.AddRecord.route}?type={type}",
                            arguments = listOf(
                                navArgument("type") { defaultValue = "expense" }
                            )
                        ) { backStackEntry ->
                            val type = backStackEntry.arguments?.getString("type") ?: "expense"

                            AddRecordScreen(
                                type = type,
                                navController = navController,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(
    navController: NavController,
    items: List<BottomNavItem>
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = Dp(0f)
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(text = item.label)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF1976D2),
                    selectedTextColor = Color(0xFF1976D2),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0xFFE3F2FD)
                )
            )
        }
    }
}

@Composable
fun PlaceholderScreen(name: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$name Screen\nComing Soon",
            style = MaterialTheme.typography.titleLarge,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}
