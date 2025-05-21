package com.mea.feature_quiz.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mea.feature_quiz.R
import com.mea.feature_quiz.databinding.ItemQuestionReviewBinding
import com.mea.feature_quiz.ui.QuestionAttempt

class QuestionReviewAdapter(
    private val onRetryClick: (QuestionAttempt) -> Unit
) : ListAdapter<QuestionAttempt, QuestionReviewAdapter.QuestionReviewViewHolder>(
    QuestionAttemptDiffCallback()
) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionReviewViewHolder {
        val binding = ItemQuestionReviewBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return QuestionReviewViewHolder(binding, onRetryClick)
    }

    override fun onBindViewHolder(holder: QuestionReviewViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class QuestionReviewViewHolder(
        private val binding: ItemQuestionReviewBinding,
        private val onRetryClick: (QuestionAttempt) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(attempt: QuestionAttempt) {
            binding.apply {
                // Set the attempt data
                this.attempt = attempt
                
                // Set status color based on attempt state
                val statusColorRes = when {
                    attempt.isSkipped -> com.mea.core_data.R.color.orange
                    attempt.isCorrect -> com.mea.core_data.R.color.green
                    else -> com.mea.core_data.R.color.red
                }
                
                tvStatus.setTextColor(
                    ContextCompat.getColor(root.context, statusColorRes)
                )

                // Set retry button click listener
                btnRetry.setOnClickListener {
                    onRetryClick(attempt)
                }
                
                // Ensure pending bindings are executed
                executePendingBindings()
            }
        }
    }

    private class QuestionAttemptDiffCallback : DiffUtil.ItemCallback<QuestionAttempt>() {
        override fun areItemsTheSame(oldItem: QuestionAttempt, newItem: QuestionAttempt): Boolean {
            return oldItem.questionId == newItem.questionId
        }

        override fun areContentsTheSame(oldItem: QuestionAttempt, newItem: QuestionAttempt): Boolean {
            return oldItem == newItem
        }
    }
} 