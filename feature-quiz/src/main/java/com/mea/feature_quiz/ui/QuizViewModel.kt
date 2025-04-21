package com.mea.feature_quiz.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.mea.core_data.UserManager
import com.mea.core_data.base.BaseViewModel
import com.mea.feature_quiz.data.source.Question
import com.mea.feature_quiz.domain.usecase.GetQuestionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val getQuestionsUseCase: GetQuestionsUseCase,
    private val userManager: UserManager
) : BaseViewModel() {

    private var _myData = MutableLiveData<QuestionScreenData>()
    var myData: LiveData<QuestionScreenData> = _myData

    private var _currentQuestionIndex = MutableLiveData<String>()
    var currentQuestionIndex: LiveData<String> = _currentQuestionIndex


    init {
        viewModelScope.launch {
            val questions = getQuestions(userManager.getUserData()?.userId ?: "")
            _myData.value = QuestionScreenData(
                currentQuestionIndex = 0,
                totalQuestionCount = questions?.size ?: 0,
                questions = questions ?: emptyList()
            )
            println(questions)
        }

        _currentQuestionIndex.value = "Test123"
    }

    private suspend fun getQuestions(userId: String): List<Question>? {
        return getQuestionsUseCase(userId)
    }

}

data class QuestionScreenData(
    val currentQuestionIndex: Int,
    val totalQuestionCount: Int,
    val questions: List<Question>,
)