package com.example.albionarmory.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.albionarmory.data.local.entity.BuildEntity
import com.example.albionarmory.data.remote.ItemData
import com.example.albionarmory.data.repository.BuildRepository
import com.example.albionarmory.ui.components.EquipSlot
import com.example.albionarmory.ui.components.EquipmentGrid
import com.example.albionarmory.ui.components.EquipmentGridItem
import com.example.albionarmory.ui.components.Load
import com.example.albionarmory.ui.components.SlotSelectionContent
import kotlinx.coroutines.launch

enum class BuildEquipmentSlot {
    WEAPON,
    OFF_WEAPON,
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
    LaunchedEffect(build.id) {
        viewModel.loadSavedBuild(build.id)
    }
    var updatedBuild = remember(build, state.slots, state.savedBuild) {
        build.applyState(state)
    }
    var selectedSlot by rememberSaveable {
        mutableStateOf<BuildEquipmentSlot?>(null)
    }
    var isSaving by rememberSaveable { mutableStateOf(false) }
    var saveError by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(
        selectedSlot,
        state[EquipSlot.MAIN_HAND].item?.id,
        state[EquipSlot.OFF_HAND].item?.id,
        state[EquipSlot.HELMET].item?.id,
        state[EquipSlot.CHEST].item?.id,
        state[EquipSlot.BOOTS].item?.id,
        state[EquipSlot.CAPE].item?.id,
        state[EquipSlot.BAG].item?.id,
        state[EquipSlot.MOUNT].item?.id
    ) {
        updatedBuild = when (selectedSlot) {
            BuildEquipmentSlot.WEAPON -> {
                state[EquipSlot.MAIN_HAND].item?.let {
                    updatedBuild.copy(
                        firstHand = it.name,
                        firstHandId = it.id,
                        firstHandIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.OFF_WEAPON -> {
                state[EquipSlot.OFF_HAND].item?.let {
                    updatedBuild.copy(
                        secondHand = it.name,
                        secondHandId = it.id,
                        secondHandIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.HELMET -> {
                state[EquipSlot.HELMET].item?.let {
                    updatedBuild.copy(
                        head = it.name,
                        headId = it.id,
                        headIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.CHEST -> {
                state[EquipSlot.CHEST].item?.let {
                    updatedBuild.copy(
                        chest = it.name,
                        chestId = it.id,
                        chestIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.BOOTS -> {
                state[EquipSlot.BOOTS].item?.let {
                    updatedBuild.copy(
                        boots = it.name,
                        bootsId = it.id,
                        bootsIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.CAPE -> {
                state[EquipSlot.CAPE].item?.let {
                    updatedBuild.copy(
                        cape = it.name,
                        capeId = it.id,
                        capeIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.BAG -> {
                state[EquipSlot.BAG].item?.let {
                    updatedBuild.copy(
                        bag = it.name,
                        bagId = it.id,
                        bagIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.MOUNT -> {
                state[EquipSlot.MOUNT].item?.let {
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
                OutlinedButton(onClick = saveChanges) {
                    Text("Save Changes")
                }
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
                            bag = updatedBuild.bag?.let { EquipmentGridItem(it, updatedBuild.bagIcon) },
                            helmet = updatedBuild.head?.let { EquipmentGridItem(it, updatedBuild.headIcon) },
                            cape = updatedBuild.cape?.let { EquipmentGridItem(it, updatedBuild.capeIcon) },
                            weapon = updatedBuild.firstHand?.let { EquipmentGridItem(it, updatedBuild.firstHandIcon) },
                            chest = updatedBuild.chest?.let { EquipmentGridItem(it, updatedBuild.chestIcon) },
                            offWeapon = updatedBuild.secondHand?.let { EquipmentGridItem(it, updatedBuild.secondHandIcon) },
                            boots = updatedBuild.boots?.let { EquipmentGridItem(it, updatedBuild.bootsIcon) },
                            mount = updatedBuild.mount?.let { EquipmentGridItem(it, updatedBuild.mountIcon) },
                            selectedSlot = selectedSlot?.name,
                            onSlotSelected = { slotName ->
                                selectedSlot = BuildEquipmentSlot.valueOf(slotName)
                            },
                            mainHandWeapon = state[EquipSlot.MAIN_HAND].item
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
                        bag = updatedBuild.bag?.let { EquipmentGridItem(it, updatedBuild.bagIcon) },
                        helmet = updatedBuild.head?.let { EquipmentGridItem(it, updatedBuild.headIcon) },
                        cape = updatedBuild.cape?.let { EquipmentGridItem(it, updatedBuild.capeIcon) },
                        weapon = updatedBuild.firstHand?.let { EquipmentGridItem(it, updatedBuild.firstHandIcon) },
                        offWeapon = updatedBuild.secondHand?.let { EquipmentGridItem(it, updatedBuild.secondHandIcon) },
                        chest = updatedBuild.chest?.let { EquipmentGridItem(it, updatedBuild.chestIcon) },
                        boots = updatedBuild.boots?.let { EquipmentGridItem(it, updatedBuild.bootsIcon) },
                        mount = updatedBuild.mount?.let { EquipmentGridItem(it, updatedBuild.mountIcon) },
                        selectedSlot = selectedSlot?.name,
                        onSlotSelected = { slotName ->
                            selectedSlot = BuildEquipmentSlot.valueOf(slotName)
                        },
                        mainHandWeapon = state[EquipSlot.MAIN_HAND].item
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
            SlotSelectionContent(
                state = state,
                viewModel = viewModel,
                slot = EquipSlot.MAIN_HAND
            )
        }
        BuildEquipmentSlot.OFF_WEAPON -> {
            SlotSelectionContent(
                state = state,
                viewModel = viewModel,
                slot = EquipSlot.OFF_HAND
            )
        }
        BuildEquipmentSlot.HELMET -> {
            SlotSelectionContent(
                state = state,
                viewModel = viewModel,
                slot = EquipSlot.HELMET
            )
        }
        BuildEquipmentSlot.CHEST -> {
            SlotSelectionContent(
                state = state,
                viewModel = viewModel,
                slot = EquipSlot.CHEST
            )
        }
        BuildEquipmentSlot.BOOTS -> {
            SlotSelectionContent(
                state = state,
                viewModel = viewModel,
                slot = EquipSlot.BOOTS
            )
        }
        BuildEquipmentSlot.CAPE -> {
            SlotSelectionContent(
                state = state,
                viewModel = viewModel,
                slot = EquipSlot.CAPE
            )
        }
        BuildEquipmentSlot.BAG -> {
            SlotSelectionContent(
                state = state,
                viewModel = viewModel,
                slot = EquipSlot.BAG
            )
        }
        BuildEquipmentSlot.MOUNT -> {
            SlotSelectionContent(
                state = state,
                viewModel = viewModel,
                slot = EquipSlot.MOUNT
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

private fun BuildEntity.applyState(state: BuildUiState): BuildEntity {
    val loaded = state.savedBuild is Load.Success

    fun <T> field(item: ItemData?, old: T?, get: (ItemData) -> T): T? = when {
        item != null -> get(item)
        loaded -> null
        else -> old
    }

    val main = state[EquipSlot.MAIN_HAND].item
    val off = state[EquipSlot.OFF_HAND].item
    val helmet = state[EquipSlot.HELMET].item
    val chest = state[EquipSlot.CHEST].item
    val boots = state[EquipSlot.BOOTS].item
    val cape = state[EquipSlot.CAPE].item
    val bag = state[EquipSlot.BAG].item
    val mount = state[EquipSlot.MOUNT].item

    return copy(
        firstHand = field(main, firstHand) { it.name },
        firstHandId = field(main, firstHandId) { it.id },
        firstHandIcon = field(main, firstHandIcon) { it.icon },
        secondHand = field(off, secondHand) { it.name },
        secondHandId = field(off, secondHandId) { it.id },
        secondHandIcon = field(off, secondHandIcon) { it.icon },
        head = field(helmet, head) { it.name },
        headId = field(helmet, headId) { it.id },
        headIcon = field(helmet, headIcon) { it.icon },
        chest = field(chest, this.chest) { it.name },
        chestId = field(chest, chestId) { it.id },
        chestIcon = field(chest, chestIcon) { it.icon },
        boots = field(boots, this.boots) { it.name },
        bootsId = field(boots, bootsId) { it.id },
        bootsIcon = field(boots, bootsIcon) { it.icon },
        cape = field(cape, this.cape) { it.name },
        capeId = field(cape, capeId) { it.id },
        capeIcon = field(cape, capeIcon) { it.icon },
        bag = field(bag, this.bag) { it.name },
        bagId = field(bag, bagId) { it.id },
        bagIcon = field(bag, bagIcon) { it.icon },
        mount = field(mount, this.mount) { it.name },
        mountId = field(mount, mountId) { it.id },
        mountIcon = field(mount, mountIcon) { it.icon }
    )
}