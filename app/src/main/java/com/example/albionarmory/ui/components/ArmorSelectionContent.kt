package com.example.albionarmory.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.albionarmory.data.remote.ArmorData
import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.SpellGroupData
import com.example.albionarmory.data.remote.SubcategoryData
import com.example.albionarmory.ui.screens.BuildUiState
import com.example.albionarmory.ui.screens.BuildViewModel

enum class ArmorPieceSlot {
    HELMET,
    CHEST,
    BOOTS
}

fun ArmorData.getEquipmentSlot(): ArmorPieceSlot? {
    return when (subcategory?.name) {
        "Cowl", "Hoods", "Helmets", "Cap" ->
            ArmorPieceSlot.HELMET
        "Robes", "Jackets", "Armors", "Garb" ->
            ArmorPieceSlot.CHEST
        "Sandals", "Shoes", "Boots", "Workboots" ->
            ArmorPieceSlot.BOOTS
        else -> null
    }
}

fun SubcategoryData.getEquipmentSlot(): ArmorPieceSlot? {
    return when (name) {
        "Cowl", "Hoods", "Helmets", "Cap" ->
            ArmorPieceSlot.HELMET
        "Robes", "Jackets", "Armors", "Garb" ->
            ArmorPieceSlot.CHEST
        "Sandals", "Shoes", "Boots", "Workboots" ->
            ArmorPieceSlot.BOOTS
        else -> null
    }
}

