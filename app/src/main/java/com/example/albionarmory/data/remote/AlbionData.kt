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

data class WeaponStatsData(
    val enchantment: Int,
    val icon: String?,
    val stats: List<WeaponQualityStats>
)

data class WeaponQualityStats(
    val id: Int,
    val quality: String,
    val enchantment: Int,
    val weapon: EquipmentStatsItem?,
    val stats: List<EquipmentStat>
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

data class ArmorStatsData(
    val enchantment: Int,
    val icon: String?,
    val stats: List<ArmorQualityStats>
)

data class ArmorQualityStats(
    val id: Int,
    val quality: String,
    val enchantment: Int,
    val armor: EquipmentStatsItem?,
    val stats: List<EquipmentStat>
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
    val stats: List<EquipmentStat>
)

data class AccessoryStatsItem(
    val id: Int,
    val name: String,
    val tier: String,
    val item_power: Int,
    val identifier: String,
    val icon: String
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

data class EquipmentStat(
    val name: String,
    val value: String
)

data class EquipmentStatsItem(
    val id: Int,
    val name: String,
    val tier: String,
    val item_power: Int,
    val identifier: String,
    val icon: String
)

data class EquipmentBonus(
    val name: String,
    val value: Double,
    val unit: String
)