package com.mea.feature_flashcards.ui.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mea.feature_flashcards.R
import com.mea.feature_flashcards.domain.model.Flashcard


class CardStackAdapter(
    private var flashcards: List<Flashcard> = emptyList()
) : RecyclerView.Adapter<CardStackAdapter.ViewHolder>() {

    // Creates a new ViewHolder when needed
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ViewHolder(inflater.inflate(R.layout.item_flashcard, parent, false))
    }

    // Binds data to the ViewHolder
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val flashcard = flashcards[position]
        holder.word.text = flashcard.word
        holder.translation.text = flashcard.translations["tr"]?.get(0) ?: "No translation available"
        holder.exampleSentence.text = flashcard.exampleSentence ?: "No example sentence available"
    }

    // Returns the total number of items
    override fun getItemCount(): Int {
        return flashcards.size
    }

    // Holds references to the views in each item
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val word: TextView = view.findViewById(R.id.tvWord)
        var translation: TextView = view.findViewById(R.id.tvTranslation)
        var exampleSentence: TextView = view.findViewById(R.id.tvExample)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateFlashcards(newFlashcards: List<Flashcard>) {
        flashcards = newFlashcards
        notifyDataSetChanged()
    }
}