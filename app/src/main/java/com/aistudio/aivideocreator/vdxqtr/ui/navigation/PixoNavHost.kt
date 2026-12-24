package com.aistudio.aivideocreator.vdxqtr.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aistudio.aivideocreator.vdxqtr.ui.screens.HomeScreen

private const val HOME_ROUTE = "home"

@Composable
fun PixoNavHost() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = HOME_ROUTE,
    ) {
        composable(HOME_ROUTE) {
            HomeScreen()
        }
    }
}
