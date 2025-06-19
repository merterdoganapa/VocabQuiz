package com.mea.feature_quiz.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.mea.core_data.base.BaseFragment
import com.mea.feature_quiz.R
import com.mea.feature_quiz.databinding.FragmentQuizResultBinding
import com.mea.feature_quiz.ui.adapters.QuestionReviewAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class QuizResultFragment : BaseFragment<FragmentQuizResultBinding, QuizViewModel>() {

    companion object {
        private const val EXCELLENT_THRESHOLD = 0.8f // 80% and above
        private const val GOOD_THRESHOLD = 0.5f // 50% and above

        fun newInstance() = QuizResultFragment()
    }

    override val bindingVariable: Int
        get() = com.mea.feature_quiz.BR.viewModel

    override fun getLayoutRes(): Int {
        return R.layout.fragment_quiz_result
    }

    // Share ViewModel with QuizFragment
    override val viewModel: QuizViewModel by activityViewModels()

    private lateinit var questionReviewAdapter: QuestionReviewAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        questionReviewAdapter = QuestionReviewAdapter { attempt ->
            // Navigate back to quiz with the selected question
            viewModel.setRetryQuestion(attempt.questionId)
        }
        binding.rvQuestionsReview.apply {
            adapter = questionReviewAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            requireActivity().finish()
        }
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.rvQuestionsReview.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.quizResult.observe(viewLifecycleOwner) { result ->
            binding.apply {
                tvScore.text = getString(
                    com.mea.core_data.R.string.quiz_score_text,
                    result.correctAnswers,
                    result.totalQuestions
                )

                // Calculate performance percentage
                val performancePercentage = if (result.totalQuestions > 0) {
                    result.correctAnswers.toFloat() / result.totalQuestions
                } else 0f

                // Set motivational message based on performance
                tvGreatEffort.text = when {
                    performancePercentage >= EXCELLENT_THRESHOLD -> getString(com.mea.core_data.R.string.motivation_excellent)
                    performancePercentage >= GOOD_THRESHOLD -> getString(com.mea.core_data.R.string.motivation_good)
                    else -> getString(com.mea.core_data.R.string.motivation_keep_going)
                }
            }

            // Update review section visibility
            if (result.questionAttempts.isEmpty()) {
                binding.tvQuestionsReview.visibility = View.GONE
                binding.rvQuestionsReview.visibility = View.GONE
            } else {
                binding.tvQuestionsReview.visibility = View.VISIBLE
                binding.rvQuestionsReview.visibility = View.VISIBLE
                questionReviewAdapter.submitList(result.questionAttempts)
            }
        }
    }
} 