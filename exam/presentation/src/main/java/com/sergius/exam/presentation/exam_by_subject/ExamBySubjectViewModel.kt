package com.sergius.exam.presentation.exam_by_subject

import androidx.lifecycle.viewModelScope
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.util.ResultState
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.presentation.ExamViewModel
import com.sergius.exam.presentation.mappers.toAnswer
import com.sergius.exam.presentation.mappers.toExamResult
import com.sergius.exam.presentation.mappers.toQuestionNumberUiDto
import com.sergius.exam.presentation.mappers.toQuestionUiDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class ExamBySubjectViewModel(
    examRepository: ExamRepository,
    appSettings: AppSettings,
    adMobManager: IInterstitialAdManager,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher)
) : ExamViewModel(
    examRepository = examRepository,
    appSettings = appSettings,
    adMobManager = adMobManager,
    dispatcher = dispatcher,
    coroutineScope = coroutineScope
) {
    private val _state = MutableStateFlow(ExamBySubjectState())
    val state = _state
        .onStart {
            _state.update {
                val userId = appSettings.getCurrentUserId()
                val selectedCategory = appSettings.getSelectedCategory()
                val subject = appSettings.getSelectedSubject()
                val mode = appSettings.getSelectedSubMode()
                val questions = it.questions.ifEmpty {
                    val questionsBySubject = if (mode == ExamSubMode.ALL_QUESTIONS) {
                        examRepository.getQuestionsBySubject(subject)
                    } else {
                        examRepository.getUnansweredAndIncorrectQuestionsBySubject(subject, userId)
                    }

                    questionsBySubject.map {
                        it.toQuestionUiDto().copy(questionNumber = questionsBySubject.indexOf(it) + 1)
                    }
                }

                val examResult = ExamResultUi(
                    userId = userId,
                    category = selectedCategory,
                    type = ExamResultType.BySubject
                ).toExamResult()
                val examId = examRepository.upsertExamResult(examResult = examResult)

                it.copy(
                    userId = userId,
                    examId = examId,
                    selectedCategory = selectedCategory,
                    mode = mode,
                    subject = subject,
                    questions = questions,
                    questionsNumbers = questions.map { it.toQuestionNumberUiDto() },
                    currentQuestion = questions.first(),
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ExamBySubjectState(isLoading = true)
        )

    fun proceedToTheNextQuestion() {
        if (!_state.value.isLastQuestion()) {
            Timber.i("Proceeding To The Next Question")
            _state.update {
                it.copy(
                    currentQuestion = it.questions[it.questions.indexOf(it.currentQuestion) + 1]
                )
            }
        }
    }

    /**
     * Checks if the currently selected option in the current question is correct.
     *
     * This function determines the correctness of the user's answer for the currently displayed question.
     * It searches through the options of the `currentQuestion` and identifies the option that has been marked as `selected`.
     * Then, it checks the `isCorrect` property of that selected option to return whether the selected option is the correct answer.
     *
     * @return `true` if the selected option is correct, `false` otherwise.
     */
    fun isSelectedOptionCorrect(): Boolean {
        val selectedOption = _state.value.currentQuestion.options.first { it.selected }
        val isCorrect = selectedOption.isCorrect
        Timber.i("Checking selected option: ${selectedOption.answerOption}, is correct: $isCorrect")
        return isCorrect
    }

    fun saveAnswer(onError: () -> Unit = {}) {
        coroutineScope.launch(dispatcher) {
            Timber.i("Saving answer")
            val answer = _state.value.currentQuestion.toAnswer().copy(
                examResultId = _state.value.examId,
                userId = _state.value.userId!!
            )

            val answerResult = examRepository.upsertAnswer(answer)
            if (answerResult !is ResultState.Success) {
                Timber.e("Failed to save answer due to: $answerResult")
                onError()
            } else {
                Timber.i("Answer saved with id: ${answerResult.data}")
            }
        }
    }
}