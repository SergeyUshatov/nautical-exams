package com.sergius.exam.presentation.exam_by_subject

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.presentation.ui.QuestionNumberUiDto
import com.sergius.core.presentation.ui.QuestionUiDto
import com.sergius.exam.presentation.mappers.toAnswer
import com.sergius.exam.presentation.mappers.toQuestionNumberUiDto
import com.sergius.exam.presentation.mappers.toQuestionUiDto
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExamBySubjectViewModel(
    private val examRepository: ExamRepository
) : ViewModel() {

    private val _subject = MutableStateFlow("")
    private val _mode = MutableStateFlow(ExamSubMode.ALL_QUESTIONS)

    private val _questionsUi = mutableStateListOf<QuestionUiDto>()

    private val _questionsNumbers = mutableStateListOf<QuestionNumberUiDto>()
    val questionsNumbers: List<QuestionNumberUiDto> = _questionsNumbers

    private val _currentQuestion = MutableStateFlow(QuestionUiDto())
    val currentQuestion = _currentQuestion.asStateFlow()

    private fun getQuestionsBySubjectAndMode(): List<QuestionUiDto> {
        if (_questionsUi.isEmpty() && _subject.value.isNotEmpty()) {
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

    fun updateSubject(subject: String) {
        _subject.value = subject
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
            val answer = currentQuestion.value.toAnswer()
            examRepository.upsertAnswer(answer)
        }
    }

    fun isLastQuestion(): Boolean {
        return currentQuestion.value.questionNumber == _questionsNumbers.size
    }

    fun updateMode(mode: String) {
        _mode.value = ExamSubMode.valueOf(mode)
    }
}