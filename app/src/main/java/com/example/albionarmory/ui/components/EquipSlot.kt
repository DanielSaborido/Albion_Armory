package com.example.albionarmory.ui.components

import com.example.albionarmory.data.remote.ItemData
import com.example.albionarmory.data.remote.ItemKind

enum class EquipSlot(
    val kind: ItemKind,
    val hasSpells: Boolean,
    val countsInBonuses: Boolean = true
) {
    MAIN_HAND(ItemKind.WEAPON, hasSpells = true),
    OFF_HAND(ItemKind.WEAPON, hasSpells = false),
    HELMET(ItemKind.ARMOR, hasSpells = true),
    CHEST(ItemKind.ARMOR, hasSpells = true),
    BOOTS(ItemKind.ARMOR, hasSpells = true),
    CAPE(ItemKind.ACCESSORY, hasSpells = true),
    BAG(ItemKind.ACCESSORY, hasSpells = true),
    MOUNT(ItemKind.ACCESSORY, hasSpells = false, countsInBonuses = false)
}

fun ItemData.canEquipOffHand(): Boolean =
    identifier.contains("_MAIN_", ignoreCase = true)

private val OFF_HAND_FAMILIES = setOf("Shield", "Torch", "Tome of Spells")

private val ARMOR_SLOT = mapOf(
    "Cowl" to EquipSlot.HELMET, "Hoods" to EquipSlot.HELMET,
    "Helmets" to EquipSlot.HELMET, "Cap" to EquipSlot.HELMET,
    "Robes" to EquipSlot.CHEST, "Jackets" to EquipSlot.CHEST,
    "Armors" to EquipSlot.CHEST, "Garb" to EquipSlot.CHEST,
    "Sandals" to EquipSlot.BOOTS, "Shoes" to EquipSlot.BOOTS,
    "Boots" to EquipSlot.BOOTS, "Workboots" to EquipSlot.BOOTS
)

private val ACCESSORY_SLOT = mapOf(
    "cape" to EquipSlot.CAPE, "capes" to EquipSlot.CAPE,
    "bag" to EquipSlot.BAG, "bags" to EquipSlot.BAG,
    "mount" to EquipSlot.MOUNT, "mounts" to EquipSlot.MOUNT
)

fun slotFor(kind: ItemKind, categoryName: String, subcategoryName: String): EquipSlot? =
    when (kind) {
        ItemKind.WEAPON ->
            if (subcategoryName in OFF_HAND_FAMILIES) EquipSlot.OFF_HAND else EquipSlot.MAIN_HAND
        ItemKind.ARMOR -> ARMOR_SLOT[subcategoryName]
        ItemKind.ACCESSORY -> ACCESSORY_SLOT[categoryName.trim().lowercase()]
    }