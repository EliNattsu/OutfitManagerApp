package com.example.outfitmanager.ui

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.example.outfitmanager.R
import com.example.outfitmanager.data.ClothingItem
import com.example.outfitmanager.viewmodel.ClothingViewModel
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import android.widget.ImageView
import android.widget.TextView

class DetailActivity : AppCompatActivity() {

    private val viewModel: ClothingViewModel by viewModels()

    companion object {
        const val EXTRA_ITEM_ID = "extra_item_id"
        const val EXTRA_ITEM_NAME = "extra_item_name"
        const val EXTRA_ITEM_CATEGORY = "extra_item_category"
        const val EXTRA_ITEM_TAGS = "extra_item_tags"
        const val EXTRA_ITEM_IMAGE = "extra_item_image"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val id = intent.getLongExtra(EXTRA_ITEM_ID, -1)
        val name = intent.getStringExtra(EXTRA_ITEM_NAME) ?: ""
        val category = intent.getStringExtra(EXTRA_ITEM_CATEGORY) ?: ""
        val tags = intent.getStringExtra(EXTRA_ITEM_TAGS) ?: ""
        val imagePath = intent.getStringExtra(EXTRA_ITEM_IMAGE) ?: ""

        setupToolbar()
        bindData(id, name, category, tags, imagePath)
    }

    private fun setupToolbar() {
        findViewById<MaterialToolbar>(R.id.toolbarDetail).setNavigationOnClickListener {
            finish()
        }
    }

    private fun bindData(id: Long, name: String, category: String, tags: String, imagePath: String) {
        findViewById<ImageView>(R.id.imageViewDetail).load(imagePath)
        findViewById<TextView>(R.id.textViewDetailName).text = name
        findViewById<TextView>(R.id.textViewDetailCategory).text = category

        val chipGroup = findViewById<ChipGroup>(R.id.chipGroupDetailTags)
        tags.split(",").filter { it.isNotBlank() }.forEach { tag ->
            val chip = Chip(this).apply {
                text = tag.trim()
                isClickable = false
            }
            chipGroup.addView(chip)
        }

        findViewById<MaterialButton>(R.id.btnDelete).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Smazat")
                .setMessage("Opravdu chceš smazat tento kus oblečení?")
                .setPositiveButton("Smazat") { _, _ ->
                    viewModel.deleteItem(
                        ClothingItem(
                            id = id,
                            name = name,
                            category = category,
                            tags = tags,
                            imagePath = imagePath
                        )
                    )
                    finish()
                }
                .setNegativeButton("Zrušit", null)
                .show()
        }
    }
}