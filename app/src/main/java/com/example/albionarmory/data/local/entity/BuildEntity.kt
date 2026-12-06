package com.example.albionarmory.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "builds")
data class BuildEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "first_hand")
    val firstHand: String? = null,
    @ColumnInfo(name = "first_hand_id")
    val firstHandId: Int? = null,
    @ColumnInfo(name = "first_hand_icon")
    val firstHandIcon: String? = null,

    @ColumnInfo(name = "second_hand")
    val secondHand: String? = null,
    @ColumnInfo(name = "second_hand_id")
    val secondHandId: Int? = null,
    @ColumnInfo(name = "second_hand_icon")
    val secondHandIcon: String? = null,

    val head: String? = null,
    @ColumnInfo(name = "head_id")
    val headId: Int? = null,
    @ColumnInfo(name = "head_icon")
    val headIcon: String? = null,

    val chest: String? = null,
    @ColumnInfo(name = "chest_id")
    val chestId: Int? = null,
    @ColumnInfo(name = "chest_icon")
    val chestIcon: String? = null,

    val boots: String? = null,
    @ColumnInfo(name = "boots_id")
    val bootsId: Int? = null,
    @ColumnInfo(name = "boots_icon")
    val bootsIcon: String? = null,

    val cape: String? = null,
    @ColumnInfo(name = "cape_id")
    val capeId: Int? = null,
    @ColumnInfo(name = "cape_icon")
    val capeIcon: String? = null,

    val bag: String? = null,
    @ColumnInfo(name = "bag_id")
    val bagId: Int? = null,
    @ColumnInfo(name = "bag_icon")
    val bagIcon: String? = null,

    val mount: String? = null,
    @ColumnInfo(name = "mount_id")
    val mountId: Int? = null,
    @ColumnInfo(name = "mount_icon")
    val mountIcon: String? = null
)
