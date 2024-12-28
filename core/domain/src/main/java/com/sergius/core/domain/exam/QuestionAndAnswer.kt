package com.sergius.core.domain.exam

data class QuestionAndAnswer(
    val question: Question,
    val answer: Answer,
    val options: List<QuestionOption>
)
