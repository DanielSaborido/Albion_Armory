package com.example.albionarmory.data.repository

import com.example.albionarmory.data.remote.AccessoryData
import com.example.albionarmory.data.remote.AccessoryStatsData
import com.example.albionarmory.data.remote.AlbionApi
import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.WeaponData
import com.example.albionarmory.data.remote.ArmorData
import com.example.albionarmory.data.remote.SpellGroupData

class AlbionRepository(
    private val api: AlbionApi
) {
    // CATEGORIES
    suspend fun getWeaponCategories(): List<CategoryData> {
        return api.getCategories("weapon").data
    }
    suspend fun getArmorCategories(): List<CategoryData> {
        return api.getCategories("armor").data
    }

    // WEAPONS
    suspend fun getWeapons(
        categoryId: Int? = null,
        subcategoryId: Int? = null,
        tier: Int? = null
    ): List<WeaponData> {
        return api.getWeapons(
            categoryId = categoryId,
            subcategoryId = subcategoryId,
            tier = tier
        ).data
    }
    suspend fun getT4Weapons(
        subcategoryId: Int
    ): List<WeaponData> {
        return getWeapons(
            subcategoryId = subcategoryId,
            tier = 4
        )
    }
    suspend fun getWeaponSpells(
        weaponId: Int
    ): List<SpellGroupData> {
        return api.getWeaponSpells(weaponId).data
    }

    // ARMORS
    suspend fun getArmors(
        categoryId: Int? = null,
        subcategoryId: Int? = null,
        tier: Int? = null
    ): List<ArmorData> {
        return api.getArmors(
            categoryId = categoryId,
            subcategoryId = subcategoryId,
            tier = tier
        ).data
    }
    suspend fun getT4Armors(
        subcategoryId: Int
    ): List<ArmorData> {
        return getArmors(
            subcategoryId = subcategoryId,
            tier = 4
        )
    }
    suspend fun getArmorSpells(
        armorId: Int
    ): List<SpellGroupData> {
        return api.getArmorSpells(armorId).data
    }

    //ACCESORIES
    suspend fun getAccessoryCategories(): List<CategoryData> {
        return api.getCategories("accessory").data
    }
    suspend fun getAccessories(
        categoryId: Int? = null,
        subcategoryId: Int? = null,
        tier: Int? = null
    ): List<AccessoryData> {
        return api.getAccessories(
            categoryId = categoryId,
            subcategoryId = subcategoryId,
            tier = tier
        ).data
    }
    suspend fun getT4Accessories(
        subcategoryId: Int
    ): List<AccessoryData> {
        return getAccessories(
            subcategoryId = subcategoryId,
            tier = 4
        )
    }
    suspend fun getAccessorySpells(
        accessoryId: Int
    ): List<SpellGroupData> {
        return api.getAccessorySpells(accessoryId).data
    }
    suspend fun getAccessoryStats(
        accessoryId: Int
    ): List<AccessoryStatsData> {
        return api.getAccessoryStats(accessoryId).data
    }
}