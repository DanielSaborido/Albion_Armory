package com.example.albionarmory.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
    viewModel: NewBuildViewModel,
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
                        firstHandIcon = weapon.icon
                    )
                } else updatedBuild
            }
            BuildEquipmentSlot.HELMET -> {
                state.selectedHelmet?.let {
                    updatedBuild.copy(
                        head = it.name,
                        headIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.CHEST -> {
                state.selectedChest?.let {
                    updatedBuild.copy(
                        chest = it.name,
                        chestIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.BOOTS -> {
                state.selectedBoots?.let {
                    updatedBuild.copy(
                        boots = it.name,
                        bootsIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.CAPE -> {
                state.selectedCape?.let {
                    updatedBuild.copy(
                        cape = it.name,
                        capeIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.BAG -> {
                state.selectedBag?.let {
                    updatedBuild.copy(
                        bag = it.name,
                        bagIcon = it.icon
                    )
                } ?: updatedBuild
            }
            BuildEquipmentSlot.MOUNT -> {
                state.selectedMount?.let {
                    updatedBuild.copy(
                        mount = it.name,
                        mountIcon = it.icon
                    )
                } ?: updatedBuild
            }
            null -> updatedBuild
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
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
        Text(
            text = "Equipment",
            style = MaterialTheme.typography.titleLarge
        )
        UpdateEquipmentGrid(
            build = updatedBuild,
            selectedSlot = selectedSlot,
            onSlotSelected = { selectedSlot = it }
        )
        Text(
            text = "Select equipment to change",
            style = MaterialTheme.typography.titleMedium
        )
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
                    text = "Tap an equipment slot above to choose a replacement.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (saveError != null) {
            Text(
                text = saveError!!,
                color = MaterialTheme.colorScheme.error
            )
        }
        Button(
            onClick = {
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
            },
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isSaving) "Saving..." else "Save Changes")
        }
    }
}

@Composable
private fun UpdateEquipmentGrid(
    build: BuildEntity,
    selectedSlot: BuildEquipmentSlot?,
    onSlotSelected: (BuildEquipmentSlot) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UpdateEquipmentSlot(
                slotName = "Bag",
                itemName = build.bag,
                imageUrl = build.bagIcon,
                isSelected = selectedSlot == BuildEquipmentSlot.BAG,
                modifier = Modifier.weight(1f)
            ) {
                onSlotSelected(BuildEquipmentSlot.BAG)
            }
            UpdateEquipmentSlot(
                slotName = "Head",
                itemName = build.head,
                imageUrl = build.headIcon,
                isSelected = selectedSlot == BuildEquipmentSlot.HELMET,
                modifier = Modifier.weight(1f)
            ) {
                onSlotSelected(BuildEquipmentSlot.HELMET)
            }
            UpdateEquipmentSlot(
                slotName = "Cape",
                itemName = build.cape,
                imageUrl = build.capeIcon,
                isSelected = selectedSlot == BuildEquipmentSlot.CAPE,
                modifier = Modifier.weight(1f)
            ) {
                onSlotSelected(BuildEquipmentSlot.CAPE)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UpdateEquipmentSlot(
                slotName = "Weapon",
                itemName = build.firstHand,
                imageUrl = build.firstHandIcon,
                isSelected = selectedSlot == BuildEquipmentSlot.WEAPON,
                modifier = Modifier.weight(1f)
            ) {
                onSlotSelected(BuildEquipmentSlot.WEAPON)
            }
            UpdateEquipmentSlot(
                slotName = "Chest",
                itemName = build.chest,
                imageUrl = build.chestIcon,
                isSelected = selectedSlot == BuildEquipmentSlot.CHEST,
                modifier = Modifier.weight(1f)
            ) {
                onSlotSelected(BuildEquipmentSlot.CHEST)
            }
            UpdateEquipmentSlot(
                slotName = "Mount",
                itemName = build.mount,
                imageUrl = build.mountIcon,
                isSelected = selectedSlot == BuildEquipmentSlot.MOUNT,
                modifier = Modifier.weight(1f)
            ) {
                onSlotSelected(BuildEquipmentSlot.MOUNT)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))
            UpdateEquipmentSlot(
                slotName = "Boots",
                itemName = build.boots,
                imageUrl = build.bootsIcon,
                isSelected = selectedSlot == BuildEquipmentSlot.BOOTS,
                modifier = Modifier.weight(1f)
            ) {
                onSlotSelected(BuildEquipmentSlot.BOOTS)
            }
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun UpdateEquipmentSlot(
    slotName: String,
    itemName: String?,
    imageUrl: String?,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)?
) {
    Card(
        modifier = modifier
            .aspectRatio(0.9f)
            .clickable(
                enabled = onClick != null,
                onClick = { onClick?.invoke() }
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (slotName.isNotBlank()) {
                Text(
                    text = slotName,
                    style = MaterialTheme.typography.labelMedium
                )
            }
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = itemName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentScale = ContentScale.Fit
                )
            }
            if (itemName != null) {
                Text(
                    text = itemName,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}