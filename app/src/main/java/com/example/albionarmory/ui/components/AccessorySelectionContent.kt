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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.albionarmory.data.remote.AccessoryData
import com.example.albionarmory.data.remote.AccessoryStatsData
import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.SpellGroupData
import com.example.albionarmory.data.remote.SubcategoryData
import com.example.albionarmory.ui.screens.BuildUiState
import com.example.albionarmory.ui.screens.BuildViewModel

enum class AccessoryPieceSlot {
    CAPE,
    BAG,
    MOUNT
}

fun AccessoryData.getAccessorySlot(): AccessoryPieceSlot? {
    return when (category?.name) {
        "Cape" -> AccessoryPieceSlot.CAPE
        "Bag" -> AccessoryPieceSlot.BAG
        "Mount" -> AccessoryPieceSlot.MOUNT
        else -> null
    }
}

fun CategoryData.getAccessorySlot(): AccessoryPieceSlot? {
    return when (name.trim().lowercase()) {
        "cape", "capes" -> AccessoryPieceSlot.CAPE
        "bag", "bags" -> AccessoryPieceSlot.BAG
        "mount", "mounts" -> AccessoryPieceSlot.MOUNT
        else -> null
    }
}

@Composable
fun AccessorySelectionContent(
    state: BuildUiState,
    viewModel: BuildViewModel,
    slot: AccessoryPieceSlot? = null
) {
    LaunchedEffect(Unit) {
        viewModel.loadAccessoryCategories()
    }
    when {
        state.isLoadingAccessoryCategories -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        state.accessoryCategoriesError != null -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = state.accessoryCategoriesError,
                    color = MaterialTheme.colorScheme.error
                )
                Button(
                    onClick = {
                        viewModel.retryAccessoryCategories()
                    }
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
                            text = "Select a cape, bag and mount",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Your selected accessories",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AccessorySummarySlot(
                                    modifier = Modifier.weight(1f),
                                    title = "Cape",
                                    accessory = state.selectedCape
                                )
                                AccessorySummarySlot(
                                    modifier = Modifier.weight(1f),
                                    title = "Bag",
                                    accessory = state.selectedBag
                                )
                                AccessorySummarySlot(
                                    modifier = Modifier.weight(1f),
                                    title = "Mount",
                                    accessory = state.selectedMount
                                )
                            }
                        }
                    }
                    items(
                        items = state.accessoryCategories,
                        key = { it.id }
                    ) { category ->
                        val visibleSubcategories = category.subcategories
                        if (visibleSubcategories.isNotEmpty()) {
                            AccessoryCategoryCard(
                                category = category,
                                subcategories = visibleSubcategories,
                                selectedCategoryId = state.selectedAccessoryCategoryId,
                                selectedSubcategoryId = state.selectedAccessorySubcategoryId,
                                accessories = state.accessories,
                                isLoadingAccessories = state.isLoadingAccessories,
                                accessoriesError = state.accessoriesError,
                                selectedCapeId = state.selectedCape?.id,
                                selectedBagId = state.selectedBag?.id,
                                selectedMountId = state.selectedMount?.id,
                                expandedAccessoryId = state.selectedAccessoryId,
                                spellGroups = state.accessorySpellGroups,
                                isLoadingSpells = state.isLoadingAccessorySpells,
                                spellsError = state.accessorySpellsError,
                                accessoryStats = state.accessoryStats,
                                isLoadingStats = state.isLoadingAccessoryStats,
                                statsError = state.accessoryStatsError,
                                onFamilySelected = viewModel::selectAccessoryFamily,
                                onAccessorySelected = viewModel::selectAccessory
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
                    state.accessoryCategories
                        .filter { it.getAccessorySlot() == slot }
                        .forEach { category ->
                            AccessoryCategoryCard(
                                category = category,
                                subcategories = category.subcategories,
                                selectedCategoryId = state.selectedAccessoryCategoryId,
                                selectedSubcategoryId = state.selectedAccessorySubcategoryId,
                                accessories = state.accessories,
                                isLoadingAccessories = state.isLoadingAccessories,
                                accessoriesError = state.accessoriesError,
                                selectedCapeId = state.selectedCape?.id,
                                selectedBagId = state.selectedBag?.id,
                                selectedMountId = state.selectedMount?.id,
                                expandedAccessoryId = state.selectedAccessoryId,
                                spellGroups = state.accessorySpellGroups,
                                isLoadingSpells = state.isLoadingAccessorySpells,
                                spellsError = state.accessorySpellsError,
                                accessoryStats = state.accessoryStats,
                                isLoadingStats = state.isLoadingAccessoryStats,
                                statsError = state.accessoryStatsError,
                                onFamilySelected = viewModel::selectAccessoryFamily,
                                onAccessorySelected = viewModel::selectAccessory
                            )
                        }
                }
            }
        }
    }
}

