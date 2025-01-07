package com.sergius.core.domain.exam

data class ExamHistory(
    val id: String,
    val category: ExamCategory,
    val correctAnswers: Int,
    val totalQuestions: Int,
    val date: Long,
)
