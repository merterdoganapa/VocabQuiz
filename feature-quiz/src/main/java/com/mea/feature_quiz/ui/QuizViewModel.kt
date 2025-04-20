package com.mea.feature_quiz.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.model.word.Word
import com.mea.feature_quiz.data.source.Question
import com.mea.feature_quiz.domain.usecase.GetQuestionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val getQuestionsUseCase: GetQuestionsUseCase
) : ViewModel() {

    init {
        viewModelScope.launch {
            val xd = getQuestions("test")
            println(xd)
        }
    }

    private suspend fun getQuestions(userId: String): List<Question>? {
        return getQuestionsUseCase(userId)
    }

}