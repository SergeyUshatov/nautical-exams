package com.sergius.exam.domain

import com.sergius.core.domain.exam.ExamStatus

data class ExamHistoryUI(
    val id: String,
    val correctAnswers: Int,
    val totalQuestions: Int,
    val date: String,
    val status: ExamStatus,
    val onClick: () -> Unit
)
