package com.example.outfitmanager.repository

import androidx.lifecycle.LiveData;
import coil.request.Tags
import com.example.outfitmanager.data.*;

class ClothingRepository(private val db: AppDatabase) {
    private val clothingDao = db.clothingItemDao()
    private val outfitDao = db.outfitDao()

    //Clothing items
    fun getAllItems(): LiveData<List<ClothingItem>> = clothingDao.getAll()

    fun getByCategory(category: String): LiveData<List<ClothingItem>> = clothingDao.getByCategory(category)

    fun getByTag(tag: String): LiveData<List<ClothingItem>> = clothingDao.getByTag(tag)

    suspend fun insertItem(item: ClothingItem): Long = clothingDao.insert(item)

    suspend fun updateItem(item: ClothingItem) = clothingDao.update(item)

    suspend fun deleteItem(item: ClothingItem) = clothingDao.delete(item)

    //Outfits
    fun getAllOutfits(): LiveData<List<Outfit>> = outfitDao.getAllOutfits()

    fun getItemsForOutfit(outfitId: Long): LiveData<List<ClothingItem>> = outfitDao.getItemsForOutfit(outfitId)

    suspend fun insertOutfit(outfit: Outfit, items: List<ClothingItem>): Long{
        val outfitId = outfitDao.insertOutfit(outfit)
        items.forEach { item ->
            outfitDao.insertCrossRef(OutfitItemCrossRef(outfitId, item.id))
        }
        return outfitId
    }

    suspend fun deleteOutfit(outfit: Outfit) = outfitDao.deleteOutfit(outfit)
}