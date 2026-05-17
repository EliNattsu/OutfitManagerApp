package com.example.outfitmanager.data

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity (tableName = "clothing_items")
data class ClothingItem (
    @PrimaryKey (autoGenerate = true)
    val id: Long= 0,
    val name: String,
    val category: String, //"Tricko", "kratasy" atd.
    val imagePath: String, //cesta k fotce v telefonu
    val tags: String //barvy atd., "bila, modra, vzorovany"
)