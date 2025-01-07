package com.sergius.core.domain.exam

data class Question(
    val id: String? = null,
    val question: String,
    val subject: ExamSubject,
    val options: List<QuestionOption>,
    val examId: String? = null
)
