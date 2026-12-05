package com.example.albionarmory.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.albionarmory.data.local.AlbionDatabase
import com.example.albionarmory.data.remote.AlbionApiClient
import com.example.albionarmory.data.repository.AlbionRepository
import com.example.albionarmory.data.repository.BuildRepository
import com.example.albionarmory.ui.components.AccessoryPieceSlot
import com.example.albionarmory.ui.components.AccessorySelectionContent
import com.example.albionarmory.ui.components.ArmorPieceSlot
import com.example.albionarmory.ui.components.ArmorSelectionContent
import com.example.albionarmory.ui.components.EquipmentGrid
import com.example.albionarmory.ui.components.EquipmentGridItem
import com.example.albionarmory.ui.components.WeaponSelectionContent

@Composable
fun NewBuildRoute(
    onBack: () -> Unit,
    onReviewBuild: () -> Unit
) {
    val context = LocalContext.current
    val factory = remember {
        BuildViewModel.Factory(
            repository = AlbionRepository(AlbionApiClient.api),
            buildRepository = BuildRepository(
                AlbionDatabase.getDatabase(context).buildDao()
            )
        )
    }
    val viewModel: BuildViewModel = viewModel(factory = factory)
    NewBuildScreen(
        viewModel = viewModel,
        onBack = onBack,
        onReviewBuild = onReviewBuild
    )
}

@Composable
fun NewBuildScreen(
    viewModel: BuildViewModel,
    onBack: () -> Unit,
    onReviewBuild: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var selectedSlot by remember {
        mutableStateOf<BuildEquipmentSlot?>(BuildEquipmentSlot.WEAPON)
    }
    val canReviewBuild =
        state.selectedWeaponId != null &&
        state.selectedHelmet != null &&
        state.selectedChest != null &&
        state.selectedBoots != null &&
        state.selectedCape != null &&
        state.selectedBag != null &&
        state.selectedMount != null

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val isLandscape = maxWidth > maxHeight
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = onBack) {
                    Text("Back")
                }
                Text(
                    text = "New Build",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.3f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Equipment",
                            style = MaterialTheme.typography.titleLarge
                        )
                        NewBuildEquipmentGrid(
                            state = state,
                            selectedSlot = selectedSlot,
                            onSlotSelected = { selectedSlot = it }
                        )
                        Button(
                            onClick = onReviewBuild,
                            enabled = canReviewBuild,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Review Build")
                        }
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.7f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Select equipment",
                            style = MaterialTheme.typography.titleMedium
                        )
                        NewBuildEquipmentPicker(
                            selectedSlot = selectedSlot,
                            state = state,
                            viewModel = viewModel
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Equipment",
                        style = MaterialTheme.typography.titleLarge
                    )
                    NewBuildEquipmentGrid(
                        state = state,
                        selectedSlot = selectedSlot,
                        onSlotSelected = { selectedSlot = it }
                    )
                    Text(
                        text = "Select equipment",
                        style = MaterialTheme.typography.titleMedium
                    )
                    NewBuildEquipmentPicker(
                        selectedSlot = selectedSlot,
                        state = state,
                        viewModel = viewModel
                    )

                    Button(
                        onClick = onReviewBuild,
                        enabled = canReviewBuild,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Review Build")
                    }
                }
            }
        }
    }
}

@Composable
private fun NewBuildEquipmentGrid(
    state: BuildUiState,
    selectedSlot: BuildEquipmentSlot?,
    onSlotSelected: (BuildEquipmentSlot) -> Unit
) {
    EquipmentGrid(
        bag = state.selectedBag?.let {
            EquipmentGridItem(it.name, it.icon)
        },
        helmet = state.selectedHelmet?.let {
            EquipmentGridItem(it.name, it.icon)
        },
        cape = state.selectedCape?.let {
            EquipmentGridItem(it.name, it.icon)
        },
        weapon = state.weapons
            .firstOrNull { it.id == state.selectedWeaponId }
            ?.let {
                EquipmentGridItem(it.name, it.icon)
            },
        chest = state.selectedChest?.let {
            EquipmentGridItem(it.name, it.icon)
        },
        boots = state.selectedBoots?.let {
            EquipmentGridItem(it.name, it.icon)
        },
        mount = state.selectedMount?.let {
            EquipmentGridItem(it.name, it.icon)
        },
        selectedSlot = selectedSlot?.name,
        onSlotSelected = { slotName ->
            onSlotSelected(BuildEquipmentSlot.valueOf(slotName))
        }
    )
}

@Composable
private fun NewBuildEquipmentPicker(
    selectedSlot: BuildEquipmentSlot?,
    state: BuildUiState,
    viewModel: BuildViewModel
) {
    when (selectedSlot) {
        BuildEquipmentSlot.WEAPON -> {
            WeaponSelectionContent(
                state = state,
                viewModel = viewModel
            )
        }
        BuildEquipmentSlot.HELMET -> {
            ArmorSelectionContent(
                state = state,
                viewModel = viewModel,
                slot = ArmorPieceSlot.HELMET
            )
        }
        BuildEquipmentSlot.CHEST -> {
            ArmorSelectionContent(
                state = state,
                viewModel = viewModel,
                slot = ArmorPieceSlot.CHEST
            )
        }
        BuildEquipmentSlot.BOOTS -> {
            ArmorSelectionContent(
                state = state,
                viewModel = viewModel,
                slot = ArmorPieceSlot.BOOTS
            )
        }
        BuildEquipmentSlot.CAPE -> {
            AccessorySelectionContent(
                state = state,
                viewModel = viewModel,
                slot = AccessoryPieceSlot.CAPE
            )
        }
        BuildEquipmentSlot.BAG -> {
            AccessorySelectionContent(
                state = state,
                viewModel = viewModel,
                slot = AccessoryPieceSlot.BAG
            )
        }
        BuildEquipmentSlot.MOUNT -> {
            AccessorySelectionContent(
                state = state,
                viewModel = viewModel,
                slot = AccessoryPieceSlot.MOUNT
            )
        }
        null -> {
            Text("Select an equipment slot.")
        }
    }
}