@Composable
fun ArmorSelectionContent(
    state: BuildUiState,
    viewModel: BuildViewModel,
    slot: ArmorPieceSlot? = null
) {
    LaunchedEffect(Unit) {
        viewModel.loadArmorCategories()
    }
    LaunchedEffect(slot) {
        if (slot != null) {
            viewModel.resetArmorFamilySelection()
        }
    }
    when {
        state.isLoadingArmorCategories -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        state.armorCategoriesError != null -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = state.armorCategoriesError ?: "Unknown error",
                    color = MaterialTheme.colorScheme.error
                )
                Button(
                    onClick = { viewModel.retryArmorCategories() }
                ) {
                    Text("Retry")
                }
            }
        }
        else -> {
            if (slot == null) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Select an armor to see its variants",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Your selected armor",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ArmorSummarySlot(
                                    modifier = Modifier.weight(1f),
                                    title = "Helmet",
                                    armor = state.selectedHelmet
                                )
                                ArmorSummarySlot(
                                    modifier = Modifier.weight(1f),
                                    title = "Chest",
                                    armor = state.selectedChest
                                )
                                ArmorSummarySlot(
                                    modifier = Modifier.weight(1f),
                                    title = "Boots",
                                    armor = state.selectedBoots
                                )
                            }
                        }
                    }
                    items(
                        items = state.armorCategories,
                        key = { it.id }
                    ) { category ->
                        val visibleSubcategories = category.subcategories
                        if (visibleSubcategories.isNotEmpty()) {
                            ArmorCategoryCard(
                                category = category,
                                subcategories = visibleSubcategories,
                                selectedCategoryId = state.selectedArmorCategoryId,
                                selectedSubcategoryId = state.selectedArmorSubcategoryId,
                                armors = state.armors,
                                isLoadingArmors = state.isLoadingArmors,
                                armorsError = state.armorsError,
                                selectedHelmetId = state.selectedHelmet?.id,
                                selectedChestId = state.selectedChest?.id,
                                selectedBootsId = state.selectedBoots?.id,
                                expandedArmorId = state.selectedArmorId,
                                spellGroups = state.armorSpellGroups,
                                isLoadingSpells = state.isLoadingArmorSpells,
                                spellsError = state.armorSpellsError,
                                onFamilySelected = viewModel::selectArmorFamily,
                                onArmorSelected = viewModel::selectArmor
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    state.armorCategories.forEach { category ->
                        val visibleSubcategories = category.subcategories.filter {
                            it.getEquipmentSlot() == slot
                        }
                        if (visibleSubcategories.isNotEmpty()) {
                            ArmorCategoryCard(
                                category = category,
                                subcategories = visibleSubcategories,
                                selectedCategoryId = state.selectedArmorCategoryId,
                                selectedSubcategoryId = state.selectedArmorSubcategoryId,
                                armors = state.armors,
                                isLoadingArmors = state.isLoadingArmors,
                                armorsError = state.armorsError,
                                selectedHelmetId = state.selectedHelmet?.id,
                                selectedChestId = state.selectedChest?.id,
                                selectedBootsId = state.selectedBoots?.id,
                                expandedArmorId = state.selectedArmorId,
                                spellGroups = state.armorSpellGroups,
                                isLoadingSpells = state.isLoadingArmorSpells,
                                spellsError = state.armorSpellsError,
                                onFamilySelected = viewModel::selectArmorFamily,
                                onArmorSelected = viewModel::selectArmor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArmorSummarySlot(
    modifier: Modifier = Modifier,
    title: String,
    armor: ArmorData?
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (armor != null) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge
            )
            if (armor != null) {
                AsyncImage(
                    model = armor.icon,
                    contentDescription = armor.name,
                    modifier = Modifier.size(44.dp),
                    contentScale = ContentScale.Fit
                )
                Text(
                    text = armor.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else {
                Text(
                    text = "Not selected",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ArmorCategoryCard(
    category: CategoryData,
    subcategories: List<SubcategoryData>,
    selectedCategoryId: Int?,
    selectedSubcategoryId: Int?,
    armors: List<ArmorData>,
    isLoadingArmors: Boolean,
    armorsError: String?,
    selectedHelmetId: Int?,
    selectedChestId: Int?,
    selectedBootsId: Int?,
    expandedArmorId: Int?,
    spellGroups: List<SpellGroupData>,
    isLoadingSpells: Boolean,
    spellsError: String?,
    onFamilySelected: (CategoryData, SubcategoryData) -> Unit,
    onArmorSelected: (ArmorData) -> Unit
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
            if (
                selectedCategoryId == category.id &&
                selectedSubcategoryId != null
            ) {
                HorizontalDivider()
                when {
                    isLoadingArmors -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    armorsError != null -> {
                        Text(
                            text = armorsError,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    armors.isEmpty() -> {
                        Text(
                            text = "No armors found for this family.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> {
                        armors.forEach { armor ->
                            val equipmentSlot = armor.getEquipmentSlot()
                            val isSelectedForBuild = when (equipmentSlot) {
                                ArmorPieceSlot.HELMET -> selectedHelmetId == armor.id
                                ArmorPieceSlot.CHEST -> selectedChestId == armor.id
                                ArmorPieceSlot.BOOTS -> selectedBootsId == armor.id
                                null -> false
                            }
                            val isExpanded = expandedArmorId == armor.id

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ArmorItem(
                                    armor = armor,
                                    selected = isSelectedForBuild,
                                    expanded = isExpanded,
                                    onClick = {
                                        onArmorSelected(armor)
                                    }
                                )

                                if (isExpanded) {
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
                                            val selectedArmorSpell = spellGroups
                                                .filterNot { it.slot.equals("Passive", ignoreCase = true) }
                                                .flatMap { it.spells }
                                                .lastOrNull()
                                            selectedArmorSpell?.let { spell ->
                                                Card(
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(12.dp),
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
                                                        Spacer(
                                                            modifier = Modifier.width(12.dp)
                                                        )
                                                        Column {
                                                            Text(
                                                                text = spell.name,
                                                                style = MaterialTheme.typography.titleMedium
                                                            )
                                                            Text(
                                                                text = spell.description,
                                                                style = MaterialTheme.typography.bodyMedium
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

@Composable
private fun ArmorItem(
    armor: ArmorData,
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
                model = armor.icon,
                contentDescription = armor.name,
                modifier = Modifier.size(52.dp),
                contentScale = ContentScale.Fit
            )
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = armor.name,
                    style = MaterialTheme.typography.titleSmall
                )
                if (selected) {
                    Text(
                        text = "Selected for build",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Icon(
                imageVector = if (expanded) {
                    Icons.Default.ArrowUpward
                } else {
                    Icons.Default.ArrowDownward
                },
                contentDescription = if (expanded) {
                    "Hide armor ability"
                } else {
                    "Show armor ability"
                },
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}