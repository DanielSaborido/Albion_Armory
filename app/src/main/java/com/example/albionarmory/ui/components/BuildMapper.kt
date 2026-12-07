package com.example.albionarmory.ui.components

import com.example.albionarmory.data.local.entity.BuildEntity
import com.example.albionarmory.ui.screens.BuildUiState

fun BuildUiState.toEntity() = BuildEntity(
    firstHand = this[EquipSlot.MAIN_HAND].item?.name,
    firstHandId = this[EquipSlot.MAIN_HAND].item?.id,
    firstHandIcon = this[EquipSlot.MAIN_HAND].item?.icon,
    secondHand = this[EquipSlot.OFF_HAND].item?.name,
    secondHandId = this[EquipSlot.OFF_HAND].item?.id,
    secondHandIcon = this[EquipSlot.OFF_HAND].item?.icon,
    head = this[EquipSlot.HELMET].item?.name,
    headId = this[EquipSlot.HELMET].item?.id,
    headIcon = this[EquipSlot.HELMET].item?.icon,
    chest = this[EquipSlot.CHEST].item?.name,
    chestId = this[EquipSlot.CHEST].item?.id,
    chestIcon = this[EquipSlot.CHEST].item?.icon,
    boots = this[EquipSlot.BOOTS].item?.name,
    bootsId = this[EquipSlot.BOOTS].item?.id,
    bootsIcon = this[EquipSlot.BOOTS].item?.icon,
    cape = this[EquipSlot.CAPE].item?.name,
    capeId = this[EquipSlot.CAPE].item?.id,
    capeIcon = this[EquipSlot.CAPE].item?.icon,
    bag = this[EquipSlot.BAG].item?.name,
    bagId = this[EquipSlot.BAG].item?.id,
    bagIcon = this[EquipSlot.BAG].item?.icon,
    mount = this[EquipSlot.MOUNT].item?.name,
    mountId = this[EquipSlot.MOUNT].item?.id,
    mountIcon = this[EquipSlot.MOUNT].item?.icon
)