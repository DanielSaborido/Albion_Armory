package com.example.albionarmory.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface AlbionApi {
    // Categories
    @GET("categories")
    suspend fun getCategories(
        @Query("type") type: String
    ): ApiResponse<List<CategoryData>>

    // Weapons
    @GET("weapons")
    suspend fun getWeapons(
        @Query("category_id") categoryId: Int? = null,
        @Query("subcategory_id") subcategoryId: Int? = null,
        @Query("tier") tier: Int? = null
    ): ApiResponse<List<WeaponData>>

    @GET("spells/weapon/{weapon_id}")
    suspend fun getWeaponSpells(
        @Path("weapon_id") weaponId: Int
    ): ApiResponse<List<SpellGroupData>>

    @GET("weapon-stats/weapon/{weapon_id}")
    suspend fun getWeaponStats(
        @Path("weapon_id") weaponId: Int
    ): ApiResponse<List<WeaponStatsData>>

    // Armors
    @GET("armors")
    suspend fun getArmors(
        @Query("category_id") categoryId: Int? = null,
        @Query("subcategory_id") subcategoryId: Int? = null,
        @Query("tier") tier: Int? = null
    ): ApiResponse<List<ArmorData>>

    @GET("spells/armor/{armor_id}")
    suspend fun getArmorSpells(
        @Path("armor_id") armorId: Int
    ): ApiResponse<List<SpellGroupData>>

    @GET("armor-stats/armor/{armor_id}")
    suspend fun getArmorStats(
        @Path("armor_id") armorId: Int
    ): ApiResponse<List<ArmorStatsData>>

    // Accessories
    @GET("accessories")
    suspend fun getAccessories(
        @Query("category_id") categoryId: Int? = null,
        @Query("subcategory_id") subcategoryId: Int? = null,
        @Query("tier") tier: Int? = null
    ): ApiResponse<List<AccessoryData>>

    @GET("spells/accessory/{accessory_id}")
    suspend fun getAccessorySpells(
        @Path("accessory_id") accessoryId: Int
    ): ApiResponse<List<SpellGroupData>>

    @GET("accessory-stats/accessory/{accessory_id}")
    suspend fun getAccessoryStats(
        @Path("accessory_id") accessoryId: Int
    ): ApiResponse<List<AccessoryStatsData>>
}