package com.sergius.core.domain.exam

data class  ExamResult(
    val id: String? = null,
    val createdAt: Long? = null,
    val category: ExamCategory,
    val type: ExamResultType,
    val userId: String,
    val answers: List<AnswerDetails> = emptyList(),
)
