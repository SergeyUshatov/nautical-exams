package com.sergius.exam.presentation.simulate_exam

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.sergius.admob.data.IInterstitialAdManager
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.util.ResultState
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.domain.QuestionUiDto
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
import kotlinx.coroutines.launch
import timber.log.Timber

class SimulateExamViewModel(
    examRepository: ExamRepository,
    appSettings: AppSettings,
    adMobManager: IInterstitialAdManager,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher),
): ExamViewModel(
    examRepository = examRepository,
    appSettings = appSettings,
    adMobManager = adMobManager,
    dispatcher = dispatcher,
    coroutineScope = coroutineScope
) {
    private val _isStarted = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .onStart {
            userId = appSettings.getCurrentUserId()
            category = appSettings.getSelectedCategory()
            initExamQuestions()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(2000), false)

    fun start() {
        if (!_isStarted.value) {
            _isStarted.value = true
            Timber.i("Started exam simulation")
            _isLoading.value = true
        }
    }

    var category by mutableStateOf(ExamCategory.UNDEFINED)
        private set

    var examId by mutableStateOf("")
        private set

    private val _answers = mutableStateListOf<Answer>()

    private fun isFirstQuestion(): Boolean {
        return currentQuestion.value.questionNumber == 1
    }

    fun saveAnswer(onError: () -> Unit = {}) {
        val prePopulatedAnswer = _answers.find { it.questionId == currentQuestion.value.id }
        val selectedOption = currentQuestion.value.options.find { it.selected }

        val answer = prePopulatedAnswer?.copy(
            selectedOption = selectedOption?.answerOption!!,
            correctOption = currentQuestion.value.options.find { it.isCorrect }?.answerOption!!,
        )

        viewModelScope.launch {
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

    fun wait(timeToWait: Long = 1000, postWait: () -> Unit) {
        viewModelScope.launch {
            delay(timeToWait)
            postWait()
        }
    }



    private fun initExamQuestions(): List<QuestionUiDto> {
        viewModelScope.launch {
            _isLoading.value = true
            if (_questionsUi.isEmpty()) {
                Timber.e("Initializing exam questions")
                val questions = examRepository.getExamQuestionsByCategory(category)
                var index = 0
                val questionsUi = questions.map { it.toQuestionUiDto().copy(questionNumber = ++index) }
                val numbers = questionsUi.map { it.toQuestionNumberUiDto() }
                _questionsUi.clear()
                _questionsUi.addAll(questionsUi)
                _questionsNumbers.clear()
                _questionsNumbers.addAll(numbers)

                prepopulateExamResult()
            }

            if (_questionsUi.isNotEmpty() && currentQuestion.value.questionNumber == 0) {
                currentQuestion.value = _questionsUi.first()
            }
            _isLoading.value = false
        }

        return _questionsUi
    }

    private fun prepopulateExamResult() {
        viewModelScope.launch {
            if (isFirstQuestion() || examId == "") {
                val examResult = ExamResultUi(userId = userId, category = category, type = ExamResultType.Simulation)
                    .toExamResult()
                examId = examRepository.upsertExamResult(examResult = examResult)
            }

            val answers = _questionsUi.map {
                it.toAnswer().copy(
                    userId = userId,
                    examResultId = examId,
                    selectedOption = null
                )
            }
            val upsertAnswers = examRepository.upsertAnswers(answers)
            _answers.clear()
            _answers.addAll(upsertAnswers)
        }
    }

    fun isSelectedOptionCorrect(): Boolean {
        val selectedOption = currentQuestion.value.options.first { it.selected }
        val isCorrect = selectedOption.isCorrect
        Timber.i("Checking selected option: ${selectedOption.answerOption}, is correct: $isCorrect")
        return isCorrect
    }

}