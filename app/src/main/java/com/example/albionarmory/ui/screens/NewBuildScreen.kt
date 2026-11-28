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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.albionarmory.data.remote.AlbionApiClient
import com.example.albionarmory.data.repository.AlbionRepository
import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.SpellGroupData
import com.example.albionarmory.data.remote.SubcategoryData
import com.example.albionarmory.data.remote.WeaponData

enum class BuildStep {
    WEAPON,
    ARMOR,
    CAPE_AND_BAG,
    CONSUMABLES,
    MOUNT
}

@Composable
fun NewBuildRoute(
    onBack: () -> Unit
) {
    val factory = remember {
        NewBuildViewModel.Factory(
            AlbionRepository(AlbionApiClient.api)
        )
    }
    val viewModel: NewBuildViewModel = viewModel(
        factory = factory
    )
    NewBuildScreen(
        viewModel = viewModel,
        onBack = onBack
    )
}

@Composable
fun NewBuildScreen(
    viewModel: NewBuildViewModel,
    onBack: () -> Unit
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
                        BuildStep.CAPE_AND_BAG -> TODO()
                        BuildStep.CONSUMABLES -> TODO()
                        BuildStep.MOUNT -> TODO()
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
                    BuildStep.CAPE_AND_BAG -> TODO()
                    BuildStep.CONSUMABLES -> TODO()
                    BuildStep.MOUNT -> TODO()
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
                                currentStep = BuildStep.CAPE_AND_BAG
                            }
                        }
                        BuildStep.CAPE_AND_BAG -> TODO()
                        BuildStep.CONSUMABLES -> TODO()
                        BuildStep.MOUNT -> TODO()
                    }
                },
                enabled = when (currentStep) {
                    BuildStep.WEAPON -> state.selectedWeaponId != null
                    BuildStep.ARMOR -> state.selectedHelmet != null &&
                                       state.selectedChest != null &&
                                       state.selectedBoots != null
                    BuildStep.CAPE_AND_BAG -> TODO()
                    BuildStep.CONSUMABLES -> TODO()
                    BuildStep.MOUNT -> TODO()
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
            BuildStep.CAPE_AND_BAG -> {
                Text("Select your cape and bag")
            }
            BuildStep.CONSUMABLES -> {
                Text("Select your consumables")
            }
            BuildStep.MOUNT -> {
                Text("Select your mount")
            }
        }
    }
}