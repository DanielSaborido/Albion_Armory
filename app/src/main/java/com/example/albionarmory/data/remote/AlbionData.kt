package com.example.albionarmory.data.remote

data class ApiResponse<T>(val data: T)

data class CategoryData(
    val id: Int,
    val name: String,
    val type: String,
    val subcategories: List<SubcategoryData> = emptyList()
)

data class SubcategoryData(val id: Int, val name: String, val type: String)

data class ItemCategoryData(val id: Int, val name: String, val type: String)

enum class ItemKind { WEAPON, ARMOR, ACCESSORY }

data class ItemData(
    val id: Int,
    val name: String,
    val tier: String,
    val item_power: Int,
    val identifier: String,
    val icon: String,
    val category: ItemCategoryData?,
    val subcategory: ItemCategoryData?
)

data class ItemStatsData(
    val enchantment: Int,
    val icon: String?,
    val stats: List<QualityStats>
)

// The old nested weapon/armor/accessory field was never read, so it is removed.
data class QualityStats(
    val id: Int,
    val quality: String,
    val enchantment: Int,
    val stats: List<EquipmentStat>
)

data class SpellGroupData(val slot: String, val spells: List<SpellData>)

data class SpellData(
    val id: Int,
    val name: String,
    val slot: String,
    val preview: String?,
    val icon: String,
    val description: String,
    val description_html: String?
)

data class EquipmentStat(val name: String, val value: String)

data class EquipmentBonus(val name: String, val value: Double, val unit: String)