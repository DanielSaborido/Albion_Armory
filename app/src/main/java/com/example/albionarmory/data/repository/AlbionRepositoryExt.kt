package com.example.albionarmory.data.repository

import com.example.albionarmory.data.remote.CategoryData
import com.example.albionarmory.data.remote.ItemData
import com.example.albionarmory.data.remote.ItemKind
import com.example.albionarmory.data.remote.ItemStatsData
import com.example.albionarmory.data.remote.SpellGroupData
import com.example.albionarmory.data.remote.SubcategoryData

suspend fun AlbionRepository.categoriesFor(kind: ItemKind): List<CategoryData> = when (kind) {
    ItemKind.WEAPON -> getWeaponCategories()
    ItemKind.ARMOR -> getArmorCategories()
    ItemKind.ACCESSORY -> getAccessoryCategories()
}

suspend fun AlbionRepository.itemsFor(
    kind: ItemKind,
    category: CategoryData,
    sub: SubcategoryData
): List<ItemData> = when (kind) {
    ItemKind.WEAPON -> getT4Weapons(sub.id)
    ItemKind.ARMOR -> getT4Armors(sub.id)
    ItemKind.ACCESSORY -> getAccessories(
        subcategoryId = sub.id,
        tier = if (category.name.equals("Mount", ignoreCase = true)) null else 4
    )
}

suspend fun AlbionRepository.spellsFor(kind: ItemKind, id: Int): List<SpellGroupData> = when (kind) {
    ItemKind.WEAPON -> getWeaponSpells(id)
    ItemKind.ARMOR -> getArmorSpells(id)
    ItemKind.ACCESSORY -> getAccessorySpells(id)
}

suspend fun AlbionRepository.statsFor(kind: ItemKind, id: Int): List<ItemStatsData> = when (kind) {
    ItemKind.WEAPON -> getWeaponStats(id)
    ItemKind.ARMOR -> getArmorStats(id)
    ItemKind.ACCESSORY -> getAccessoryStats(id)
}

suspend fun AlbionRepository.itemById(kind: ItemKind, id: Int): ItemData = when (kind) {
    ItemKind.WEAPON -> getWeaponById(id)
    ItemKind.ARMOR -> getArmorById(id)
    ItemKind.ACCESSORY -> getAccessoryById(id)
} ?: error("Item $id not found")