package com.mea.feature_quiz.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mea.core_data.data.UserManager
import com.mea.feature_quiz.data.model.Question
import com.mea.feature_quiz.domain.usecase.GetQuestionsUseCase
import com.mea.feature_quiz.domain.usecase.MarkWordsAsLearnedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Number of choices shown per question. The backend sends more; we trim to this. */
internal const val OPTION_COUNT = 4

/** One question, already reduced to [OPTION_COUNT] choices. */
data class QuizQuestion(
    val id: String,
    val word: String,
    val partOfSpeech: String,
    val level: String,
    val options: List<String>,
    val correctIndex: Int,
)

data class QuestionAttempt(
    val questionId: String,
    val questionWord: String,
    val userAnswer: String?,
    val correctAnswer: String,
    val isCorrect: Boolean,
    val isSkipped: Boolean,
)

data class QuizResult(
    val totalQuestions: Int,
    val correctAnswers: Int,
    val attempts: List<QuestionAttempt>,
    /** False when sending the learned words to the server failed. */
    val progressSaved: Boolean,
)

data class QuizUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    /** Choice picked for the current question, null until answered. */
    val selectedIndex: Int? = null,
    val isSubmitting: Boolean = false,
    val result: QuizResult? = null,
) {
    val current: QuizQuestion? get() = questions.getOrNull(currentIndex)
    val isLastQuestion: Boolean get() = currentIndex == questions.lastIndex
    val isEmpty: Boolean get() = !isLoading && !hasError && questions.isEmpty()
}

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val getQuestionsUseCase: GetQuestionsUseCase,
    private val markWordsAsLearnedUseCase: MarkWordsAsLearnedUseCase,
    private val userManager: UserManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    /** Picked choice per question index; questions with no entry were skipped. */
    private val answers = mutableMapOf<Int, Int>()

    private val userId: String get() = userManager.getUserData()?.userId.orEmpty()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { QuizUiState(isLoading = true) }
            try {
                val questions = getQuestionsUseCase(userId).orEmpty().mapNotNull { it.toQuizQuestion() }
                answers.clear()
                _uiState.update { QuizUiState(isLoading = false, questions = questions) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { QuizUiState(isLoading = false, hasError = true) }
            }
        }
    }

    fun selectAnswer(index: Int) {
        val state = _uiState.value
        if (state.selectedIndex != null || state.current == null) return
        answers[state.currentIndex] = index
        _uiState.update { it.copy(selectedIndex = index) }
    }

    /** Moves on without answering (counts as skipped) or after answering. */
    fun nextQuestion() {
        val state = _uiState.value
        if (state.isLastQuestion) return
        _uiState.update { it.copy(currentIndex = it.currentIndex + 1, selectedIndex = null) }
    }

    fun completeQuiz() {
        val state = _uiState.value
        if (state.isSubmitting || state.result != null) return

        val attempts = state.questions.mapIndexed { index, question ->
            val picked = answers[index]
            QuestionAttempt(
                questionId = question.id,
                questionWord = question.word,
                userAnswer = picked?.let { question.options[it] },
                correctAnswer = question.options[question.correctIndex],
                isCorrect = picked == question.correctIndex,
                isSkipped = picked == null,
            )
        }
        val learnedIds = attempts.filter { it.isCorrect }.map { it.questionId }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val saved = try {
                if (learnedIds.isNotEmpty()) markWordsAsLearnedUseCase(userId, learnedIds)
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    result = QuizResult(
                        totalQuestions = attempts.size,
                        correctAnswers = learnedIds.size,
                        attempts = attempts,
                        progressSaved = saved,
                    ),
                )
            }
        }
    }
}

/**
 * The backend returns the correct word among ~10 distractors, with `correctAnswerIndex` pointing
 * into that list. We keep the correct answer, add up to three distinct distractors and shuffle,
 * so the correct answer is always one of the visible choices.
 */
internal fun Question.toQuizQuestion(): QuizQuestion? {
    fun text(answer: com.mea.feature_quiz.data.model.Answer) =
        answer.translation["tr"]?.firstOrNull()?.translation.orEmpty().trim()

    val correct = answers.getOrNull(correctAnswerIndex)?.let(::text)?.takeIf { it.isNotEmpty() } ?: return null
    val distractors = answers
        .filterIndexed { index, _ -> index != correctAnswerIndex }
        .map(::text)
        .filter { it.isNotEmpty() && !it.equals(correct, ignoreCase = true) }
        .distinct()
        .shuffled()
        .take(OPTION_COUNT - 1)
    if (distractors.isEmpty()) return null

    val options = (distractors + correct).shuffled()
    return QuizQuestion(
        id = questionId,
        word = questionWord,
        partOfSpeech = partOfSpeech,
        level = level,
        options = options,
        correctIndex = options.indexOf(correct),
    )
}
