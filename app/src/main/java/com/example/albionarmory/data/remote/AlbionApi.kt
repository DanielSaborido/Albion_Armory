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
}