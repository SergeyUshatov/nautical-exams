package com.sergius.exam.presentation.exam_by_subject

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.exam.CategoryId
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionUiDto
import com.sergius.exam.presentation.mappers.toAnswer
import com.sergius.exam.presentation.mappers.toExamResult
import com.sergius.exam.presentation.mappers.toQuestionNumberUiDto
import com.sergius.exam.presentation.mappers.toQuestionUiDto
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExamBySubjectViewModel(
    private val examRepository: ExamRepository
) : ViewModel() {

    var selectedCategory by mutableStateOf(ExamCategory.PER)
        private set

    private val _subject = MutableStateFlow(ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE)
    private val _mode = MutableStateFlow(ExamSubMode.ALL_QUESTIONS)

    private val _examId = MutableStateFlow("")
    private val _examResult = MutableStateFlow(ExamResultUi(category = selectedCategory, type = ExamResultType.BySubject))

    private val _questionsUi = mutableStateListOf<QuestionUiDto>()

    private val _questionsNumbers = mutableStateListOf<QuestionNumberUiDto>()
    val questionsNumbers: List<QuestionNumberUiDto> = _questionsNumbers

    private val _currentQuestion = MutableStateFlow(QuestionUiDto(id = ""))
    val currentQuestion = _currentQuestion.asStateFlow()

    fun isSelectedOptionCorrect(): Boolean {
        return currentQuestion.value.options.first { it.selected }.isCorrect
    }

    private fun getQuestionsBySubjectAndMode(): List<QuestionUiDto> {
        if (_questionsUi.isEmpty()) {
            viewModelScope.launch {
                val questionsBySubject = if (_mode.value == ExamSubMode.ALL_QUESTIONS) {
                    examRepository.getQuestionsBySubject(_subject.value)
                } else {
                    examRepository.getUnansweredAndIncorrectQuestionsBySubject(_subject.value)
                }

                val questionsUi = questionsBySubject.map {
                    it.toQuestionUiDto().copy(questionNumber = questionsBySubject.indexOf(it) + 1)
                }
                val numbers = questionsUi.map { it.toQuestionNumberUiDto() }
                _questionsUi.clear()
                _questionsUi.addAll(questionsUi)
                _questionsNumbers.clear()
                _questionsNumbers.addAll(numbers)

            }
        }

        if (_questionsUi.isNotEmpty() && _currentQuestion.value.questionNumber == 0) {
            _currentQuestion.value = _questionsUi.first()
        }

        return _questionsUi
    }

    fun getCurrentQuestion(): QuestionUiDto {
        return _currentQuestion.value
    }

    fun updateCategory(categoryId: CategoryId) {
        selectedCategory = ExamCategory.valueOf(categoryId)
    }

    fun updateSubject(subject: String) {
        _subject.value = ExamSubject.valueOfTitle(subject)
        getQuestionsBySubjectAndMode()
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
            _currentQuestion.value = _questionsUi[currentIndex + 1]
        }
    }

    fun saveAnswer() {
        viewModelScope.launch {
            if (isFirstQuestion() || _examId.value == "") {
                val examResult = _examResult.value.toExamResult()
                _examId.value = examRepository.upsertExamResult(examResult)
            }

            val answer = currentQuestion.value.toAnswer().copy(
                examResultId = _examId.value
            )
            examRepository.upsertAnswer(answer, _examId.value)
        }
    }

    private fun isFirstQuestion(): Boolean {
        return currentQuestion.value.questionNumber == 1
    }

    fun isLastQuestion(): Boolean {
        return currentQuestion.value.questionNumber == _questionsNumbers.size
    }

    fun updateMode(mode: String) {
        _mode.value = ExamSubMode.valueOf(mode)
    }
}