package com.example.outfitmanager.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.outfitmanager.R
import com.example.outfitmanager.viewmodel.ClothingViewModel
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton

class OutfitListActivity : AppCompatActivity() {

    private val viewModel: ClothingViewModel by viewModels()
    private lateinit var adapter: OutfitAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_outfit_list)

        setupToolbar()
        setupRecyclerView()
        setupFab()
        observeData()
    }

    private fun setupToolbar() {
        findViewById<MaterialToolbar>(R.id.toolbarOutfitList).setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = OutfitAdapter(
            onItemClick = { outfit ->
                val intent = Intent(this, OutfitDetailActivity::class.java).apply {
                    putExtra(OutfitDetailActivity.EXTRA_OUTFIT_ID, outfit.id)
                    putExtra(OutfitDetailActivity.EXTRA_OUTFIT_NAME, outfit.name)
                }
                startActivity(intent)
            },
            onItemLongClick = { outfit ->
                AlertDialog.Builder(this)
                    .setTitle("Smazat outfit")
                    .setMessage("Opravdu chceš smazat outfit \"${outfit.name}\"?")
                    .setPositiveButton("Smazat") { _, _ ->
                        viewModel.deleteOutfit(outfit)
                    }
                    .setNegativeButton("Zrušit", null)
                    .show()
            }
        )
        findViewById<RecyclerView>(R.id.recyclerOutfits).apply {
            layoutManager = LinearLayoutManager(this@OutfitListActivity)
            adapter = this@OutfitListActivity.adapter
        }
    }

    private fun setupFab() {
        findViewById<FloatingActionButton>(R.id.fabCreateOutfit).setOnClickListener {
            startActivity(Intent(this, OutfitActivity::class.java))
        }
    }

    private fun observeData() {
        viewModel.allOutfits.observe(this) { outfits ->
            adapter.submitList(outfits)
        }
    }
}