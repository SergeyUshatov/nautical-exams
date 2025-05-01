package com.sergius.exam.presentation.simulate_exam

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.util.ResultState
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.presentation.mappers.toAnswer
import com.sergius.exam.presentation.mappers.toExamResult
import com.sergius.exam.presentation.mappers.toQuestionNumberUiDto
import com.sergius.exam.presentation.mappers.toQuestionUiDto
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber

class SimulateExamViewModel(
    private val examRepository: ExamRepository,
    private val appSettings: AppSettings
) : ViewModel() {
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

    private val _questionsUi = mutableStateListOf<QuestionUiDto>()
    private val _questionsNumbers = mutableStateListOf<QuestionNumberUiDto>()
    val questionsNumbers: List<QuestionNumberUiDto> = _questionsNumbers

    var examId by mutableStateOf("")
        private set

    private var userId by mutableStateOf("")

    private val _answers = mutableStateListOf<Answer>()

    var currentQuestion = mutableStateOf(QuestionUiDto(id = "", userId = ""))
        private set

    fun isLastQuestion(): Boolean {
        return currentQuestion.value.questionNumber == _questionsNumbers.size
    }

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

    fun proceedToTheNextQuestion() {
        if (!isLastQuestion()) {
            Timber.i("Proceeding To The Next Question")
            val currentIndex = _questionsUi.indexOf(currentQuestion.value)
            currentQuestion.value = _questionsUi[currentIndex + 1]
        }
    }

    private fun initExamQuestions(): List<QuestionUiDto> {
        viewModelScope.launch {
            _isLoading.value = true
            if (_questionsUi.isEmpty()) {
                Timber.e("Initializing exam questions")
                val questions = when (category) {
                    ExamCategory.PNB -> {
                        examRepository.getExamQuestionsBySubject(ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PNB_PER_SAFETY_AT_SEA_SEA) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PNB_PER_LEGISLATION) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PNB_PER_REGULATIONS) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PNB_PER_INTERNATIONAL_REGULATIONS_PREVENTING_COLLISIONS)
                    }

                    ExamCategory.PER -> {
                        examRepository.getExamQuestionsBySubject(ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PNB_PER_MOORING_AND_ANCHORING_ELEMENTS) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PNB_PER_SAFETY_AT_SEA_SEA) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PNB_PER_LEGISLATION) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PNB_PER_REGULATIONS) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PNB_PER_INTERNATIONAL_REGULATIONS_PREVENTING_COLLISIONS) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PER_MANEUVERING_AND_NAVIGATION) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PER_EMERGENCIES_AT_SEA) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PER_METEOROLOGY) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PER_NAVIGATION_THEORY) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PER_NAVIGATION_CHART)
                    }

                    ExamCategory.PER_Reducido -> {
                        examRepository.getExamQuestionsBySubject(ExamSubject.PER_MANEUVERING_AND_NAVIGATION) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PER_EMERGENCIES_AT_SEA) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PER_METEOROLOGY) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PER_NAVIGATION_THEORY) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PER_NAVIGATION_CHART)
                    }

                    ExamCategory.PY -> {
                        examRepository.getExamQuestionsBySubject(ExamSubject.PY_SAFETY_AT_SEA) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PY_METEOROLOGY) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PY_NAVIGATION_THEORY) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.PY_NAVIGATION_CHART)
                    }

                    ExamCategory.CY -> {
                        examRepository.getExamQuestionsBySubject(ExamSubject.CY_NAVIGATION_THEORY) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.CY_NAVIGATION_CALCULATIONS) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.CY_METEOROLOGY) +
                                examRepository.getExamQuestionsBySubject(ExamSubject.CY_ENGLISH)
                    }

                    else -> emptyList()
                }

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