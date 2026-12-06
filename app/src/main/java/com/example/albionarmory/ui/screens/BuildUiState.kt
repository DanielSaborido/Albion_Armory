package com.example.albionarmory.ui.screens

import com.example.albionarmory.data.remote.AccessoryData
import com.example.albionarmory.data.remote.AccessoryStatsData
import com.example.albionarmory.data.remote.ArmorData
import com.example.albionarmory.data.remote.ArmorStatsData
import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.EquipmentBonus
import com.example.albionarmory.data.remote.SpellGroupData
import com.example.albionarmory.data.remote.SubcategoryData
import com.example.albionarmory.data.remote.WeaponData
import com.example.albionarmory.data.remote.WeaponStatsData

data class BuildUiState(
    // CATEGORIES
    val categories: List<CategoryData> = emptyList(),
    val isLoadingCategories: Boolean = true,
    val categoriesError: String? = null,

    val armorCategories: List<CategoryData> = emptyList(),
    val isLoadingArmorCategories: Boolean = false,
    val armorCategoriesError: String? = null,

    val accessoryCategories: List<CategoryData> = emptyList(),
    val isLoadingAccessoryCategories: Boolean = false,
    val accessoryCategoriesError: String? = null,

    // WEAPON
    val selectedCategoryId: Int? = null,
    val selectedSubcategoryId: Int? = null,

    val weapons: List<WeaponData> = emptyList(),
    val isLoadingWeapons: Boolean = false,
    val weaponsError: String? = null,

    val selectedWeaponId: Int? = null,

    val selectedWeapon: WeaponData? = null,
    val selectedOffWeapon: WeaponData? = null,

    val spellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingSpells: Boolean = false,
    val spellsError: String? = null,

    val weaponStats: List<WeaponStatsData> = emptyList(),
    val isLoadingWeaponStats: Boolean = false,
    val weaponStatsError: String? = null,

    val offWeaponStats: List<WeaponStatsData> = emptyList(),
    val isLoadingOffWeaponStats: Boolean = false,
    val offWeaponStatsError: String? = null,

    // ARMOR
    val selectedArmorCategoryId: Int? = null,
    val selectedArmorSubcategoryId: Int? = null,

    val armors: List<ArmorData> = emptyList(),
    val isLoadingArmors: Boolean = false,
    val armorsError: String? = null,

    val selectedArmorId: Int? = null,

    val selectedHelmet: ArmorData? = null,
    val selectedChest: ArmorData? = null,
    val selectedBoots: ArmorData? = null,

    val helmetSpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingHelmetSpells: Boolean = false,
    val helmetSpellsError: String? = null,

    val chestSpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingChestSpells: Boolean = false,
    val chestSpellsError: String? = null,

    val bootsSpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingBootsSpells: Boolean = false,
    val bootsSpellsError: String? = null,

    val armorSpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingArmorSpells: Boolean = false,
    val armorSpellsError: String? = null,

    val helmetStats: List<ArmorStatsData> = emptyList(),
    val isLoadingHelmetStats: Boolean = false,
    val helmetStatsError: String? = null,

    val chestStats: List<ArmorStatsData> = emptyList(),
    val isLoadingChestStats: Boolean = false,
    val chestStatsError: String? = null,

    val bootsStats: List<ArmorStatsData> = emptyList(),
    val isLoadingBootsStats: Boolean = false,
    val bootsStatsError: String? = null,

    // ACCESSORY
    val selectedAccessoryCategoryId: Int? = null,
    val selectedAccessorySubcategoryId: Int? = null,

    val accessories: List<AccessoryData> = emptyList(),
    val isLoadingAccessories: Boolean = false,
    val accessoriesError: String? = null,

    val selectedCape: AccessoryData? = null,
    val selectedBag: AccessoryData? = null,
    val selectedMount: AccessoryData? = null,

    val capeSpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingCapeSpells: Boolean = false,
    val capeSpellsError: String? = null,

    val bagSpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingBagSpells: Boolean = false,
    val bagSpellsError: String? = null,

    val selectedAccessoryId: Int? = null,

    val accessorySpellGroups: List<SpellGroupData> = emptyList(),
    val isLoadingAccessorySpells: Boolean = false,
    val accessorySpellsError: String? = null,

    val accessoryStats: List<AccessoryStatsData> = emptyList(),
    val isLoadingAccessoryStats: Boolean = false,
    val accessoryStatsError: String? = null,

    val capeStats: List<AccessoryStatsData> = emptyList(),
    val isLoadingCapeStats: Boolean = false,
    val capeStatsError: String? = null,

    val bagStats: List<AccessoryStatsData> = emptyList(),
    val isLoadingBagStats: Boolean = false,
    val bagStatsError: String? = null,

    // EQUIPMENT
    val combinedBonuses: List<EquipmentBonus> = emptyList(),
    val isLoadingEquipmentStats: Boolean = false,
    val equipmentStatsError: String? = null,

    // DATABASE
    val isSavingBuild: Boolean = false,
    val saveBuildError: String? = null,
    val savedBuildId: Long? = null,

    val isLoadingSavedBuild: Boolean = false,
    val savedBuildError: String? = null
)
