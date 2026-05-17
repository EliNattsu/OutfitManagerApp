package com.example.outfitmanager.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.outfitmanager.data.*
import com.example.outfitmanager.repository.ClothingRepository
import kotlinx.coroutines.launch

class ClothingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ClothingRepository(AppDatabase.getDatabase(application))
    val categoryTagManager = CategoryTagManager(application)

    private val _selectedCategory = MutableLiveData<String?>(null)
    private val _selectedTag = MutableLiveData<String?>(null)

    private val _categories = MutableLiveData<List<String>>()
    val categories: LiveData<List<String>> = _categories

    private val _tags = MutableLiveData<List<String>>()
    val tags: LiveData<List<String>> = _tags

    val allItems: LiveData<List<ClothingItem>> = repository.getAllItems()

    val filteredItems: LiveData<List<ClothingItem>> = MediatorLiveData<List<ClothingItem>>().apply {
        fun update() {
            val category = _selectedCategory.value
            val tag = _selectedTag.value
            val all = allItems.value ?: emptyList()
            value = all.filter { item ->
                (category == null || item.category == category) &&
                        (tag == null || item.tags.split(",").map { it.trim() }.contains(tag))
            }
        }
        addSource(allItems) { update() }
        addSource(_selectedCategory) { update() }
        addSource(_selectedTag) { update() }
    }

    val allOutfits: LiveData<List<Outfit>> = repository.getAllOutfits()

    init {
        refreshCategoriesAndTags()
    }

    fun refreshCategoriesAndTags() {
        _categories.value = categoryTagManager.getCategories()
        _tags.value = categoryTagManager.getTags()
    }

    fun addCategory(category: String) {
        categoryTagManager.addCategory(category)
        refreshCategoriesAndTags()
    }

    fun addTag(tag: String) {
        categoryTagManager.addTag(tag)
        refreshCategoriesAndTags()
    }

    fun setCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun setTag(tag: String?) {
        _selectedTag.value = tag
    }

    fun insertItem(item: ClothingItem) = viewModelScope.launch {
        repository.insertItem(item)
    }

    fun updateItem(item: ClothingItem) = viewModelScope.launch {
        repository.updateItem(item)
    }

    fun deleteItem(item: ClothingItem) = viewModelScope.launch {
        repository.deleteItem(item)
    }

    fun insertOutfit(outfit: Outfit, items: List<ClothingItem>) = viewModelScope.launch {
        repository.insertOutfit(outfit, items)
    }

    fun deleteOutfit(outfit: Outfit) = viewModelScope.launch {
        repository.deleteOutfit(outfit)
    }

    fun getItemsForOutfit(outfitId: Long): LiveData<List<ClothingItem>> =
        repository.getItemsForOutfit(outfitId)
}