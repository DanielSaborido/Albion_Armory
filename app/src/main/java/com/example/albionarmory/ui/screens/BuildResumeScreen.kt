package com.example.albionarmory.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.albionarmory.data.remote.EquipmentBonus
import com.example.albionarmory.data.remote.ItemStatsData
import com.example.albionarmory.data.remote.SpellGroupData
import com.example.albionarmory.ui.components.EquipSlot
import com.example.albionarmory.ui.components.EquipmentGrid
import com.example.albionarmory.ui.components.EquipmentGridItem
import com.example.albionarmory.ui.components.Load
import com.example.albionarmory.ui.components.dataOrNull

@Composable
fun BuildResumeScreen(
    viewModel: BuildViewModel,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
    readOnly: Boolean = false
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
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
            if (!readOnly) {
                OutlinedButton(onClick = onConfirm) {
                    Text("Confirm Build")
                }
            }
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val isLandscape = maxWidth > maxHeight

            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxSize(),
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
                            weapon = state[EquipSlot.MAIN_HAND].item?.let { EquipmentGridItem(it.name, it.icon) },
                            offWeapon = state[EquipSlot.OFF_HAND].item?.let { EquipmentGridItem(it.name, it.icon) },
                            helmet = state[EquipSlot.HELMET].item?.let { EquipmentGridItem(it.name, it.icon) },
                            chest = state[EquipSlot.CHEST].item?.let { EquipmentGridItem(it.name, it.icon) },
                            boots = state[EquipSlot.BOOTS].item?.let { EquipmentGridItem(it.name, it.icon) },
                            cape = state[EquipSlot.CAPE].item?.let { EquipmentGridItem(it.name, it.icon) },
                            bag = state[EquipSlot.BAG].item?.let { EquipmentGridItem(it.name, it.icon) },
                            mount = state[EquipSlot.MOUNT].item?.let { EquipmentGridItem(it.name, it.icon) },
                            mainHandWeapon = state[EquipSlot.MAIN_HAND].item
                        )
                        if (!readOnly) {
                            Button(
                                onClick = onConfirm,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Confirm Build")
                            }
                        }
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.7f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ResumeDetailsContent(state = state)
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
                        weapon = state[EquipSlot.MAIN_HAND].item?.let { EquipmentGridItem(it.name, it.icon) },
                        offWeapon = state[EquipSlot.OFF_HAND].item?.let { EquipmentGridItem(it.name, it.icon) },
                        helmet = state[EquipSlot.HELMET].item?.let { EquipmentGridItem(it.name, it.icon) },
                        chest = state[EquipSlot.CHEST].item?.let { EquipmentGridItem(it.name, it.icon) },
                        boots = state[EquipSlot.BOOTS].item?.let { EquipmentGridItem(it.name, it.icon) },
                        cape = state[EquipSlot.CAPE].item?.let { EquipmentGridItem(it.name, it.icon) },
                        bag = state[EquipSlot.BAG].item?.let { EquipmentGridItem(it.name, it.icon) },
                        mount = state[EquipSlot.MOUNT].item?.let { EquipmentGridItem(it.name, it.icon) },
                        mainHandWeapon = state[EquipSlot.MAIN_HAND].item
                    )
                    if (!readOnly) {
                        Button(
                            onClick = onConfirm,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Confirm Build")
                        }
                    }
                    ResumeDetailsContent(state = state)
                }
            }
        }
    }
}

