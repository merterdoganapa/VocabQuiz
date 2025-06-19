package com.mea.feature_main.ui.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mea.core_data.data.model.Word
import com.mea.feature_main.R

class RecommendedWordsAdapter(
    private var words: List<Word> = emptyList()
) : RecyclerView.Adapter<RecommendedWordsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ViewHolder(inflater.inflate(R.layout.item_recommended_word, parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val word = words[position]
        holder.word.text = word.word
        word.translations
            .values
            .firstOrNull()
            ?.let { translation ->
                holder.exampleSentence.text = translation.firstOrNull { it.examples.isNotEmpty() }
                    ?.examples?.get(0)?.sentence
            }
    }

    override fun getItemCount(): Int {
        return words.size
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val word: TextView = view.findViewById(R.id.tvWord1)

        //        val translation: TextView = view.findViewById(R.id.tvTranslation)
        val exampleSentence: TextView = view.findViewById(R.id.tvExampleSentence)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateWords(words: List<Word>) {
        this.words = words
        notifyDataSetChanged()
    }
}