package com.sergius.exam.presentation.exam_by_subject

import com.sergius.core.domain.exam.ExamRepository
import com.sergius.core.domain.exam.Question
import com.sergius.exam.fakes.ExamRepositoryFake
import com.sergius.exam.presentation.mappers.toQuestionNumberUiDto
import com.sergius.exam.presentation.mappers.toQuestionUiDto

fun ExamRepository.getTestQuestions(): List<Question> {
    return (this as ExamRepositoryFake).testListOfQuestion
}

fun ExamRepository.getTestQuestionsNumbers(): List<Int> {
    return (this as ExamRepositoryFake).getTestQuestions()
        .map { it.toQuestionUiDto().copy(questionNumber = testListOfQuestion.indexOf(it) + 1) }
        .map { it.toQuestionNumberUiDto().questionNumber }
        .toList()
}