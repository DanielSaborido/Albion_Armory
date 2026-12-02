package com.example.albionarmory.ui.navigation

import android.R.attr.type
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.albionarmory.data.local.AlbionDatabase
import com.example.albionarmory.data.local.entity.BuildEntity
import com.example.albionarmory.data.remote.AlbionApiClient
import com.example.albionarmory.data.repository.AlbionRepository
import com.example.albionarmory.data.repository.BuildRepository
import com.example.albionarmory.ui.screens.BuildResumeScreen
import com.example.albionarmory.ui.screens.HomeScreen
import com.example.albionarmory.ui.screens.HomeViewModel
import com.example.albionarmory.ui.screens.NewBuildRoute
import com.example.albionarmory.ui.screens.NewBuildViewModel
import com.example.albionarmory.ui.screens.UpdateScreen
import com.example.albionarmory.ui.screens.toBuildSummary

object AppRoutes {
    const val HOME = "home"
    const val NEW_BUILD = "new_build"
    const val RESUME = "resume"
    const val UPDATE = "update"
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
                onBuildClick = { build ->
                    navController.navigate("${AppRoutes.UPDATE}/${build.id}")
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
        composable(
            route = "${AppRoutes.UPDATE}/{buildId}",
            arguments = listOf(
                navArgument("buildId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val buildId = backStackEntry.arguments?.getLong("buildId")
            var build by remember(buildId) {
                mutableStateOf<BuildEntity?>(null)
            }
            LaunchedEffect(buildId) {
                if (buildId != null) {
                    build = buildRepository.getBuildById(buildId)
                }
            }
            val updateFactory = remember {
                NewBuildViewModel.Factory(
                    repository = AlbionRepository(AlbionApiClient.api),
                    buildRepository = buildRepository
                )
            }
            val updateViewModel: NewBuildViewModel = viewModel(
                factory = updateFactory
            )
            if (build == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                UpdateScreen(
                    build = build!!,
                    viewModel = updateViewModel,
                    buildRepository = buildRepository,
                    onBack = {
                        navController.popBackStack()
                    },
                    onUpdated = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}