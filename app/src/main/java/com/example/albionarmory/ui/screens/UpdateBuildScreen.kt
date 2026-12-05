package com.example.albionarmory.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.albionarmory.data.local.entity.BuildEntity
import com.example.albionarmory.data.repository.BuildRepository
import com.example.albionarmory.ui.components.AccessoryPieceSlot
import com.example.albionarmory.ui.components.AccessorySelectionContent
import com.example.albionarmory.ui.components.ArmorPieceSlot
import com.example.albionarmory.ui.components.ArmorSelectionContent
import com.example.albionarmory.ui.components.EquipmentGrid
import com.example.albionarmory.ui.components.EquipmentGridItem
import com.example.albionarmory.ui.components.WeaponSelectionContent
import kotlinx.coroutines.launch

enum class BuildEquipmentSlot {
    WEAPON,
    HELMET,
    CAPE,
    CHEST,
    BAG,
    MOUNT,
    BOOTS
}

@Composable
fun UpdateScreen(
    build: BuildEntity,
    viewModel: BuildViewModel,
    buildRepository: BuildRepository,
    onBack: () -> Unit,
    onUpdated: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var updatedBuild by remember(build.id) {
        mutableStateOf(build)
    }
    var selectedSlot by remember {
        mutableStateOf<BuildEquipmentSlot?>(null)
    }
    var isSaving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(
        selectedSlot,
        state.selectedWeaponId,
        state.selectedHelmet?.id,
        state.selectedChest?.id,
        state.selectedBoots?.id,
        state.selectedCape?.id,
        state.selectedBag?.id,
        state.selectedMount?.id
    ) {
        updatedBuild = when (selectedSlot) {
            BuildEquipmentSlot.WEAPON -> {
                val weapon = state.weapons.firstOrNull {
                    it.id == state.selectedWeaponId
                }
                if (weapon != null) {
                    updatedBuild.copy(
                        firstHand = weapon.name,
                        firstHandId = weapon.id,
                        firstHandIcon = weapon.icon
                    )
                } else updatedBuild
            }
            BuildEquipmentSlot.HELMET -> {
                state.selectedHelmet?.let {
                    updatedBuild.copy(
                        head = it.name,
                        headId = it.id,
                        headIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.CHEST -> {
                state.selectedChest?.let {
                    updatedBuild.copy(
                        chest = it.name,
                        chestId = it.id,
                        chestIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.BOOTS -> {
                state.selectedBoots?.let {
                    updatedBuild.copy(
                        boots = it.name,
                        bootsId = it.id,
                        bootsIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.CAPE -> {
                state.selectedCape?.let {
                    updatedBuild.copy(
                        cape = it.name,
                        capeId = it.id,
                        capeIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.BAG -> {
                state.selectedBag?.let {
                    updatedBuild.copy(
                        bag = it.name,
                        bagId = it.id,
                        bagIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.MOUNT -> {
                state.selectedMount?.let {
                    updatedBuild.copy(
                        mount = it.name,
                        mountId = it.id,
                        mountIcon = it.icon
                    )
                } ?: updatedBuild
            }
            null -> updatedBuild
        }
    }

    val saveChanges: () -> Unit = {
        scope.launch {
            isSaving = true
            saveError = null

            try {
                buildRepository.updateBuild(updatedBuild)
                isSaving = false
                onUpdated()
            } catch (e: Exception) {
                isSaving = false
                saveError = e.message ?: "Could not update build"
            }
        }
    }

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
                    text = "Update Build",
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
                        EquipmentGrid(
                            bag = updatedBuild.bag?.let {
                                EquipmentGridItem(it, updatedBuild.bagIcon)
                            },
                            helmet = updatedBuild.head?.let {
                                EquipmentGridItem(it, updatedBuild.headIcon)
                            },
                            cape = updatedBuild.cape?.let {
                                EquipmentGridItem(it, updatedBuild.capeIcon)
                            },
                            weapon = updatedBuild.firstHand?.let {
                                EquipmentGridItem(it, updatedBuild.firstHandIcon)
                            },
                            chest = updatedBuild.chest?.let {
                                EquipmentGridItem(it, updatedBuild.chestIcon)
                            },
                            boots = updatedBuild.boots?.let {
                                EquipmentGridItem(it, updatedBuild.bootsIcon)
                            },
                            mount = updatedBuild.mount?.let {
                                EquipmentGridItem(it, updatedBuild.mountIcon)
                            },
                            selectedSlot = selectedSlot?.name,
                            onSlotSelected = { slotName ->
                                selectedSlot = BuildEquipmentSlot.valueOf(slotName)
                            }
                        )
                        if (saveError != null) {
                            Text(
                                text = saveError!!,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = saveChanges,
                            enabled = !isSaving,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isSaving) "Saving..." else "Save Changes")
                        }
                    }

                    // Right pane: equipment lists (70%).
                    Column(
                        modifier = Modifier
                            .weight(0.7f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Select equipment to change",
                            style = MaterialTheme.typography.titleMedium
                        )

                        UpdateEquipmentPicker(
                            selectedSlot = selectedSlot,
                            state = state,
                            viewModel = viewModel
                        )
                    }
                }
            } else {
                // Portrait layout: keep the original vertical arrangement.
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
                    EquipmentGrid(
                        bag = updatedBuild.bag?.let {
                            EquipmentGridItem(it, updatedBuild.bagIcon)
                        },
                        helmet = updatedBuild.head?.let {
                            EquipmentGridItem(it, updatedBuild.headIcon)
                        },
                        cape = updatedBuild.cape?.let {
                            EquipmentGridItem(it, updatedBuild.capeIcon)
                        },
                        weapon = updatedBuild.firstHand?.let {
                            EquipmentGridItem(it, updatedBuild.firstHandIcon)
                        },
                        chest = updatedBuild.chest?.let {
                            EquipmentGridItem(it, updatedBuild.chestIcon)
                        },
                        boots = updatedBuild.boots?.let {
                            EquipmentGridItem(it, updatedBuild.bootsIcon)
                        },
                        mount = updatedBuild.mount?.let {
                            EquipmentGridItem(it, updatedBuild.mountIcon)
                        },
                        selectedSlot = selectedSlot?.name,
                        onSlotSelected = { slotName ->
                            selectedSlot = BuildEquipmentSlot.valueOf(slotName)
                        }
                    )
                    Text(
                        text = "Select equipment to change",
                        style = MaterialTheme.typography.titleMedium
                    )

                    UpdateEquipmentPicker(
                        selectedSlot = selectedSlot,
                        state = state,
                        viewModel = viewModel
                    )

                    if (saveError != null) {
                        Text(
                            text = saveError!!,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick = saveChanges,
                        enabled = !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isSaving) "Saving..." else "Save Changes")
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateEquipmentPicker(
    selectedSlot: BuildEquipmentSlot?,
    state: BuildUiState,
    viewModel: BuildViewModel
) {
    when (selectedSlot) {
        BuildEquipmentSlot.WEAPON -> {
            WeaponSelectionContent(
                state = state,
                viewModel = viewModel,
                edit = true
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
            Text(
                text = "Tap an equipment slot to choose a replacement.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}