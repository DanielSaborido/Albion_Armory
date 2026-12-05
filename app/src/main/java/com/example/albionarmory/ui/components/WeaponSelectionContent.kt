package com.example.albionarmory.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.SpellGroupData
import com.example.albionarmory.data.remote.SubcategoryData
import com.example.albionarmory.data.remote.WeaponData
import com.example.albionarmory.ui.screens.BuildUiState
import com.example.albionarmory.ui.screens.BuildViewModel
import kotlin.collections.forEach

@Composable
fun WeaponSelectionContent(
    state: BuildUiState,
    viewModel: BuildViewModel,
    edit: Boolean = false
) {
    when {
        state.isLoadingCategories -> {
            Box(
                modifier = Modifier.fillMaxSize(),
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
                    text = state.categoriesError ?: "Unknown error",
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
            if (!edit) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Select a weapon to see its variants",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    items(
                        items = state.categories,
                        key = { it.id }
                    ) { category ->
                        WeaponCategoryCard(
                            category = category,
                            selectedCategoryId = state.selectedCategoryId,
                            selectedSubcategoryId = state.selectedSubcategoryId,
                            weapons = state.weapons,
                            isLoadingWeapons = state.isLoadingWeapons,
                            weaponsError = state.weaponsError,
                            selectedWeaponId = state.selectedWeaponId,
                            spellGroups = state.spellGroups,
                            isLoadingSpells = state.isLoadingSpells,
                            spellsError = state.spellsError,
                            onFamilySelected = viewModel::selectFamily,
                            onWeaponSelected = viewModel::selectWeapon
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    state.categories.forEach { category ->
                        WeaponCategoryCard(
                            category = category,
                            selectedCategoryId = state.selectedCategoryId,
                            selectedSubcategoryId = state.selectedSubcategoryId,
                            weapons = state.weapons,
                            isLoadingWeapons = state.isLoadingWeapons,
                            weaponsError = state.weaponsError,
                            selectedWeaponId = state.selectedWeaponId,
                            spellGroups = state.spellGroups,
                            isLoadingSpells = state.isLoadingSpells,
                            spellsError = state.spellsError,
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
    selectedCategoryId: Int?,
    selectedSubcategoryId: Int?,
    weapons: List<WeaponData>,
    isLoadingWeapons: Boolean,
    weaponsError: String?,
    selectedWeaponId: Int?,
    spellGroups: List<SpellGroupData>,
    isLoadingSpells: Boolean,
    spellsError: String?,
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
                category.subcategories.forEach { subcategory ->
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
                            text = weaponsError?: "Unknown error",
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
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                WeaponItem(
                                    weapon = weapon,
                                    selected = selectedWeaponId == weapon.id,
                                    onClick = {
                                        onWeaponSelected(weapon)
                                    }
                                )
                                if (selectedWeaponId == weapon.id) {
                                    when {
                                        isLoadingSpells -> {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        spellsError != null -> {
                                            Text(
                                                text = spellsError?: "Unknown error",
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                        else -> {
                                            val thirdSlotSpells = spellGroups
                                                .filter {
                                                    it.slot.contains(
                                                        "third",
                                                        ignoreCase = true
                                                    )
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
                imageVector = if (selected) {
                    Icons.Default.ArrowUpward
                } else {
                    Icons.Default.ArrowDownward
                },
                contentDescription = if (selected) {
                    "Collapse weapon abilities"
                } else {
                    "Show weapon abilities"
                },
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}