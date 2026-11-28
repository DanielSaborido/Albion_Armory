package com.example.albionarmory.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.albionarmory.ui.screens.HomeScreen
import com.example.albionarmory.ui.screens.NewBuildRoute

object AppRoutes {
    const val HOME = "home"
    const val NEW_BUILD = "new_build"
}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.HOME,
        modifier = modifier
    ) {
        composable(AppRoutes.HOME) {
            HomeScreen(
                onCreateBuild = {
                    navController.navigate(AppRoutes.NEW_BUILD)
                }
            )
        }
        composable(AppRoutes.NEW_BUILD) {
            NewBuildRoute(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}