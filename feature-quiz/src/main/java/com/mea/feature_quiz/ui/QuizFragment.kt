package com.mea.feature_quiz.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.activity.addCallback
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import com.mea.core_data.base.BaseFragment
import com.mea.core_data.setColor
import com.mea.feature_quiz.R
import com.mea.feature_quiz.databinding.FragmentQuizBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class QuizFragment : BaseFragment<FragmentQuizBinding, QuizViewModel>() {

    companion object {
        fun newInstance() = QuizFragment()
    }

    override val bindingVariable: Int
        get() = com.mea.feature_quiz.BR.viewModel

    override fun getLayoutRes(): Int {
        return R.layout.fragment_quiz
    }

    override val viewModel: QuizViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeViewModel()
        setupBackPressHandler()
    }

    private fun setupBackPressHandler() {
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            showConfirmationDialog()
        }
    }

    private fun showConfirmationDialog() {
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(com.mea.core_data.R.string.warning)
            .setMessage(com.mea.core_data.R.string.exit_confirmation)
            .setPositiveButton(com.mea.core_data.R.string.leave) { _, _ ->
                requireActivity().finish()
            }
            .setNegativeButton(com.mea.core_data.R.string.cancel, null)
            .show()

        dialog.setColor(AlertDialog.BUTTON_POSITIVE)
        dialog.setColor(AlertDialog.BUTTON_NEGATIVE)
    }

    override fun setupUI() {
        binding.apply {
            btnNextQuestion.setOnClickListener {
                this@QuizFragment.viewModel.nextQuestion()
                resetAnswerBackgrounds()
            }

            btnCompleteQuiz.setOnClickListener {
                onQuizCompleted()
            }

            rbOption1.setOnClickListener {
                this@QuizFragment.viewModel.selectAnswer(0)
            }

            rbOption2.setOnClickListener {
                this@QuizFragment.viewModel.selectAnswer(1)
            }

            rbOption3.setOnClickListener {
                this@QuizFragment.viewModel.selectAnswer(2)
            }

            rbOption4.setOnClickListener {
                this@QuizFragment.viewModel.selectAnswer(3)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.selectedAnswerIndex.observe(viewLifecycleOwner) { index ->
            if (index != null) {
                disableAnswerOptions()
                updateAnswerBackgrounds(index)
            }
        }

        viewModel.isLastQuestion.observe(viewLifecycleOwner) { isLast ->
            if (isLast) {
                binding.btnNextQuestion.visibility = View.GONE
                binding.btnCompleteQuiz.visibility = View.VISIBLE
            } else {
                binding.btnNextQuestion.visibility = View.VISIBLE
                binding.btnCompleteQuiz.visibility = View.GONE
            }
        }

        viewModel.questionData.observe(viewLifecycleOwner) { questionData ->
            resetAnswerBackgrounds()
            binding.radioGroup.clearCheck()
            setAnswerOptionsEnabled(true)
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                showErrorAndNavigateBack(it)
            }
        }
    }

    private fun updateAnswerBackgrounds(selectedIndex: Int) {
        val correctIndex = viewModel.questionData.value?.correctAnswerIndex ?: -1
        val isCorrect = selectedIndex == correctIndex

        // Reset all backgrounds first
        resetAnswerBackgrounds()

        // Set background for selected answer
        val selectedView = when (selectedIndex) {
            0 -> binding.rbOption1
            1 -> binding.rbOption2
            2 -> binding.rbOption3
            3 -> binding.rbOption4
            else -> null
        }

        // Set background for correct answer
        val correctView = when (correctIndex) {
            0 -> binding.rbOption1
            1 -> binding.rbOption2
            2 -> binding.rbOption3
            3 -> binding.rbOption4
            else -> null
        }

        selectedView?.setBackgroundColor(
            ContextCompat.getColor(
                requireContext(),
                if (isCorrect) com.mea.core_data.R.color.green else com.mea.core_data.R.color.red
            )
        )

        if (!isCorrect && correctView != null) {
            correctView.setBackgroundColor(
                ContextCompat.getColor(requireContext(), com.mea.core_data.R.color.green)
            )
        }
    }

    private fun resetAnswerBackgrounds() {
        binding.apply {
            rbOption1.setBackgroundColor(
                ContextCompat.getColor(requireContext(), com.mea.core_data.R.color.white)
            )
            rbOption2.setBackgroundColor(
                ContextCompat.getColor(requireContext(), com.mea.core_data.R.color.white)
            )
            rbOption3.setBackgroundColor(
                ContextCompat.getColor(requireContext(), com.mea.core_data.R.color.white)
            )
            rbOption4.setBackgroundColor(
                ContextCompat.getColor(requireContext(), com.mea.core_data.R.color.white)
            )
        }
    }

    private fun disableAnswerOptions() {
        setAnswerOptionsEnabled(false)
    }

    private fun setAnswerOptionsEnabled(enabled: Boolean) {
        binding.apply {
            rbOption1.isEnabled = enabled
            rbOption2.isEnabled = enabled
            rbOption3.isEnabled = enabled
            rbOption4.isEnabled = enabled
        }
    }

    @SuppressLint("CommitTransaction")
    private fun onQuizCompleted() {
        viewModel.onQuizCompleted()
        parentFragmentManager.beginTransaction()
            .replace(R.id.flFragment, QuizResultFragment.newInstance())
            .commit()
    }

    private fun showErrorAndNavigateBack(message: String) {
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(com.mea.core_data.R.string.warning)
            .setMessage(message)
            .setPositiveButton(com.mea.core_data.R.string.ok) { _, _ ->
                requireActivity().finish()
            }
            .setCancelable(false)
            .show()

        dialog.setColor(AlertDialog.BUTTON_POSITIVE)
    }
}