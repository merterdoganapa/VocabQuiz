package com.mea.feature_quiz.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mea.feature_quiz.databinding.ItemQuestionReviewBinding

class QuestionReviewAdapter : ListAdapter<QuestionReview, QuestionReviewAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemQuestionReviewBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(
        private val binding: ItemQuestionReviewBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(review: QuestionReview) {
            binding.review = review
            binding.executePendingBindings()
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<QuestionReview>() {
        override fun areItemsTheSame(oldItem: QuestionReview, newItem: QuestionReview): Boolean {
            return oldItem.question == newItem.question
        }

        override fun areContentsTheSame(oldItem: QuestionReview, newItem: QuestionReview): Boolean {
            return oldItem == newItem
        }
    }
} 