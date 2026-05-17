package com.example.outfitmanager.data

import android.content.Context
import androidx.core.content.edit

class CategoryTagManager(context: Context) {

    private val prefs = context.getSharedPreferences("outfit_prefs", Context.MODE_PRIVATE)

    private val defaultCategories = listOf("Tričko", "Tilko", "Kraťasy", "Kalhoty", "Mikina", "Bunda", "Boty")
    private val defaultTags = listOf("Bílá", "Černá", "Modrá", "Červená", "Vzorovaná", "Vícebarevná")

    fun getCategories(): List<String> {
        val saved = prefs.getStringSet("categories", null)
        return if (saved == null) {
            saveCategories(defaultCategories)
            defaultCategories
        } else saved.toList().sorted()
    }

    fun getTags(): List<String> {
        val saved = prefs.getStringSet("tags", null)
        return if (saved == null) {
            saveTags(defaultTags)
            defaultTags
        } else saved.toList().sorted()
    }

    fun addCategory(category: String) {
        val current = getCategories().toMutableList()
        if (!current.contains(category)) {
            current.add(category)
            saveCategories(current)
        }
    }

    fun addTag(tag: String) {
        val current = getTags().toMutableList()
        if (!current.contains(tag)) {
            current.add(tag)
            saveTags(current)
        }
    }

    private fun saveCategories(list: List<String>) =
        prefs.edit { putStringSet("categories", list.toSet()) }

    private fun saveTags(list: List<String>) =
        prefs.edit { putStringSet("tags", list.toSet()) }
}