@Composable
private fun ResumeDetailsContent(
    state: BuildUiState
) {
    CombinedBonusesSection(bonuses = state.combinedBonuses)
    Text(
        text = "Item Data",
        style = MaterialTheme.typography.titleLarge
    )
    state[EquipSlot.MAIN_HAND].item?.let {
        EquipmentDetailSection(
            title = "Weapon",
            itemName = it.name,
            spellGroups = state[EquipSlot.MAIN_HAND].spells.dataOrNull.orEmpty(),
            isLoading = state.slots.values.any { it.stats is Load.Loading },
            error = state.slots.values.any { it.stats is Load.Error }
        )
    }
    state[EquipSlot.OFF_HAND].item?.let {
        EquipmentDetailSection(
            title = "Off-hand",
            itemName = it.name,
            isLoading = state.slots.values.any { it.stats is Load.Loading },
            error = state.slots.values.any { it.stats is Load.Error },
            statsContent = { ItemStatsContent(state[EquipSlot.OFF_HAND].stats.dataOrNull.orEmpty()) }
        )
    }
    state[EquipSlot.HELMET].item?.let {
        EquipmentDetailSection(
            title = "Helmet",
            itemName = it.name,
            spellGroups = state[EquipSlot.HELMET].spells.dataOrNull.orEmpty(),
            isLoading = state.slots.values.any { it.stats is Load.Loading },
            error = state.slots.values.any { it.stats is Load.Error }
        )
    }
    state[EquipSlot.CHEST].item?.let {
        EquipmentDetailSection(
            title = "Chest",
            itemName = it.name,
            spellGroups = state[EquipSlot.CHEST].spells.dataOrNull.orEmpty(),
            isLoading = state.slots.values.any { it.stats is Load.Loading },
            error = state.slots.values.any { it.stats is Load.Error }
        )
    }
    state[EquipSlot.BOOTS].item?.let {
        EquipmentDetailSection(
            title = "Boots",
            itemName = it.name,
            spellGroups = state[EquipSlot.BOOTS].spells.dataOrNull.orEmpty(),
            isLoading = state.slots.values.any { it.stats is Load.Loading },
            error = state.slots.values.any { it.stats is Load.Error }
        )
    }
    state[EquipSlot.CAPE].item?.let {
        EquipmentDetailSection(
            title = "Cape",
            itemName = it.name,
            spellGroups = state[EquipSlot.CAPE].spells.dataOrNull.orEmpty(),
            isLoading = state.slots.values.any { it.stats is Load.Loading },
            error = state.slots.values.any { it.stats is Load.Error }
        )
    }
    state[EquipSlot.BAG].item?.let {
        EquipmentDetailSection(
            title = "Bag",
            itemName = it.name,
            spellGroups = state[EquipSlot.BAG].spells.dataOrNull.orEmpty(),
            isLoading = state.slots.values.any { it.stats is Load.Loading },
            error = state.slots.values.any { it.stats is Load.Error }
        )
    }
    state[EquipSlot.MOUNT].item?.let {
        EquipmentDetailSection(
            title = "Mount",
            itemName = it.name,
            isLoading = state.slots.values.any { it.stats is Load.Loading },
            error = state.slots.values.any { it.stats is Load.Error },
            statsContent = { ItemStatsContent(state[EquipSlot.MOUNT].stats.dataOrNull.orEmpty()) }
        )
    }
}

@Composable
fun CombinedBonusesSection(
    bonuses: List<EquipmentBonus>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = "Equipment Stats",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(12.dp))
        if (bonuses.isEmpty()) {
            Text(
                text = "No equipment bonuses available yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            bonuses.forEach { bonus ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = bonus.name,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = formatBonusValue(bonus.value, bonus.unit),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

private fun formatBonusValue(value: Double, unit: String): String {
    val formatted = if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        "%.2f".format(java.util.Locale.US, value)
    }
    return "$formatted$unit"
}

@Composable
private fun EquipmentDetailSection(
    title: String,
    itemName: String?,
    spellGroups: List<SpellGroupData> = emptyList(),
    isLoading: Boolean = false,
    error: Boolean = false,
    statsContent: @Composable (() -> Unit)? = null
) {
    var expanded by rememberSaveable(title) { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = itemName ?: "No item selected",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (expanded) "−" else "+",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))
                when {
                    itemName == null -> Text("No item selected.")
                    isLoading -> CircularProgressIndicator(
                        modifier = Modifier.size(24.dp)
                    )
                    error -> Text(
                        text = "error",
                        color = MaterialTheme.colorScheme.error
                    )
                    statsContent != null -> statsContent()
                    spellGroups.isNotEmpty() -> SpellGroupsContent(spellGroups)
                    else -> Text("No spell data available.")
                }
            }
        }
    }
}

@Composable
private fun SpellGroupsContent(spellGroups: List<SpellGroupData>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        spellGroups.forEach { group ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = group.slot,
                    style = MaterialTheme.typography.titleSmall
                )
                group.spells.forEach { spell ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!spell.icon.isNullOrBlank()) {
                            AsyncImage(
                                model = spell.icon,
                                contentDescription = spell.name,
                                modifier = Modifier.size(40.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                        Spacer(modifier = Modifier.size(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = spell.name,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = spell.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemStatsContent(itemStats: List<ItemStatsData>) {
    val firstStats = itemStats
        .firstOrNull()
        ?.stats
        ?.firstOrNull()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (firstStats == null) {
            Text("No stats available.")
        } else {
            firstStats.stats.forEach { stat ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stat.name)
                    Text(stat.value)
                }
            }
        }
    }
}