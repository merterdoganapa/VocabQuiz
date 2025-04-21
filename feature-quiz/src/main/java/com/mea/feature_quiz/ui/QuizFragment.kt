package com.mea.feature_quiz.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import com.mea.core_data.base.BaseFragmentTest
import com.mea.feature_quiz.R
import com.mea.feature_quiz.databinding.FragmentQuizBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class QuizFragment : BaseFragmentTest<FragmentQuizBinding, QuizViewModel>() {

    companion object {
        fun newInstance() = QuizFragment()
    }

    override val bindingVariable: Int
        get() = com.mea.feature_quiz.BR.viewModel

    override fun getLayoutRes(): Int {
        return R.layout.fragment_quiz
    }

    override val viewModel: QuizViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnNextQuestion.setOnClickListener {
            viewModel.nextQuestion()
        }
        binding.rbOption1.setOnClickListener {
            viewModel.selectAnswer(0)
        }
        binding.rbOption2.setOnClickListener {
            viewModel.selectAnswer(1)
        }
        binding.rbOption3.setOnClickListener {
            viewModel.selectAnswer(2)
        }
        binding.rbOption4.setOnClickListener {
            viewModel.selectAnswer(3)
        }
        viewModel.currentQuestion.observe(viewLifecycleOwner) { question ->
//            binding.questionTextView.text = question?.questionText
//            binding.answerOptionsRecyclerView.adapter =
//                AnswerOptionsAdapter(question?.answerOptions ?: emptyList())
        }
    }
}