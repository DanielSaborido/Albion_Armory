package com.example.albionarmory.data.repository

import com.example.albionarmory.data.remote.AccessoryData
import com.example.albionarmory.data.remote.AccessoryStatsData
import com.example.albionarmory.data.remote.AlbionApi
import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.WeaponData
import com.example.albionarmory.data.remote.WeaponStatsData
import com.example.albionarmory.data.remote.ArmorData
import com.example.albionarmory.data.remote.ArmorStatsData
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
    suspend fun getAccessoryCategories(): List<CategoryData> {
        return api.getCategories("accessory").data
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
    suspend fun getWeaponById(weaponId: Int): WeaponData? {
        return getWeapons().firstOrNull { it.id == weaponId }
    }
    suspend fun getT4Weapons(subcategoryId: Int): List<WeaponData> {
        return getWeapons(
            subcategoryId = subcategoryId,
            tier = 4
        )
    }
    suspend fun getWeaponSpells(weaponId: Int): List<SpellGroupData> {
        return api.getWeaponSpells(weaponId).data
    }
    suspend fun getWeaponStats(weaponId: Int): List<WeaponStatsData> {
        return api.getWeaponStats(weaponId).data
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
    suspend fun getArmorById(armorId: Int): ArmorData? {
        return getArmors().firstOrNull { it.id == armorId }
    }
    suspend fun getT4Armors(subcategoryId: Int): List<ArmorData> {
        return getArmors(
            subcategoryId = subcategoryId,
            tier = 4
        )
    }
    suspend fun getArmorSpells(armorId: Int): List<SpellGroupData> {
        return api.getArmorSpells(armorId).data
    }
    suspend fun getArmorStats(armorId: Int): List<ArmorStatsData> {
        return api.getArmorStats(armorId).data
    }

    //ACCESORIES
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
    suspend fun getAccessoryById(accessoryId: Int): AccessoryData? {
        return getAccessories().firstOrNull { it.id == accessoryId }
    }
    suspend fun getAccessorySpells(accessoryId: Int): List<SpellGroupData> {
        return api.getAccessorySpells(accessoryId).data
    }
    suspend fun getAccessoryStats(accessoryId: Int): List<AccessoryStatsData> {
        return api.getAccessoryStats(accessoryId).data
    }
}