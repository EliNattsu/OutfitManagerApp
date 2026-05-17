package com.example.outfitmanager.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.outfitmanager.R
import com.example.outfitmanager.data.ClothingItem

class ClothingAdapter(
    private val onItemClick: (ClothingItem) -> Unit
) : ListAdapter<ClothingItem, ClothingAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.imageViewItem)
        val name: TextView = view.findViewById(R.id.textViewName)
        val category: TextView = view.findViewById(R.id.textViewCategory)
        val tags: TextView = view.findViewById(R.id.textViewTags)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_clothing, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.name.text = item.name
        holder.category.text = item.category
        holder.tags.text = item.tags
        holder.image.load(item.imagePath)
        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<ClothingItem>() {
        override fun areItemsTheSame(a: ClothingItem, b: ClothingItem) = a.id == b.id
        override fun areContentsTheSame(a: ClothingItem, b: ClothingItem) = a == b
    }
}