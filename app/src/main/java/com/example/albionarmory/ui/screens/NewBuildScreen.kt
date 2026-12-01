package com.example.albionarmory.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.albionarmory.data.local.AlbionDatabase
import com.example.albionarmory.data.remote.AlbionApiClient
import com.example.albionarmory.data.repository.AlbionRepository
import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.SpellGroupData
import com.example.albionarmory.data.remote.SubcategoryData
import com.example.albionarmory.data.remote.WeaponData
import com.example.albionarmory.data.repository.BuildRepository

enum class BuildStep {
    WEAPON,
    ARMOR,
    ACCESSORY
}

@Composable
fun NewBuildRoute(
    onBack: () -> Unit,
    onReviewBuild: () -> Unit
) {
    val context = LocalContext.current
    val factory = remember {
        NewBuildViewModel.Factory(
            repository = AlbionRepository(AlbionApiClient.api),
            buildRepository = BuildRepository(
                AlbionDatabase.getDatabase(context).buildDao()
            )
        )
    }
    val viewModel: NewBuildViewModel = viewModel(
        factory = factory
    )
    NewBuildScreen(
        viewModel = viewModel,
        onBack = onBack,
        onReviewBuild = onReviewBuild
    )
}

@Composable
fun NewBuildScreen(
    viewModel: NewBuildViewModel,
    onBack: () -> Unit,
    onReviewBuild: () -> Unit
) {
    var currentStep by rememberSaveable { mutableStateOf(BuildStep.WEAPON) }
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(currentStep) {
        if (currentStep == BuildStep.ARMOR) {
            viewModel.loadArmorCategories()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = {
                    when (currentStep) {
                        BuildStep.WEAPON -> onBack()
                        BuildStep.ARMOR -> currentStep = BuildStep.WEAPON
                        BuildStep.ACCESSORY -> currentStep = BuildStep.ARMOR
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Go back"
                )
            }
            Text(
                text = when (currentStep) {
                    BuildStep.WEAPON -> "Select your weapon"
                    BuildStep.ARMOR -> "Select your armor"
                    BuildStep.ACCESSORY -> "Select your accessories"
                },
                style = MaterialTheme.typography.headlineSmall
            )
            IconButton(
                onClick = {
                    when (currentStep) {
                        BuildStep.WEAPON -> {
                            if (state.selectedWeaponId != null) {
                                currentStep = BuildStep.ARMOR
                            }
                        }
                        BuildStep.ARMOR -> {
                            if (state.selectedHelmet != null && state.selectedChest != null &&
                                state.selectedBoots != null) {
                                currentStep = BuildStep.ACCESSORY
                            }
                        }
                        BuildStep.ACCESSORY -> {
                            if (state.selectedCape != null && state.selectedBag != null &&
                                state.selectedMount != null) {
                                onReviewBuild()
                            }
                        }
                    }
                },
                enabled = when (currentStep) {
                    BuildStep.WEAPON -> state.selectedWeaponId != null
                    BuildStep.ARMOR -> state.selectedHelmet != null &&
                                       state.selectedChest != null &&
                                       state.selectedBoots != null
                    BuildStep.ACCESSORY -> state.selectedCape != null &&
                                           state.selectedBag != null &&
                                           state.selectedMount != null
                }
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Next step"
                )
            }
        }
        when (currentStep) {
            BuildStep.WEAPON -> {
                WeaponSelectionContent(
                    state = state,
                    viewModel = viewModel
                )
            }
            BuildStep.ARMOR -> {
                ArmorSelectionContent(
                    state = state,
                    viewModel = viewModel
                )
            }
            BuildStep.ACCESSORY -> {
                AccessorySelectionContent(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }
}