package com.example.albionarmory.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.SpellGroupData
import com.example.albionarmory.data.remote.SubcategoryData
import com.example.albionarmory.data.remote.WeaponData
import com.example.albionarmory.data.remote.WeaponStatsData
import com.example.albionarmory.ui.screens.BuildUiState
import com.example.albionarmory.ui.screens.BuildViewModel

enum class WeaponPieceSlot {
    FIRST_HAND,
    OFF_HAND
}

fun WeaponData.getWeaponSlot(): WeaponPieceSlot? {
    return when (subcategory?.name) {
        "Shield", "Torch", "Tome of Spells" -> WeaponPieceSlot.OFF_HAND
        else -> WeaponPieceSlot.FIRST_HAND
    }
}

fun SubcategoryData.getWeaponSlot(): WeaponPieceSlot? {
    return when (name) {
        "Shield", "Torch", "Tome of Spells" -> WeaponPieceSlot.OFF_HAND
        else -> WeaponPieceSlot.FIRST_HAND
    }
}

fun WeaponData.canEquipOffHand(): Boolean {
    return identifier.contains("_MAIN_", ignoreCase = true)
}

@Composable
fun WeaponSelectionContent(
    state: BuildUiState,
    viewModel: BuildViewModel,
    slot: WeaponPieceSlot
) {
    LaunchedEffect(Unit) {
        viewModel.loadCategories()
    }
    LaunchedEffect(slot) {
        viewModel.resetWeaponFamilySelection()
    }

    when {
        state.isLoadingCategories -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        state.categoriesError != null -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = state.categoriesError,
                    color = MaterialTheme.colorScheme.error
                )

                Button(
                    onClick = { viewModel.retryCategories() }
                ) {
                    Text("Retry")
                }
            }
        }
        else -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                state.categories.forEach { category ->
                    val visibleSubcategories = category.subcategories.filter {
                        it.getWeaponSlot() == slot
                    }
                    if (visibleSubcategories.isNotEmpty()) {
                        WeaponCategoryCard(
                            category = category,
                            subcategories = visibleSubcategories,
                            selectedCategoryId = state.selectedCategoryId,
                            selectedSubcategoryId = state.selectedSubcategoryId,
                            weapons = state.weapons,
                            isLoadingWeapons = state.isLoadingWeapons,
                            weaponsError = state.weaponsError,
                            selectedWeaponId = state.selectedWeapon?.id,
                            selectedOffWeaponId = state.selectedOffWeapon?.id,
                            expandedWeaponId = when (slot) {
                                WeaponPieceSlot.FIRST_HAND -> state.selectedWeapon?.id
                                WeaponPieceSlot.OFF_HAND -> state.selectedOffWeapon?.id
                            },
                            spellGroups = state.spellGroups,
                            isLoadingSpells = state.isLoadingSpells,
                            spellsError = state.spellsError,
                            weaponStats = when (slot) {
                                WeaponPieceSlot.FIRST_HAND -> state.weaponStats
                                WeaponPieceSlot.OFF_HAND -> state.offWeaponStats
                            },
                            isLoadingStats = when (slot) {
                                WeaponPieceSlot.FIRST_HAND -> state.isLoadingWeaponStats
                                WeaponPieceSlot.OFF_HAND -> state.isLoadingOffWeaponStats
                            },
                            statsError = when (slot) {
                                WeaponPieceSlot.FIRST_HAND -> state.weaponStatsError
                                WeaponPieceSlot.OFF_HAND -> state.offWeaponStatsError
                            },
                            onFamilySelected = viewModel::selectFamily,
                            onWeaponSelected = viewModel::selectWeapon
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeaponCategoryCard(
    category: CategoryData,
    subcategories: List<SubcategoryData>,
    selectedCategoryId: Int?,
    selectedSubcategoryId: Int?,
    weapons: List<WeaponData>,
    isLoadingWeapons: Boolean,
    weaponsError: String?,
    selectedWeaponId: Int?,
    selectedOffWeaponId: Int?,
    expandedWeaponId: Int?,
    spellGroups: List<SpellGroupData>,
    isLoadingSpells: Boolean,
    spellsError: String?,
    weaponStats: List<WeaponStatsData>,
    isLoadingStats: Boolean,
    statsError: String?,
    onFamilySelected: (CategoryData, SubcategoryData) -> Unit,
    onWeaponSelected: (WeaponData) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleMedium
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subcategories.forEach { subcategory ->
                    FilterChip(
                        selected = selectedSubcategoryId == subcategory.id,
                        onClick = {
                            onFamilySelected(category, subcategory)
                        },
                        label = {
                            Text(subcategory.name)
                        }
                    )
                }
            }
            if (selectedCategoryId == category.id && selectedSubcategoryId != null) {
                HorizontalDivider()
                when {
                    isLoadingWeapons -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    weaponsError != null -> {
                        Text(
                            text = weaponsError,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    weapons.isEmpty() -> {
                        Text(
                            text = "No weapons found for this family.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> {
                        weapons.forEach { weapon ->
                            val weaponSlot = weapon.getWeaponSlot()
                            val isSelectedForBuild = when (weaponSlot) {
                                WeaponPieceSlot.FIRST_HAND -> selectedWeaponId == weapon.id
                                WeaponPieceSlot.OFF_HAND -> selectedOffWeaponId == weapon.id
                                null -> false
                            }
                            val isExpanded = expandedWeaponId == weapon.id
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                WeaponItem(
                                    weapon = weapon,
                                    selected = isSelectedForBuild,
                                    expanded = isExpanded,
                                    onClick = {
                                        onWeaponSelected(weapon)
                                    }
                                )
                                if (isExpanded) {
                                    when (weaponSlot) {
                                        WeaponPieceSlot.FIRST_HAND -> {
                                            when {
                                                isLoadingSpells -> {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                                spellsError != null -> {
                                                    Text(
                                                        text = spellsError,
                                                        color = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                                else -> {
                                                    val thirdSlotSpells = spellGroups
                                                        .filter {
                                                            it.slot.contains("third", ignoreCase = true)
                                                        }
                                                        .flatMap { it.spells }
                                                    if (thirdSlotSpells.isEmpty()) {
                                                        Text(
                                                            text = "No third slot ability available.",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    } else {
                                                        thirdSlotSpells.forEach { spell ->
                                                            Card(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(start = 16.dp),
                                                                colors = CardDefaults.cardColors(
                                                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                                                )
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.padding(12.dp),
                                                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                                    verticalAlignment = Alignment.CenterVertically
                                                                ) {
                                                                    if (spell.icon != null) {
                                                                        AsyncImage(
                                                                            model = spell.icon,
                                                                            contentDescription = spell.name,
                                                                            modifier = Modifier.size(44.dp),
                                                                            contentScale = ContentScale.Fit
                                                                        )
                                                                    }

                                                                    Column(
                                                                        modifier = Modifier.weight(1f),
                                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                                    ) {
                                                                        Text(
                                                                            text = spell.name,
                                                                            style = MaterialTheme.typography.titleSmall
                                                                        )
                                                                        Text(
                                                                            text = spell.description.trim(),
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
                                        }
                                        WeaponPieceSlot.OFF_HAND -> {
                                            when {
                                                isLoadingStats -> {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                                statsError != null -> {
                                                    Text(
                                                        text = statsError,
                                                        color = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                                else -> {
                                                    WeaponStatsContent(weaponStats)
                                                }
                                            }
                                        }
                                        null -> Unit
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeaponItem(
    weapon: WeaponData,
    selected: Boolean,
    expanded: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = weapon.icon,
                contentDescription = weapon.name,
                modifier = Modifier.size(52.dp),
                contentScale = ContentScale.Fit
            )
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = weapon.name,
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Icon(
                imageVector = if (expanded) {
                    Icons.Default.ArrowUpward
                } else {
                    Icons.Default.ArrowDownward
                },
                contentDescription = if (expanded) {
                    "Collapse weapon abilities"
                } else {
                    "Show weapon abilities"
                },
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun WeaponSpellPanel(
    spellGroups: List<SpellGroupData>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Weapon Spells",
                style = MaterialTheme.typography.titleMedium
            )
            if (spellGroups.isEmpty()) {
                Text("No spells available.")
            } else {
                spellGroups.forEach { group ->
                    Text(
                        text = group.slot,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    group.spells.forEach { spell ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            spell.icon?.let { icon ->
                                AsyncImage(
                                    model = icon,
                                    contentDescription = spell.name,
                                    modifier = Modifier.size(44.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = spell.name,
                                    style = MaterialTheme.typography.titleSmall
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
}

@Composable
private fun WeaponStatsContent(
    accessoryStats: List<WeaponStatsData>
) {
    val firstStats = accessoryStats
        .firstOrNull()
        ?.stats
        ?.firstOrNull()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Off Hand Stats",
                style = MaterialTheme.typography.titleMedium
            )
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
}