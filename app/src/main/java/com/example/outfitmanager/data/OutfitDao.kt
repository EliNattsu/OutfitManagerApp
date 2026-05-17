package com.example.outfitmanager.data

import androidx.lifecycle.LiveData
import androidx.room.*;
import androidx.room.RewriteQueriesToDropUnusedColumns;

@Dao
interface OutfitDao {
    @Insert
    suspend fun insertOutfit(outfit: Outfit): Long

    @Insert
    suspend fun insertCrossRef(crossRef: OutfitItemCrossRef)

    @Delete
    suspend fun deleteOutfit(outfit: Outfit)

    @Query("SELECT * FROM outfits ORDER BY createdAt DESC")
    fun getAllOutfits(): LiveData<List<Outfit>>

    @RewriteQueriesToDropUnusedColumns
    @Query("SELECT * FROM clothing_items INNER JOIN outfit_item_cross_ref ON clothing_items.id = outfit_item_cross_ref.clothingItemId WHERE outfit_item_cross_ref.outfitId = :outfitId")
    fun getItemsForOutfit(outfitId: Long): LiveData<List<ClothingItem>>
}