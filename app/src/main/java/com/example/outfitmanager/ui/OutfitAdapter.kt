package com.example.outfitmanager.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.outfitmanager.R
import com.example.outfitmanager.data.Outfit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OutfitAdapter(
    private val onItemClick: (Outfit) -> Unit,
    private val onItemLongClick: (Outfit) -> Unit
) : ListAdapter<Outfit, OutfitAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.textViewOutfitName)
        val date: TextView = view.findViewById(R.id.textViewOutfitDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_outfit, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val outfit = getItem(position)
        holder.name.text = outfit.name
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        holder.date.text = sdf.format(Date(outfit.createdAt))
        holder.itemView.setOnClickListener { onItemClick(outfit) }
        holder.itemView.setOnLongClickListener {
            onItemLongClick(outfit)
            true
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Outfit>() {
        override fun areItemsTheSame(a: Outfit, b: Outfit) = a.id == b.id
        override fun areContentsTheSame(a: Outfit, b: Outfit) = a == b
    }
}