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

                questionsBySubject.collect {
                    val questions = it.map { question ->
                        question.toQuestionUiDto()
                            .copy(questionNumber = it.indexOf(question) + 1)
                    }
                    _questionsUi.addAll(questions)
                }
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

    fun getQuestionsNumbers(): List<QuestionNumberUiDto> {
        if (_questionsNumbers.isEmpty()) {
            val map = _questionsUi.map { it.toQuestionNumberUiDto() }
            _questionsNumbers.addAll(map)
        }

        return _questionsNumbers
    }

    fun updateSubject(string: String) {
        _subject.value = string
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
            val result = examRepository.upsertAnswer(answer)
            println(result)
        }
    }

    fun isLastQuestion(): Boolean {
        return currentQuestion.value.questionNumber == _questionsNumbers.size
    }

    fun updateMode(mode: String) {
        _mode.value = ExamSubMode.valueOf(mode)
    }
}