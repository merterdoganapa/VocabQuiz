package com.mea.feature_quiz.ui

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.mea.core_data.UserManager
import com.mea.core_data.base.BaseViewModel
import com.mea.feature_quiz.R
import com.mea.feature_quiz.data.source.Question
import com.mea.feature_quiz.domain.usecase.GetQuestionsUseCase
import com.mea.feature_quiz.domain.usecase.MarkWordsAsLearnedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val getQuestionsUseCase: GetQuestionsUseCase,
    private val markWordsAsLearnedUseCase: MarkWordsAsLearnedUseCase,
    private val userManager: UserManager,
    @ApplicationContext private val context: Context
) : BaseViewModel() {

    private var _questionData = MutableLiveData<QuestionScreenData>()
    val questionData: LiveData<QuestionScreenData> = _questionData

    private var _selectedAnswerIndex = MutableLiveData<Int?>()
    val selectedAnswerIndex: LiveData<Int?> = _selectedAnswerIndex

    private var questions: List<Question> = emptyList()
    private var currentQuestionIndex: Int = 0

    private var learnedWords: MutableSet<String> = mutableSetOf()

    private var _isLastQuestion = MutableLiveData<Boolean>()
    val isLastQuestion: LiveData<Boolean> = _isLastQuestion

    private var _quizState = MutableLiveData<QuizState>()
    val quizState: LiveData<QuizState> = _quizState

    init {
        viewModelScope.launch {
            questions = getQuestions(userManager.getUserData()?.userId ?: "") ?: emptyList()
            _isLastQuestion.value = questions.size <= 1
            updateQuestionScreenData(0)
        }
    }

    private fun updateQuestionScreenData(currentQuestionIndex: Int) {
        _questionData.value = QuestionScreenData(
            questionIndexInfo = context.getString(
                R.string.question_index_info,
                (currentQuestionIndex + 1).toString(),
                questions.size.toString()
            ),
            questionWord = questions[currentQuestionIndex].questionWord,
            answers = questions[currentQuestionIndex].answers.map {
                it.translation["tr"]?.firstOrNull() ?: ""
            },
            correctAnswerIndex = questions[currentQuestionIndex].correctAnswerIndex
        )
    }

    fun selectAnswer(index: Int) {
        if (_selectedAnswerIndex.value != null) return
        _selectedAnswerIndex.value = index
        val correctAnswerIndex = questions[currentQuestionIndex].correctAnswerIndex
        if (index == correctAnswerIndex) {
            learnedWords.add(questions[currentQuestionIndex].questionId)
        }
    }

    fun nextQuestion() {
        val nextIndex = currentQuestionIndex + 1
        if (nextIndex < questions.size) {
            currentQuestionIndex = nextIndex
            _selectedAnswerIndex.value = null
            _isLastQuestion.value = nextIndex == questions.size - 1
            updateQuestionScreenData(nextIndex)
        } else {
            // Quiz completed
            _isLastQuestion.value = true
            _quizState.value = QuizState.Completed
        }
    }

    private suspend fun getQuestions(userId: String): List<Question>? {
        return getQuestionsUseCase(userId)
    }

    fun onQuizCompleted() {
        viewModelScope.launch {
            markWordsAsLearnedUseCase(
                userManager.getUserData()?.userId ?: "",
                learnedWords.toList()
            )
            _quizState.value = QuizState.Completed
        }
    }
}

data class QuestionScreenData(
    val questionIndexInfo: String,
    val questionWord: String,
    val answers: List<String>,
    val correctAnswerIndex: Int? = null
)

sealed class QuizState {
    object InProgress : QuizState()
    object Completed : QuizState()
}