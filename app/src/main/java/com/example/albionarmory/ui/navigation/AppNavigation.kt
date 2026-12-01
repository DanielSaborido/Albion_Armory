package com.example.albionarmory.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.albionarmory.data.local.AlbionDatabase
import com.example.albionarmory.data.remote.AlbionApiClient
import com.example.albionarmory.data.repository.AlbionRepository
import com.example.albionarmory.data.repository.BuildRepository
import com.example.albionarmory.ui.screens.BuildResumeScreen
import com.example.albionarmory.ui.screens.HomeScreen
import com.example.albionarmory.ui.screens.HomeViewModel
import com.example.albionarmory.ui.screens.NewBuildRoute
import com.example.albionarmory.ui.screens.NewBuildViewModel
import com.example.albionarmory.ui.screens.toBuildSummary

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
    val context = LocalContext.current
    val buildRepository = remember {
        BuildRepository(
            AlbionDatabase.getDatabase(context).buildDao()
        )
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.HOME,
        modifier = modifier
    ) {
        composable(AppRoutes.HOME) {
            val homeFactory = remember {
                HomeViewModel.Factory(buildRepository)
            }
            val homeViewModel: HomeViewModel = viewModel(
                factory = homeFactory
            )
            val builds by homeViewModel.builds.collectAsState()
            HomeScreen(
                builds = builds.map { it.toBuildSummary() },
                onCreateBuild = {
                    navController.navigate(AppRoutes.NEW_BUILD)
                },
                onDeleteBuild = { buildId ->
                    homeViewModel.deleteBuild(buildId)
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
                    repository = AlbionRepository(AlbionApiClient.api),
                    buildRepository = buildRepository
                )
            }
            val viewModel: NewBuildViewModel = viewModel(
                viewModelStoreOwner = buildEntry,
                factory = factory
            )
            val buildState by viewModel.uiState.collectAsState()
            LaunchedEffect(buildState.savedBuildId) {
                if (buildState.savedBuildId != null) {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.HOME) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            }
            BuildResumeScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                },
                onConfirm = {
                    viewModel.saveCurrentBuild()
                }
            )
        }
    }
}