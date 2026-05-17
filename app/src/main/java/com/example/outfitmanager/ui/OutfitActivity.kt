package com.example.outfitmanager.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.outfitmanager.R
import com.example.outfitmanager.data.ClothingItem
import com.example.outfitmanager.data.Outfit
import com.example.outfitmanager.viewmodel.ClothingViewModel
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class OutfitActivity : AppCompatActivity() {

    private val viewModel: ClothingViewModel by viewModels()
    private val selectedItems = mutableListOf<ClothingItem>()
    private lateinit var selectedAdapter: ClothingAdapter
    private lateinit var wardrobeAdapter: ClothingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_outfit)

        setupToolbar()
        setupRecyclerViews()
        setupSaveButton()
        observeData()
    }

    private fun setupToolbar() {
        findViewById<MaterialToolbar>(R.id.toolbarOutfit).setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerViews() {
        // Vybrané kusy — horizontální seznam
        selectedAdapter = ClothingAdapter { item ->
            selectedItems.remove(item)
            selectedAdapter.submitList(selectedItems.toList())
        }
        findViewById<RecyclerView>(R.id.recyclerSelected).apply {
            layoutManager = LinearLayoutManager(
                this@OutfitActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = selectedAdapter
        }

        // Skříň — grid
        wardrobeAdapter = ClothingAdapter { item ->
            if (!selectedItems.contains(item)) {
                selectedItems.add(item)
                selectedAdapter.submitList(selectedItems.toList())
            } else {
                Toast.makeText(this, "Už přidáno", Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<RecyclerView>(R.id.recyclerWardrobe).apply {
            layoutManager = GridLayoutManager(this@OutfitActivity, 3)
            adapter = wardrobeAdapter
        }
    }

    private fun setupSaveButton() {
        findViewById<MaterialButton>(R.id.btnSaveOutfit).setOnClickListener {
            val name = findViewById<TextInputEditText>(R.id.editTextOutfitName)
                .text.toString().trim()

            if (name.isEmpty()) {
                Toast.makeText(this, "Zadej název outfitu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "Vyber alespoň jeden kus", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val outfit = Outfit(name = name)
            viewModel.insertOutfit(outfit, selectedItems.toList())
            Toast.makeText(this, "Outfit uložen!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun observeData() {
        viewModel.allItems.observe(this) { items ->
            wardrobeAdapter.submitList(items)
        }
    }
}