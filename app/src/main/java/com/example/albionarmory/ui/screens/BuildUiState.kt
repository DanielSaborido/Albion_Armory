package com.example.albionarmory.ui.screens

import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.EquipmentBonus
import com.example.albionarmory.data.remote.EquipmentStat
import com.example.albionarmory.data.remote.ItemData
import com.example.albionarmory.data.remote.ItemKind
import com.example.albionarmory.data.remote.ItemStatsData
import com.example.albionarmory.data.remote.SpellGroupData
import com.example.albionarmory.ui.components.EquipSlot
import com.example.albionarmory.ui.components.EquipmentStatCalculator
import com.example.albionarmory.ui.components.Load
import com.example.albionarmory.ui.components.dataOrNull

data class SlotState(
    val item: ItemData? = null,
    val spells: Load<List<SpellGroupData>> = Load.Idle,
    val stats: Load<List<ItemStatsData>> = Load.Idle
)

data class BrowserState(
    val categories: Load<List<CategoryData>> = Load.Idle,
    val categoryId: Int? = null,
    val subcategoryId: Int? = null,
    val items: Load<List<ItemData>> = Load.Idle
)

data class BuildUiState(
    val slots: Map<EquipSlot, SlotState> = EquipSlot.entries.associateWith { SlotState() },
    val browsers: Map<ItemKind, BrowserState> = ItemKind.entries.associateWith { BrowserState() },
    val saveBuild: Load<Long> = Load.Idle,
    val savedBuild: Load<Unit> = Load.Idle
) {
    operator fun get(slot: EquipSlot): SlotState = slots.getValue(slot)
    val combinedBonuses: List<EquipmentBonus> by lazy {
        EquipmentStatCalculator.calculate(
            slots.filterKeys { it.countsInBonuses }
                .values
                .map { it.stats.dataOrNull.orEmpty().baseStats() }
        )
    }
}

internal fun List<ItemStatsData>.baseStats(): List<EquipmentStat> =
    filter { it.enchantment == 0 }
        .flatMap { it.stats }
        .filter { it.enchantment == 0 && it.quality.equals("Normal", ignoreCase = true) }
        .flatMap { it.stats }