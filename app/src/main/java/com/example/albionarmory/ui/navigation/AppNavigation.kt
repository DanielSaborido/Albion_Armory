package com.example.albionarmory.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.albionarmory.data.remote.AlbionApiClient
import com.example.albionarmory.data.repository.AlbionRepository
import com.example.albionarmory.ui.screens.BuildResumeScreen
import com.example.albionarmory.ui.screens.HomeScreen
import com.example.albionarmory.ui.screens.NewBuildRoute
import com.example.albionarmory.ui.screens.NewBuildViewModel

object AppRoutes {
    const val HOME = "home"
    const val NEW_BUILD = "new_build"
    const val RESUME = "resume"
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
                },
                onReviewBuild = {
                    navController.navigate(AppRoutes.RESUME)
                }
            )
        }
        composable(AppRoutes.RESUME) { resumeEntry ->
            val buildEntry = remember(resumeEntry) {
                navController.getBackStackEntry(AppRoutes.NEW_BUILD)
            }
            val factory = remember {
                NewBuildViewModel.Factory(
                    AlbionRepository(AlbionApiClient.api)
                )
            }
            val viewModel: NewBuildViewModel = viewModel(
                viewModelStoreOwner = buildEntry,
                factory = factory
            )
            BuildResumeScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                },
                onConfirm = {
                    // Build confirmation will be implemented later.
                }
            )
        }
    }
}