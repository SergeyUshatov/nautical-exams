package com.sergius.exam.network

import com.sergius.core.domain.exam.Exam
import com.sergius.core.domain.exam.ExamCategory
import com.sergius.core.domain.exam.toQuestion

fun ExamDto.toExam(): Exam {
    return Exam(
        id = id,
        year = year,
        month = month,
        liberated = liberated,
        category = ExamCategory.valueOf(category),
        examNumber = examNumber,
        questions = questions.map { it.toQuestion() }
    )
}

fun Exam.toCreateRunRequest(): CreateExamRequest {
    return CreateExamRequest(
        id = id!!,
        year = year,
        month = month,
        liberated = liberated,
        category = category.name,
        examNumber = examNumber
    )
}