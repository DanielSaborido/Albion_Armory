package com.example.albionarmory.data.remote

data class ApiResponse<T>(
    val data: T
)

data class CategoryData(
    val id: Int,
    val name: String,
    val type: String,
    val subcategories: List<SubcategoryData> = emptyList()
)

data class SubcategoryData(
    val id: Int,
    val name: String,
    val type: String
)

data class ItemCategoryData(
    val id: Int,
    val name: String,
    val type: String
)

data class WeaponData(
    val id: Int,
    val name: String,
    val tier: String,
    val item_power: Int,
    val identifier: String,
    val icon: String,
    val category: ItemCategoryData?,
    val subcategory: ItemCategoryData?
)

data class ArmorData(
    val id: Int,
    val name: String,
    val tier: String,
    val item_power: Int,
    val identifier: String,
    val icon: String,
    val category: ItemCategoryData?,
    val subcategory: ItemCategoryData?
)

data class AccessoryData(
    val id: Int,
    val name: String,
    val tier: String,
    val item_power: Int,
    val identifier: String,
    val icon: String,
    val category: ItemCategoryData?,
    val subcategory: ItemCategoryData?
)

data class SpellGroupData(
    val slot: String,
    val spells: List<SpellData>
)

data class SpellData(
    val id: Int,
    val name: String,
    val slot: String,
    val preview: String?,
    val icon: String,
    val description: String,
    val description_html: String?
)

data class AccessoryStatsResponse(
    val data: List<AccessoryStatsData>
)

data class AccessoryStatsData(
    val enchantment: Int,
    val icon: String?,
    val stats: List<AccessoryQualityStats>
)

data class AccessoryQualityStats(
    val id: Int,
    val quality: String,
    val enchantment: Int,
    val accessory: AccessoryStatsItem?,
    val stats: List<AccessoryStat>
)

data class AccessoryStatsItem(
    val id: Int,
    val name: String,
    val tier: String,
    val item_power: Int,
    val identifier: String,
    val icon: String
)

data class AccessoryStat(
    val name: String,
    val value: String
)