package com.mea.feature_flashcards.ui.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mea.feature_flashcards.R
import com.mea.feature_flashcards.databinding.ItemWordReviewBinding
import com.mea.feature_flashcards.domain.model.Flashcard
import com.mea.feature_flashcards.ui.FlashcardResponse
import com.mea.feature_flashcards.ui.Response

class WordReviewAdapter : ListAdapter<FlashcardResponse, WordReviewAdapter.WordReviewViewHolder>(WordReviewDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordReviewViewHolder {
        val binding = ItemWordReviewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return WordReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WordReviewViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class WordReviewViewHolder(
        private val binding: ItemWordReviewBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(response: FlashcardResponse) {
            binding.apply {
                tvWord.text = response.flashcard.word
                tvMeaning.text = response.flashcard.translations["tr"]?.get(0)?.translation
                
                val (statusText, statusBg) = when (response.response) {
                    Response.Know -> Pair(
                        root.context.getString(com.mea.core_data.R.string.known),
                        R.drawable.bg_status_green
                    )
                    Response.DontKnow -> Pair(
                        root.context.getString(com.mea.core_data.R.string.need_practice),
                        R.drawable.bg_status_red
                    )
                }
                
                tvStatus.text = statusText
                tvStatus.setBackgroundResource(statusBg)
            }
        }
    }

    private class WordReviewDiffCallback : DiffUtil.ItemCallback<FlashcardResponse>() {
        override fun areItemsTheSame(oldItem: FlashcardResponse, newItem: FlashcardResponse): Boolean {
            return oldItem.flashcard.id == newItem.flashcard.id
        }

        override fun areContentsTheSame(oldItem: FlashcardResponse, newItem: FlashcardResponse): Boolean {
            return oldItem == newItem
        }
    }
} 