package com.sergius.core.domain.exam

data class SubjectWithStatistics(
    val id: String,
    val subject: ExamSubject,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val unansweredQuestions: Int = totalQuestions - correctAnswers - incorrectAnswers,
    val completionPercentage: Int = (correctAnswers * 100) / totalQuestions
)
