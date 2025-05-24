package com.sergius.exam.presentation.exam_by_subject

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.sergius.core.domain.AppSettings
import com.sergius.core.domain.coroutine.CloseableCoroutineScope
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.ExamResultType
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.util.ResultState
import com.sergius.exam.domain.ExamResultUi
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionUiDto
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

class ExamBySubjectViewModel(
    private val examRepository: ExamRepository,
    private val appSettings: AppSettings,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val coroutineScope: CoroutineScope = CloseableCoroutineScope(SupervisorJob() + dispatcher)
) : ViewModel() {
    private val _isStarted = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .onStart {
            userId = appSettings.getCurrentUserId()
            selectedCategory = appSettings.getSelectedCategory()
            initQuestionsBySubjectAndMode()
        }
        .stateIn(coroutineScope, SharingStarted.WhileSubscribed(2000), false)

    var selectedCategory by mutableStateOf(ExamCategory.UNDEFINED)
        private set

    var subject by mutableStateOf(ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE)
        private set

    private val _mode = MutableStateFlow(ExamSubMode.ALL_QUESTIONS)

    private var userId by mutableStateOf("")
    private val _examId = MutableStateFlow("")
    private val _examResult = mutableStateOf(ExamResultUi(category = selectedCategory, type = ExamResultType.BySubject))

    private val _questionsUi = mutableStateListOf<QuestionUiDto>()

    private val _questionsNumbers = mutableStateListOf<QuestionNumberUiDto>()
    val questionsNumbers: List<QuestionNumberUiDto> = _questionsNumbers

    var currentQuestion = mutableStateOf(QuestionUiDto(id = "", userId = ""))
        private set

    fun start(mode: String, subject: String) {
        coroutineScope.launch(dispatcher) {
            if (!_isStarted.value) {
                _isStarted.value = true
                Timber.e("Started exam by subject with mode: $mode and subject: $subject")
                updateMode(mode)
                updateSubject(subject)
                _isLoading.value = true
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
        val selectedOption = currentQuestion.value.options.first { it.selected }
        val isCorrect = selectedOption.isCorrect
        Timber.i("Checking selected option: ${selectedOption.answerOption}, is correct: $isCorrect")
        return isCorrect
    }

    private fun initQuestionsBySubjectAndMode(): List<QuestionUiDto> {
        coroutineScope.launch(dispatcher) {
            _isLoading.value = true
            if (_questionsUi.isEmpty()) {
                val questionsBySubject = if (_mode.value == ExamSubMode.ALL_QUESTIONS) {
                    examRepository.getQuestionsBySubject(subject)
                } else {
                    examRepository.getUnansweredAndIncorrectQuestionsBySubject(subject, userId)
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

            if (_questionsUi.isNotEmpty() && currentQuestion.value.questionNumber == 0) {
                currentQuestion.value = _questionsUi.first()
            }

            _isLoading.value = false
        }

        return _questionsUi
    }

    private fun updateSubject(newSubject: String) {
        Timber.i("Updating subject to: $newSubject")
        subject = ExamSubject.valueOfTitle(newSubject)
    }

    fun wait(timeToWait: Long = 1000, postWait: () -> Unit) {
        Timber.i("Waiting to proceed to next question")
        coroutineScope.launch(dispatcher) {
            delay(timeToWait)
            postWait()
        }
    }

    fun proceedToTheNextQuestion() {
        coroutineScope.launch(dispatcher) {
//            _isLoading.value = true
            Timber.i("Proceeding To The Next Question")
            if (!isLastQuestion()) {
                val currentIndex = _questionsUi.indexOf(currentQuestion.value)
                currentQuestion.value = _questionsUi[currentIndex + 1]
                currentQuestion.value.answered = false
            }
//            _isLoading.value = false
        }
    }

    fun saveAnswer(onError: () -> Unit = {}) {
        coroutineScope.launch(dispatcher) {
            Timber.i("Saving answer")
            if (_examId.value == "" || currentQuestion.value.questionNumber == 1) {
                val examResult = _examResult.value.toExamResult().copy(userId = userId, category = selectedCategory)
                _examId.value = examRepository.upsertExamResult(examResult)
                Timber.i("Exam pre saved with exam id: ${_examId.value}, userId: $userId, category: $selectedCategory")
            }

            val answer = currentQuestion.value.toAnswer().copy(
                examResultId = _examId.value,
                userId = userId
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

    fun isLastQuestion(): Boolean {
        return currentQuestion.value.questionNumber == _questionsNumbers.size
    }

    private fun updateMode(mode: String) {
        _mode.value = ExamSubMode.valueOf(mode)
    }
}