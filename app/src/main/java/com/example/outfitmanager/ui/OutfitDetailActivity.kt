package com.example.outfitmanager.ui

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.outfitmanager.R
import com.example.outfitmanager.viewmodel.ClothingViewModel
import com.google.android.material.appbar.MaterialToolbar

class OutfitDetailActivity : AppCompatActivity() {

    private val viewModel: ClothingViewModel by viewModels()
    private lateinit var adapter: ClothingAdapter

    companion object {
        const val EXTRA_OUTFIT_ID = "extra_outfit_id"
        const val EXTRA_OUTFIT_NAME = "extra_outfit_name"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_outfit_detail)

        val outfitId = intent.getLongExtra(EXTRA_OUTFIT_ID, -1)
        val outfitName = intent.getStringExtra(EXTRA_OUTFIT_NAME) ?: ""

        setupToolbar(outfitName)
        setupRecyclerView()
        observeData(outfitId)
    }

    private fun setupToolbar(name: String) {
        findViewById<MaterialToolbar>(R.id.toolbarOutfitDetail).apply {
            title = name
            setNavigationOnClickListener { finish() }
        }
    }

    private fun setupRecyclerView() {
        adapter = ClothingAdapter { _ -> }
        findViewById<RecyclerView>(R.id.recyclerOutfitItems).apply {
            layoutManager = GridLayoutManager(this@OutfitDetailActivity, 2)
            adapter = this@OutfitDetailActivity.adapter
        }
    }

    private fun observeData(outfitId: Long) {
        viewModel.getItemsForOutfit(outfitId).observe(this) { items ->
            adapter.submitList(items)
        }
    }
}