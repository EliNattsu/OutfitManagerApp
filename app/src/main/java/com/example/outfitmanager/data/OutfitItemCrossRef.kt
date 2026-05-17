package com.example.outfitmanager.data

import androidx.room.Entity;

@Entity(tableName = "outfit_item_cross_ref",
    primaryKeys = ["outfitId", "clothingItemId" ])
data class OutfitItemCrossRef (
    val outfitId: Long,
    val clothingItemId: Long
)