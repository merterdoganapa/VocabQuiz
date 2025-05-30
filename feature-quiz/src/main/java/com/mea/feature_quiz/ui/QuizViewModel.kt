package com.mea.feature_quiz.ui

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.mea.core_data.base.BaseViewModel
import com.mea.core_data.data.UserManager
import com.mea.feature_quiz.R
import com.mea.feature_quiz.data.model.Question
import com.mea.feature_quiz.domain.usecase.GetQuestionsUseCase
import com.mea.feature_quiz.domain.usecase.MarkWordsAsLearnedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

data class QuestionAttempt(
    val questionId: String,
    val questionWord: String,
    val userAnswer: String?,
    val correctAnswer: String,
    val isCorrect: Boolean,
    val isSkipped: Boolean
)

data class QuizResult(
    val totalQuestions: Int,
    val correctAnswers: Int,
    val accuracy: Int,
    val incorrectAnswers: List<QuestionReview>,
    val questionAttempts: List<QuestionAttempt>
)

data class QuestionReview(
    val question: String,
    val userAnswer: String,
    val correctAnswer: String
)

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

    private var _quizResult = MutableLiveData<QuizResult>()
    val quizResult: LiveData<QuizResult> = _quizResult

    private var _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    private var _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private var questions: List<Question> = emptyList()
    private var currentQuestionIndex: Int = 0
    private var incorrectAnswers = mutableListOf<QuestionReview>()
    private var answeredQuestions = mutableSetOf<Int>()
    private var questionAttempts = mutableListOf<QuestionAttempt>()

    private var learnedWords: MutableSet<String> = mutableSetOf()

    private var _isLastQuestion = MutableLiveData<Boolean>()
    val isLastQuestion: LiveData<Boolean> = _isLastQuestion

    private var _retryQuestionId = MutableLiveData<String?>()
    val retryQuestionId: LiveData<String?> = _retryQuestionId

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            _isLoading.value = true
            questions = getQuestions(userManager.getUserData()?.userId ?: "") ?: emptyList()
            
            if (questions.isEmpty()) {
                _error.value = context.getString(com.mea.core_data.R.string.no_questions_available)
                _isLoading.value = false
                return@launch
            }

            _isLastQuestion.value = questions.size <= 1
            updateQuestionScreenData(0)
            _isLoading.value = false
        }
    }

    private fun updateQuestionScreenData(currentQuestionIndex: Int) {
        if (questions.isEmpty() || currentQuestionIndex >= questions.size) return

        _questionData.value = QuestionScreenData(
            questionIndexInfo = context.getString(
                com.mea.core_data.R.string.question_index_info,
                (currentQuestionIndex + 1).toString(),
                questions.size.toString()
            ),
            questionWord = questions[currentQuestionIndex].questionWord,
            answers = questions[currentQuestionIndex].answers.map {
                it.translation["tr"]?.firstOrNull()?.translation ?: ""
            },
            correctAnswerIndex = questions[currentQuestionIndex].correctAnswerIndex
        )
    }

    fun selectAnswer(index: Int) {
        if (_selectedAnswerIndex.value != null || answeredQuestions.contains(currentQuestionIndex)) return

        answeredQuestions.add(currentQuestionIndex)
        _selectedAnswerIndex.value = index
        val correctAnswerIndex = questions[currentQuestionIndex].correctAnswerIndex

        val currentQuestion = questions[currentQuestionIndex]
        val userAnswer =
            currentQuestion.answers[index].translation["tr"]?.firstOrNull()?.translation ?: ""
        val correctAnswer =
            currentQuestion.answers[correctAnswerIndex].translation["tr"]?.firstOrNull()?.translation
                ?: ""
        val isCorrect = index == correctAnswerIndex

        // Add question attempt
        questionAttempts.add(
            QuestionAttempt(
                questionId = currentQuestion.questionId,
                questionWord = currentQuestion.questionWord,
                userAnswer = userAnswer,
                correctAnswer = correctAnswer,
                isCorrect = isCorrect,
                isSkipped = false
            )
        )

        if (isCorrect) {
            learnedWords.add(currentQuestion.questionId)
        } else {
            incorrectAnswers.add(
                QuestionReview(
                    question = "What is the meaning of '${currentQuestion.questionWord}'?",
                    userAnswer = userAnswer,
                    correctAnswer = correctAnswer
                )
            )
        }
    }

    fun nextQuestion() {
        val nextIndex = currentQuestionIndex + 1
        if (nextIndex < questions.size) {
            // Add skipped question attempt if current question wasn't answered
            if (!answeredQuestions.contains(currentQuestionIndex)) {
                val currentQuestion = questions[currentQuestionIndex]
                questionAttempts.add(
                    QuestionAttempt(
                        questionId = currentQuestion.questionId,
                        questionWord = currentQuestion.questionWord,
                        userAnswer = null,
                        correctAnswer = currentQuestion.answers[currentQuestion.correctAnswerIndex].translation["tr"]?.firstOrNull()?.translation
                            ?: "",
                        isCorrect = false,
                        isSkipped = true
                    )
                )
            }

            currentQuestionIndex = nextIndex
            _selectedAnswerIndex.value = null
            _isLastQuestion.value = nextIndex == questions.size - 1
            updateQuestionScreenData(nextIndex)
        }
    }

    private fun calculateQuizResult() {
        val totalQuestions = questions.size
        val correctAnswers = learnedWords.size
        val accuracy = ((correctAnswers.toFloat() / totalQuestions.toFloat()) * 100).toInt()

        _quizResult.value = QuizResult(
            totalQuestions = totalQuestions,
            correctAnswers = correctAnswers,
            accuracy = accuracy,
            incorrectAnswers = incorrectAnswers.toList(),
            questionAttempts = questionAttempts.toList()
        )
    }

    private suspend fun getQuestions(userId: String): List<Question>? {
        return getQuestionsUseCase(userId)
    }

    fun onQuizCompleted() {
        // Handle last question if not answered
        if (!answeredQuestions.contains(currentQuestionIndex)) {
            val currentQuestion = questions[currentQuestionIndex]
            questionAttempts.add(
                QuestionAttempt(
                    questionId = currentQuestion.questionId,
                    questionWord = currentQuestion.questionWord,
                    userAnswer = null,
                    correctAnswer = currentQuestion.answers[currentQuestion.correctAnswerIndex].translation["tr"]?.firstOrNull()?.translation
                        ?: "",
                    isCorrect = false,
                    isSkipped = true
                )
            )
        }

        viewModelScope.launch {
            _isLoading.value = true
            markWordsAsLearnedUseCase(
                userManager.getUserData()?.userId ?: "",
                learnedWords.toList()
            )
            calculateQuizResult()
            _isLoading.value = false
        }
    }

    fun setRetryQuestion(questionId: String) {
        _retryQuestionId.value = questionId
    }

    fun clearRetryQuestion() {
        _retryQuestionId.value = null
    }
}

data class QuestionScreenData(
    val questionIndexInfo: String,
    val questionWord: String,
    val answers: List<String>,
    val correctAnswerIndex: Int? = null
)