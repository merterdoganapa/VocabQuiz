package com.mea.feature_quiz.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.mea.feature_quiz.R
import com.mea.feature_quiz.databinding.FragmentQuizBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class QuizFragment : Fragment() {

    companion object {
        fun newInstance() = QuizFragment()
    }

    private val viewModel: QuizViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        DataBindingUtil.inflate<FragmentQuizBinding>(
            inflater,
            R.layout.fragment_quiz,
            container,
            false
        ).apply {
            lifecycleOwner = this@QuizFragment
            setVariable(com.mea.feature_quiz.BR.viewModel, this@QuizFragment.viewModel)
        }.also { return it.root }
    }


//    override fun getViewDataBinding(
//        inflater: LayoutInflater,
//        container: ViewGroup?
//    ): FragmentQuizBinding {
//        return DataBindingUtil.inflate(inflater, R.layout.fragment_quiz, container, false)
//    }
//
//    override fun getBindingVariable(): Int {
//        return BR.viewModel
//    }
//
//    override fun getViewModel(): BaseViewModel {
//        return viewModel
//    }
}