package com.sergius.exam.presentation.exam_by_subject

import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.ExamSubMode
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.exam.domain.QuestionNumberUiDto
import com.sergius.exam.domain.QuestionUiDto

data class ExamBySubjectState(
    val isLoading: Boolean = false,
    val userId: String? = null,
    val examId: String? = null,
    val mode: ExamSubMode = ExamSubMode.ALL_QUESTIONS,
    val subject: ExamSubject = ExamSubject.PNB_PER_NAUTICAL_NOMENCLATURE,
    val selectedCategory: ExamCategory = ExamCategory.UNDEFINED,
    val questions: List<QuestionUiDto> = listOf(),
    val currentQuestion: QuestionUiDto = QuestionUiDto(id = "null"),
    val questionsNumbers: List<QuestionNumberUiDto> = listOf(),
    val isPremiumUser: Boolean = false
) {
    fun isLastQuestion(): Boolean {
        return currentQuestion.questionNumber == questionsNumbers.size
    }
}