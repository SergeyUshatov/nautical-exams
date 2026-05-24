package com.sergius.exam.presentation.simulate_exam

import com.sergius.core.domain.exam.Answer
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionUiDto

data class ExamSimulationState(
    val isLoading: Boolean = false,
    val userId: String = "null",
    val examId: String = "",
    val selectedCategory: ExamCategory = ExamCategory.UNDEFINED,
    val questions: List<QuestionUiDto> = listOf(),
    val currentQuestion: QuestionUiDto = QuestionUiDto(id = "null"),
    val questionsNumbers: List<QuestionNumberUiDto> = listOf(),
    val answers: List<Answer> = listOf(),
    val isPremiumUser: Boolean = false
) {
    fun isLastQuestion(): Boolean {
        return currentQuestion.questionNumber == questionsNumbers.size
    }
}