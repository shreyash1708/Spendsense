package com.mindmatrix.spenndsense.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddRecord : Screen("add_record")
    object Analytics : Screen("analytics")
    object Budget : Screen("budget")
    object Profile : Screen("profile")
}