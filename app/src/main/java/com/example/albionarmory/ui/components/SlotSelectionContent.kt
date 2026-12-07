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
import com.example.albionarmory.data.remote.ItemData
import com.example.albionarmory.data.remote.ItemStatsData
import com.example.albionarmory.data.remote.SpellData
import com.example.albionarmory.data.remote.SpellGroupData
import com.example.albionarmory.data.remote.SubcategoryData
import com.example.albionarmory.ui.screens.BrowserState
import com.example.albionarmory.ui.screens.BuildUiState
import com.example.albionarmory.ui.screens.BuildViewModel
import com.example.albionarmory.ui.screens.SlotState
import com.example.albionarmory.ui.screens.baseStats

@Composable
fun SlotSelectionContent(
    slot: EquipSlot,
    state: BuildUiState,
    viewModel: BuildViewModel
) {
    val kind = slot.kind
    val browser = state.browsers.getValue(kind)
    val slotState = state[slot]

    LaunchedEffect(kind) { viewModel.loadCategories(kind) }
    LaunchedEffect(slot) { viewModel.resetFamily(kind) }

    LoadContent(
        load = browser.categories,
        onRetry = { viewModel.loadCategories(kind, force = true) }
    ) { categories ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            categories.forEach { category ->
                val subs = category.subcategories.filter {
                    slotFor(kind, category.name, it.name) == slot
                }
                if (subs.isNotEmpty()) {
                    FamilyCard(
                        category = category,
                        subcategories = subs,
                        browser = browser,
                        onFamilySelected = { viewModel.selectFamily(kind, category, it) }
                    ) { item ->
                        val isSelected = slotState.item?.id == item.id
                        SelectableItemCard(
                            name = item.name,
                            icon = item.icon,
                            selected = isSelected,
                            onClick = { viewModel.select(slot, item) }
                        )
                        if (isSelected) SlotDetails(slot, slotState)
                    }
                }
            }
        }
    }
}

@Composable
fun <T> LoadContent(
    load: Load<T>,
    onRetry: (() -> Unit)? = null,
    content: @Composable (T) -> Unit
) {
    when (load) {
        Load.Idle -> Unit
        Load.Loading -> Box(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator(Modifier.size(28.dp)) }
        is Load.Error -> Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(load.message, color = MaterialTheme.colorScheme.error)
            onRetry?.let { Button(onClick = it) { Text("Retry") } }
        }
        is Load.Success -> content(load.data)
    }
}

@Composable
private fun FamilyCard(
    category: CategoryData,
    subcategories: List<SubcategoryData>,
    browser: BrowserState,
    onFamilySelected: (SubcategoryData) -> Unit,
    itemContent: @Composable (ItemData) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(category.name, style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                subcategories.forEach { sub ->
                    FilterChip(
                        selected = browser.subcategoryId == sub.id,
                        onClick = { onFamilySelected(sub) },
                        label = { Text(sub.name) }
                    )
                }
            }
            if (browser.categoryId == category.id && browser.subcategoryId != null) {
                HorizontalDivider()
                LoadContent(browser.items) { items ->
                    if (items.isEmpty()) {
                        Text(
                            "No items found for this family.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        items.forEach { itemContent(it) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectableItemCard(
    name: String,
    icon: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = icon,
                contentDescription = name,
                modifier = Modifier.size(52.dp),
                contentScale = ContentScale.Fit
            )
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleSmall)
                if (selected) {
                    Text(
                        "Selected for build",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Icon(
                imageVector = if (selected) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                contentDescription = if (selected) "Hide details" else "Show details",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SlotDetails(slot: EquipSlot, s: SlotState) {
    if (slot.hasSpells) {
        LoadContent(s.spells) { groups -> SpellCards(pickSpells(slot, groups)) }
    } else {
        val title = if (slot == EquipSlot.MOUNT) "Mount Stats" else "Off Hand Stats"
        LoadContent(s.stats) { stats -> StatsPanel(title, stats) }
    }
}

private fun pickSpells(slot: EquipSlot, groups: List<SpellGroupData>): List<SpellData> =
    when (slot) {
        EquipSlot.MAIN_HAND ->
            groups.filter { it.slot.contains("third", ignoreCase = true) }.flatMap { it.spells }
        EquipSlot.HELMET, EquipSlot.CHEST, EquipSlot.BOOTS ->
            listOfNotNull(
                groups.filterNot { it.slot.equals("Passive", ignoreCase = true) }
                    .flatMap { it.spells }
                    .lastOrNull()
            )
        else -> groups.flatMap { it.spells }
    }

@Composable
private fun SpellCards(spells: List<SpellData>) {
    if (spells.isEmpty()) {
        Text(
            "No ability available.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    spells.forEach { spell ->
        Card(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = spell.icon,
                    contentDescription = spell.name,
                    modifier = Modifier.size(44.dp),
                    contentScale = ContentScale.Fit
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(spell.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        spell.description.trim(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsPanel(title: String, stats: List<ItemStatsData>) {
    val rows = stats.baseStats()
    Card(Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (rows.isEmpty()) {
                Text("No stats available.")
            } else {
                rows.forEach { stat ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stat.name)
                        Text(stat.value)
                    }
                }
            }
        }
    }
}