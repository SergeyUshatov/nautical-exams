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
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionOptionUiDto
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.presentation.mappers.toAnswer
import com.sergius.exam.presentation.mappers.toExamResult
import com.sergius.exam.presentation.mappers.toQuestionNumberUiDto
import com.sergius.exam.presentation.mappers.toQuestionUiDto
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SimulateExamViewModel(
    private val examRepository: ExamRepository,
    private val appSettings: AppSettings
) : ViewModel() {

    init {
        viewModelScope.launch {
            val externalUserId = appSettings.getCurrentUserId()
            val user = examRepository.getUserByExternalId(externalUserId)
            userId = user.id ?: ""
            category = appSettings.getSelectedCategory()
            initExamQuestions()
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

    fun saveAnswer() {
        val find = _answers.find { it.questionId == currentQuestion.value.id }
        val op = currentQuestion.value.options.find { it.selected }
        val answer = find?.copy(
            selectedOption = op?.answerOption!!,
            correctOption = currentQuestion.value.options.find { it.isCorrect }?.answerOption!!,
        )
        viewModelScope.launch {
            examRepository.upsertAnswer(answer!!, examId)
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
            val currentIndex = _questionsUi.indexOf(currentQuestion.value)
            currentQuestion.value = _questionsUi[currentIndex + 1]
        }
    }

    private fun initExamQuestions(): List<QuestionUiDto> {
        viewModelScope.launch {
            if (_questionsUi.isEmpty()) {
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
        return currentQuestion.value.options.first<QuestionOptionUiDto> { it.selected }.isCorrect
    }

}