package com.example.outfitmanager.ui

import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.example.outfitmanager.R
import com.example.outfitmanager.data.ClothingItem
import com.example.outfitmanager.viewmodel.ClothingViewModel
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import android.widget.ImageView
import coil.load
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddItemActivity : AppCompatActivity() {

    private val viewModel: ClothingViewModel by viewModels()
    private var currentImagePath: String? = null
    private var photoUri: Uri? = null

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            currentImagePath = photoUri?.path
            findViewById<ImageView>(R.id.imageViewPreview).load(photoUri)
        }
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            currentImagePath = copyImageToAppStorage(it)
            findViewById<ImageView>(R.id.imageViewPreview).load(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_item)

        setupToolbar()
        setupButtons()
        observeData()
    }

    private fun setupToolbar() {
        findViewById<MaterialToolbar>(R.id.toolbarAdd).setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupButtons() {
        findViewById<MaterialButton>(R.id.btnCamera).setOnClickListener {
            val photoFile = createImageFile()
            photoUri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                photoFile
            )
            cameraLauncher.launch(photoUri!!)
        }

        findViewById<MaterialButton>(R.id.btnGallery).setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener {
            saveItem()
        }
    }

    private fun observeData() {
        viewModel.categories.observe(this) { categories ->
            val chipGroup = findViewById<ChipGroup>(R.id.chipGroupCategories)
            chipGroup.removeAllViews()
            categories.forEach { category ->
                val chip = Chip(this).apply {
                    text = category
                    isCheckable = true
                }
                chipGroup.addView(chip)
            }
            // Chip pro přidání kategorie
            val addChip = Chip(this).apply {
                text = "+ Přidat"
                setOnClickListener { showAddDialog("kategorii") { viewModel.addCategory(it) } }
            }
            chipGroup.addView(addChip)
        }

        viewModel.tags.observe(this) { tags ->
            val chipGroup = findViewById<ChipGroup>(R.id.chipGroupTags)
            chipGroup.removeAllViews()
            tags.forEach { tag ->
                val chip = Chip(this).apply {
                    text = tag
                    isCheckable = true
                }
                chipGroup.addView(chip)
            }
            // Chip pro přidání tagu
            val addChip = Chip(this).apply {
                text = "+ Přidat"
                setOnClickListener { showAddDialog("tag") { viewModel.addTag(it) } }
            }
            chipGroup.addView(addChip)
        }
    }

    private fun showAddDialog(type: String, onConfirm: (String) -> Unit) {
        val input = android.widget.EditText(this).apply {
            hint = "Název $type"
            setPadding(48, 24, 48, 24)
        }
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Přidat $type")
            .setView(input)
            .setPositiveButton("Přidat") { _, _ ->
                val text = input.text.toString().trim()
                if (text.isNotEmpty()) onConfirm(text)
            }
            .setNegativeButton("Zrušit", null)
            .show()
    }

    private fun saveItem() {
        val imagePath = currentImagePath
        if (imagePath == null) {
            Toast.makeText(this, "Přidej prosím fotku", Toast.LENGTH_SHORT).show()
            return
        }

        val name = findViewById<TextInputEditText>(R.id.editTextName).text.toString().trim()
        val categoryChipGroup = findViewById<ChipGroup>(R.id.chipGroupCategories)
        val selectedCategory = categoryChipGroup.checkedChipId
            .takeIf { it != -1 }
            ?.let { findViewById<Chip>(it).text.toString() }
            ?: ""

        if (selectedCategory.isEmpty()) {
            Toast.makeText(this, "Vyber prosím kategorii", Toast.LENGTH_SHORT).show()
            return
        }

        val tagChipGroup = findViewById<ChipGroup>(R.id.chipGroupTags)
        val selectedTags =
            tagChipGroup.checkedChipIds.joinToString(",") { findViewById<Chip>(it).text.toString() }

        val item = ClothingItem(
            name = name.ifEmpty { selectedCategory },
            category = selectedCategory,
            imagePath = imagePath,
            tags = selectedTags
        )

        viewModel.insertItem(item)
        Toast.makeText(this, "Uloženo!", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun createImageFile(): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile("IMG_${timestamp}_", ".jpg", storageDir)
    }

    private fun copyImageToAppStorage(uri: Uri): String {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val destFile = File(storageDir, "IMG_${timestamp}.jpg")
        contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return destFile.absolutePath
    }
}