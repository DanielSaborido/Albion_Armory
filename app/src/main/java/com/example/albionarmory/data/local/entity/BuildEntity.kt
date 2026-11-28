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
    @ColumnInfo(name = "second_hand")
    val secondHand: String? = null,
    val chest: String? = null,
    val head: String? = null,
    val boots: String? = null,
    val cape: String? = null,
    val bag: String? = null,
    val potion: String? = null,
    val food: String? = null,
    val mount: String? = null
)
