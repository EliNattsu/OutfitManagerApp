package com.example.outfitmanager

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.outfitmanager.ui.AddItemActivity
import com.example.outfitmanager.ui.ClothingAdapter
import com.example.outfitmanager.ui.DetailActivity
import com.example.outfitmanager.ui.OutfitActivity
import com.example.outfitmanager.ui.OutfitListActivity
import com.example.outfitmanager.viewmodel.ClothingViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private val viewModel: ClothingViewModel by viewModels()
    private lateinit var adapter: ClothingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupRecyclerView()
        setupFab()
        observeData()

        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)
            .setOnMenuItemClickListener { item ->
                if (item.itemId == R.id.action_outfits) {
                    startActivity(Intent(this, OutfitListActivity::class.java))
                    true
                } else false
            }
    }

    private fun setupRecyclerView() {
        adapter = ClothingAdapter { item ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_ITEM_ID, item.id)
                putExtra(DetailActivity.EXTRA_ITEM_NAME, item.name)
                putExtra(DetailActivity.EXTRA_ITEM_CATEGORY, item.category)
                putExtra(DetailActivity.EXTRA_ITEM_TAGS, item.tags)
                putExtra(DetailActivity.EXTRA_ITEM_IMAGE, item.imagePath)
            }
            startActivity(intent)
        }
        findViewById<RecyclerView>(R.id.recyclerView).apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            adapter = this@MainActivity.adapter
        }
    }

    private fun setupFilters(categories: List<String>, tags: List<String>) {
        setupCategoryChips(categories)
        setupTagChips(tags)
    }

    private fun setupCategoryChips(categories: List<String>) {
        val chipGroup = findViewById<LinearLayout>(R.id.filterCategoryGroup)
        chipGroup.removeAllViews()

        val allChip = Chip(this).apply {
            text = "Vše"
            isCheckable = true
            isChecked = true
            setOnCheckedChangeListener { _, checked ->
                if (checked) viewModel.setCategory(null)
            }
        }
        chipGroup.addView(allChip)

        categories.take(4).forEach { category ->
            val chip = Chip(this).apply {
                text = category
                isCheckable = true
                setOnCheckedChangeListener { _, checked ->
                    if (checked) viewModel.setCategory(category)
                }
            }
            chipGroup.addView(chip)
        }

        findViewById<MaterialButton>(R.id.btnMoreCategories).apply {
            visibility = if (categories.size > 4) View.VISIBLE else View.INVISIBLE
            setOnClickListener {
                showAllDialog("Kategorie", listOf("Vše") + categories) { selected ->
                    viewModel.setCategory(if (selected == "Vše") null else selected)
                }
            }
        }
    }

    private fun setupTagChips(tags: List<String>) {
        val chipGroup = findViewById<LinearLayout>(R.id.filterTagGroup)
        chipGroup.removeAllViews()

        tags.take(4).forEach { tag ->
            val chip = Chip(this).apply {
                text = tag
                isCheckable = true
                setOnCheckedChangeListener { _, checked ->
                    if (checked) viewModel.setTag(tag)
                    else viewModel.setTag(null)
                }
            }
            chipGroup.addView(chip)
        }

        findViewById<MaterialButton>(R.id.btnMoreTags).apply {
            visibility = if (tags.size > 4) View.VISIBLE else View.INVISIBLE
            setOnClickListener {
                showAllDialog("Tagy", tags) { selected ->
                    viewModel.setTag(selected)
                }
            }
        }
    }

    private fun showAllDialog(title: String, items: List<String>, onSelected: (String) -> Unit) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setItems(items.toTypedArray()) { _, index ->
                onSelected(items[index])
            }
            .show()
    }

    private fun setupFab() {
        findViewById<FloatingActionButton>(R.id.fabAddItem).setOnClickListener {
            startActivity(Intent(this, AddItemActivity::class.java))
        }
    }

    private fun observeData() {
        viewModel.filteredItems.observe(this) { items ->
            adapter.submitList(items)
        }
        viewModel.categories.observe(this) { categories ->
            viewModel.tags.value?.let { tags -> setupFilters(categories, tags) }
        }
        viewModel.tags.observe(this) { tags ->
            viewModel.categories.value?.let { categories -> setupFilters(categories, tags) }
        }
    }
}