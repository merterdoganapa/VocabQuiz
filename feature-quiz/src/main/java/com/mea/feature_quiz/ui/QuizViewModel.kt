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

    private var _questionData = MutableLiveData<QuestionScreenData>()
    val questionData: LiveData<QuestionScreenData> = _questionData

    private var _currentQuestionIndex = MutableLiveData(0)
    val currentQuestionIndex: LiveData<Int> = _currentQuestionIndex

    private var _currentQuestion = MutableLiveData<Question>()
    val currentQuestion: LiveData<Question> = _currentQuestion

    private var _selectedAnswerIndex = MutableLiveData<Int?>()
    val selectedAnswerIndex: LiveData<Int?> = _selectedAnswerIndex

    private var _correctAnswerIndex = MutableLiveData<Int?>()
    val correctAnswerIndex: LiveData<Int?> = _correctAnswerIndex

    private var questions: List<Question> = emptyList()

    init {
        viewModelScope.launch {
            questions = getQuestions(userManager.getUserData()?.userId ?: "") ?: emptyList()
            updateQuestionScreenData(0)
        }
    }

    private fun updateQuestionScreenData(currentQuestionIndex: Int) {
        _questionData.value = QuestionScreenData(
            currentQuestionIndex = currentQuestionIndex,
            totalQuestionCount = questions.size,
            questionWord = questions[currentQuestionIndex].questionWord,
            answers = questions[currentQuestionIndex].answers.map {
                it.translation["tr"]?.firstOrNull() ?: ""
            }
        )
        _currentQuestion.value = questions[currentQuestionIndex]
        _correctAnswerIndex.value = questions[currentQuestionIndex].correctAnswerIndex
    }

    fun selectAnswer(index: Int) {
        if (_selectedAnswerIndex.value != null) return
        _selectedAnswerIndex.value = index
    }

    fun nextQuestion() {
        val nextIndex = (_currentQuestionIndex.value ?: 0) + 1
        if (nextIndex < questions.size) {
            _currentQuestionIndex.value = nextIndex
            _selectedAnswerIndex.value = null
            _correctAnswerIndex.value = null
            updateQuestionScreenData(nextIndex)
        } else {
            // Quiz bitti – UI'ye bu durumu da haber verebilirsin
        }
    }

    private suspend fun getQuestions(userId: String): List<Question>? {
        return getQuestionsUseCase(userId)
    }
}

data class QuestionScreenData(
    val currentQuestionIndex: Int,
    val totalQuestionCount: Int,
    val questionWord: String,
    val answers: List<String>,
)