package com.example.albionarmory.data.repository

import com.example.albionarmory.data.remote.AlbionApi
import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.ItemData
import com.example.albionarmory.data.remote.ItemStatsData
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
    ): List<ItemData> {
        return api.getWeapons(
            categoryId = categoryId,
            subcategoryId = subcategoryId,
            tier = tier
        ).data
    }
    suspend fun getWeaponById(weaponId: Int): ItemData? {
        return getWeapons().firstOrNull { it.id == weaponId }
    }
    suspend fun getT4Weapons(subcategoryId: Int): List<ItemData> {
        return getWeapons(
            subcategoryId = subcategoryId,
            tier = 4
        )
    }
    suspend fun getWeaponSpells(weaponId: Int): List<SpellGroupData> {
        return api.getWeaponSpells(weaponId).data
    }
    suspend fun getWeaponStats(weaponId: Int): List<ItemStatsData> {
        return api.getWeaponStats(weaponId).data
    }

    // ARMORS
    suspend fun getArmors(
        categoryId: Int? = null,
        subcategoryId: Int? = null,
        tier: Int? = null
    ): List<ItemData> {
        return api.getArmors(
            categoryId = categoryId,
            subcategoryId = subcategoryId,
            tier = tier
        ).data
    }
    suspend fun getArmorById(armorId: Int): ItemData? {
        return getArmors().firstOrNull { it.id == armorId }
    }
    suspend fun getT4Armors(subcategoryId: Int): List<ItemData> {
        return getArmors(
            subcategoryId = subcategoryId,
            tier = 4
        )
    }
    suspend fun getArmorSpells(armorId: Int): List<SpellGroupData> {
        return api.getArmorSpells(armorId).data
    }
    suspend fun getArmorStats(armorId: Int): List<ItemStatsData> {
        return api.getArmorStats(armorId).data
    }

    //ACCESORIES
    suspend fun getAccessories(
        categoryId: Int? = null,
        subcategoryId: Int? = null,
        tier: Int? = null
    ): List<ItemData> {
        return api.getAccessories(
            categoryId = categoryId,
            subcategoryId = subcategoryId,
            tier = tier
        ).data
    }
    suspend fun getAccessoryById(accessoryId: Int): ItemData? {
        return getAccessories().firstOrNull { it.id == accessoryId }
    }
    suspend fun getAccessorySpells(accessoryId: Int): List<SpellGroupData> {
        return api.getAccessorySpells(accessoryId).data
    }
    suspend fun getAccessoryStats(accessoryId: Int): List<ItemStatsData> {
        return api.getAccessoryStats(accessoryId).data
    }
}