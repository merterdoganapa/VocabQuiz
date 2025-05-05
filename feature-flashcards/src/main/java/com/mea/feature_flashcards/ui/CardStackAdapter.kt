package com.mea.feature_flashcards.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mea.feature_flashcards.R

data class Spot(
    // Auto-incremented unique ID
    val id: Long = counter++,
    // Name of the spot
    val name: String,
    // City where the spot is located
    val city: String,
    // Related URL
    val url: String
) {
    companion object {
        // Counter to generate unique IDs
        private var counter = 0L
    }
}

data class Flashcard(
    val id: Long = counter++,
    val word: String,
    val translation: String
) {
    companion object {
        // Counter to generate unique IDs
        private var counter = 0L
    }
}


class CardStackAdapter(
    private var spots: List<Spot> = emptyList()
) : RecyclerView.Adapter<CardStackAdapter.ViewHolder>() {

    // Creates a new ViewHolder when needed
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ViewHolder(inflater.inflate(R.layout.item_spot, parent, false))
    }

    // Binds data to the ViewHolder
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val spot = spots[position]
        holder.name.text = spot.name
        holder.city.text = spot.city

        Glide.with(holder.image)
            .load(spot.url)
            .into(holder.image)
    }

    // Returns the total number of items
    override fun getItemCount(): Int {
        return spots.size
    }

    // Holds references to the views in each item
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.item_name)
        var city: TextView = view.findViewById(R.id.item_city)
        var image: ImageView = view.findViewById(R.id.item_image)
    }
}