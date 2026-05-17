package com.example.outfitmanager.data

import androidx.lifecycle.LiveData
import androidx.room.*;

@Dao
interface ClothingItemDao {
    @Insert
    suspend fun insert (item: ClothingItem): Long

    @Update
    suspend fun update (item: ClothingItem)

    @Delete
    suspend fun delete (item: ClothingItem)

    @Query("SELECT * FROM clothing_items ORDER BY id DESC")
    fun getAll(): LiveData<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE category= :category ORDER BY id DESC")
    fun getByCategory(category: String): LiveData<List<ClothingItem>>

    @Query("SELECT * FROM clothing_items WHERE ',' || tags || ',' LIKE '%,' || :tag || ',%' ORDER BY id DESC")
    fun getByTag(tag: String): LiveData<List<ClothingItem>>
}