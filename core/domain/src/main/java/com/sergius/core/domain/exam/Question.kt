package com.sergius.core.domain.exam

data class Question(
    val id: String? = null,
    val question: String,
    val subject: String,
    val options: List<QuestionOption> = emptyList(),
    val examId: String? = null
)
