package com.sergius.exam.presentation.simulate_exam

import androidx.lifecycle.viewModelScope
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResultType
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class SimulateExamViewModel(
    examRepository: ExamRepository,
    appSettings: AppSettings,
    adMobManager: IInterstitialAdManager,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
) : ExamViewModel(
    examRepository = examRepository,
    appSettings = appSettings,
    adMobManager = adMobManager,
    dispatcher = dispatcher,
    coroutineScope = coroutineScope
) {
    private val _state = MutableStateFlow(ExamSimulationState())
    val state = _state
        .onStart {
            _state.update {
                val userId = appSettings.getCurrentUserId()
                val category = appSettings.getSelectedCategory()
                val preQuestions = examRepository.getExamQuestionsByCategory(category)
                val questions = preQuestions.map {
                    it.toQuestionUiDto()
                        .copy(questionNumber = preQuestions.indexOf(it) + 1)
                }

                val examResult = ExamResultUi(
                    userId = userId,
                    category = category,
                    type = ExamResultType.Simulation
                ).toExamResult()
                val examId = examRepository.upsertExamResult(examResult = examResult)

                val preAnswers = questions.map {
                    it.toAnswer().copy(
                        userId = userId,
                        examResultId = examId,
                        selectedOption = null
                    )
                }
                val upsertedAnswers = examRepository.upsertAnswers(preAnswers)
                appSettings.setSelectedExamResultId(examId)

                it.copy(
                    userId = userId,
                    examId = examId,
                    selectedCategory = category,
                    questions = questions,
                    questionsNumbers = questions.map { it.toQuestionNumberUiDto() },
                    currentQuestion = questions.first(),
                    answers = upsertedAnswers,
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ExamSimulationState(isLoading = true)
        )

    fun saveAnswer(onError: () -> Unit = {}) {
        coroutineScope.launch(dispatcher) {
            val prePopulatedAnswer = _state.value.answers.find { it.questionId == _state.value.currentQuestion.id }
            val selectedOption = _state.value.currentQuestion.options.find { it.selected }

            val answer = prePopulatedAnswer?.copy(
                selectedOption = selectedOption?.answerOption!!,
                correctOption = _state.value.currentQuestion.options.find { it.isCorrect }?.answerOption!!,
            )

            Timber.i("Saving answer")
            val answerResult = examRepository.upsertAnswer(answer!!)
            if (answerResult !is ResultState.Success) {
                Timber.e("Failed to save answer due to: $answerResult")
                onError()
            } else {
                Timber.i("Answer saved with id: ${answerResult.data}")
            }
        }
    }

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

    fun isSelectedOptionCorrect(): Boolean {
        val selectedOption = _state.value.currentQuestion.options.first { it.selected }
        val isCorrect = selectedOption.isCorrect
        Timber.i("Checking selected option: ${selectedOption.answerOption}, is correct: $isCorrect")
        return isCorrect
    }
}