@Composable
private fun AccessorySummarySlot(
    modifier: Modifier = Modifier,
    title: String,
    accessory: AccessoryData?
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (accessory != null) {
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
            if (accessory != null) {
                AsyncImage(
                    model = accessory.icon,
                    contentDescription = accessory.name,
                    modifier = Modifier.size(44.dp),
                    contentScale = ContentScale.Fit
                )
                Text(
                    text = accessory.name,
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
private fun AccessoryCategoryCard(
    category: CategoryData,
    subcategories: List<SubcategoryData>,
    selectedCategoryId: Int?,
    selectedSubcategoryId: Int?,
    accessories: List<AccessoryData>,
    isLoadingAccessories: Boolean,
    accessoriesError: String?,
    selectedCapeId: Int?,
    selectedBagId: Int?,
    selectedMountId: Int?,
    expandedAccessoryId: Int?,
    spellGroups: List<SpellGroupData>,
    isLoadingSpells: Boolean,
    spellsError: String?,
    accessoryStats: List<AccessoryStatsData>,
    isLoadingStats: Boolean,
    statsError: String?,
    onFamilySelected: (CategoryData, SubcategoryData) -> Unit,
    onAccessorySelected: (AccessoryData) -> Unit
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
                    isLoadingAccessories -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    accessoriesError != null -> {
                        Text(
                            text = accessoriesError,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    accessories.isEmpty() -> {
                        Text(
                            text = "No accessories found for this family.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    else -> {
                        accessories.forEach { accessory ->
                            val accessorySlot = accessory.getAccessorySlot()
                            val isSelectedForBuild = when (accessorySlot) {
                                AccessoryPieceSlot.CAPE -> selectedCapeId == accessory.id
                                AccessoryPieceSlot.BAG -> selectedBagId == accessory.id
                                AccessoryPieceSlot.MOUNT -> selectedMountId == accessory.id
                                null -> false
                            }
                            val isExpanded = expandedAccessoryId == accessory.id
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AccessoryItem(
                                    accessory = accessory,
                                    selected = isSelectedForBuild,
                                    expanded = isExpanded,
                                    onClick = {
                                        onAccessorySelected(accessory)
                                    }
                                )
                                if (isExpanded) {
                                    when (accessory.getAccessorySlot()) {
                                        AccessoryPieceSlot.CAPE,
                                        AccessoryPieceSlot.BAG -> {
                                            when {
                                                isLoadingSpells -> {
                                                    CircularProgressIndicator()
                                                }
                                                spellsError != null -> {
                                                    Text(
                                                        text = spellsError,
                                                        color = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                                else -> {
                                                    AccessorySpellPanel(
                                                        spellGroups = spellGroups
                                                    )
                                                }
                                            }
                                        }
                                        AccessoryPieceSlot.MOUNT -> {
                                            when {
                                                isLoadingStats -> {
                                                    CircularProgressIndicator()
                                                }
                                                statsError != null -> {
                                                    Text(
                                                        text = statsError,
                                                        color = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                                else -> {
                                                    AccessoryStatsPanel(
                                                        accessoryStats = accessoryStats
                                                    )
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
private fun AccessoryItem(
    accessory: AccessoryData,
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
                model = accessory.icon,
                contentDescription = accessory.name,
                modifier = Modifier.size(52.dp),
                contentScale = ContentScale.Fit
            )
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = accessory.name,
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
                    "Hide accessory ability"
                } else {
                    "Show accessory ability"
                },
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun AccessorySpellPanel(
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
                text = "Accessory Spells",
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
private fun AccessoryStatsPanel(
    accessoryStats: List<AccessoryStatsData>
) {
    val normalStats = accessoryStats
        .firstOrNull { it.enchantment == 0 }
        ?.stats
        ?.firstOrNull {
            it.quality.equals("Normal", ignoreCase = true)
        }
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
                text = "Mount Stats",
                style = MaterialTheme.typography.titleMedium
            )
            if (normalStats == null) {
                Text("No Normal quality stats available.")
            } else {
                normalStats.stats.forEach { stat ->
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