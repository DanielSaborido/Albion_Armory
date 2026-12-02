package com.example.albionarmory.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.albionarmory.data.remote.AccessoryData
import com.example.albionarmory.data.remote.AccessoryStatsData
import com.example.albionarmory.data.remote.ArmorData
import com.example.albionarmory.data.remote.EquipmentBonus
import com.example.albionarmory.data.remote.SpellGroupData
import com.example.albionarmory.data.remote.WeaponData

@Composable
fun BuildResumeScreen(
    viewModel: NewBuildViewModel,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onBack) {
                Text(
                    "Back",
                    modifier = Modifier
                        .padding(8.dp)
                )
            }
            Text(
                text = "Review Build",
                style = MaterialTheme.typography.headlineSmall
            )
        }
        Text(
            text = "Equipment",
            style = MaterialTheme.typography.titleLarge
        )
        EquipmentGrid(
            bag = state.selectedBag,
            helmet = state.selectedHelmet,
            cape = state.selectedCape,
            weapon = state.weapons.firstOrNull {
                it.id == state.selectedWeaponId
            },
            chest = state.selectedChest,
            boots = state.selectedBoots,
            mount = state.selectedMount
        )
        Text(
            text = "Equipment bonuses",
            style = MaterialTheme.typography.titleLarge
        )
        CombinedBonusesSection(
            bonuses = state.combinedBonuses
        )
        Text(
            text = "Item details",
            style = MaterialTheme.typography.titleLarge
        )
        EquipmentDetailSection(
            title = "Weapon",
            itemName = state.weapons.firstOrNull {
                it.id == state.selectedWeaponId
            }?.name,
            spellGroups = state.spellGroups,
            isLoading = state.isLoadingSpells,
            error = state.spellsError
        )
        EquipmentDetailSection(
            title = "Helmet",
            itemName = state.selectedHelmet?.name,
            spellGroups = state.helmetSpellGroups,
            isLoading = state.isLoadingHelmetSpells,
            error = state.helmetSpellsError
        )
        EquipmentDetailSection(
            title = "Chest",
            itemName = state.selectedChest?.name,
            spellGroups = state.chestSpellGroups,
            isLoading = state.isLoadingChestSpells,
            error = state.chestSpellsError
        )
        EquipmentDetailSection(
            title = "Boots",
            itemName = state.selectedBoots?.name,
            spellGroups = state.bootsSpellGroups,
            isLoading = state.isLoadingBootsSpells,
            error = state.bootsSpellsError
        )
        EquipmentDetailSection(
            title = "Cape",
            itemName = state.selectedCape?.name,
            spellGroups = state.capeSpellGroups,
            isLoading = state.isLoadingCapeSpells,
            error = state.capeSpellsError
        )
        EquipmentDetailSection(
            title = "Bag",
            itemName = state.selectedBag?.name,
            spellGroups = state.bagSpellGroups,
            isLoading = state.isLoadingBagSpells,
            error = state.bagSpellsError
        )
        EquipmentDetailSection(
            title = "Mount",
            itemName = state.selectedMount?.name,
            isLoading = state.isLoadingAccessoryStats,
            error = state.accessoryStatsError,
            statsContent = {
                MountStatsContent(state.accessoryStats)
            }
        )
        Button(
            onClick = onConfirm,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Confirm Build")
        }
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
            text = "Combined Equipment Bonuses",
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

private fun formatBonusValue(
    value: Double,
    unit: String
): String {
    val formatted = if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        "%.2f".format(java.util.Locale.US, value)
    }
    return "$formatted$unit"
}

@Composable
private fun EquipmentGrid(
    bag: AccessoryData?,
    helmet: ArmorData?,
    cape: AccessoryData?,
    weapon: WeaponData?,
    chest: ArmorData?,
    boots: ArmorData?,
    mount: AccessoryData?
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EquipmentSlot("Bag", bag?.name, bag?.icon, Modifier.weight(1f))
            EquipmentSlot("Head", helmet?.name, helmet?.icon, Modifier.weight(1f))
            EquipmentSlot("Cape", cape?.name, cape?.icon, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EquipmentSlot("Weapon", weapon?.name, weapon?.icon, Modifier.weight(1f))
            EquipmentSlot("Chest", chest?.name, chest?.icon, Modifier.weight(1f))
            EquipmentSlot("Mount", mount?.name, mount?.icon, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(modifier = Modifier.weight(1f))
            EquipmentSlot("Boots", boots?.name, boots?.icon, Modifier.weight(1f))
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun EquipmentSlot(
    slotName: String,
    itemName: String?,
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.aspectRatio(0.9f),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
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

@Composable
private fun EquipmentDetailSection(
    title: String,
    itemName: String?,
    spellGroups: List<SpellGroupData> = emptyList(),
    isLoading: Boolean = false,
    error: String? = null,
    statsContent: (@Composable () -> Unit)? = null
) {
    var expanded by rememberSaveable(title) {
        mutableStateOf(false)
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    expanded = !expanded
                }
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
                    itemName == null -> {
                        Text("No item selected.")
                    }
                    isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    error != null -> {
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    statsContent != null -> {
                        statsContent()
                    }
                    spellGroups.isNotEmpty() -> {
                        SpellGroupsContent(spellGroups)
                    }
                    else -> {
                        Text("No spell data available.")
                    }
                }
            }
        }
    }
}

@Composable
private fun SpellGroupsContent(
    spellGroups: List<SpellGroupData>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        spellGroups.forEach { group ->
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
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
private fun MountStatsContent(
    stats: List<AccessoryStatsData>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        stats.forEach { enchantment ->
            Text(
                text = "Enchantment ${enchantment.enchantment}",
                style = MaterialTheme.typography.titleSmall
            )
            enchantment.stats.forEach { quality ->
                Text(
                    text = quality.quality,
                    style = MaterialTheme.typography.bodyMedium
                )
                quality.stats.forEach { stat ->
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
}