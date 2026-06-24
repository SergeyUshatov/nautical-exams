package com.sergius.core.domain.exam

import kotlinx.serialization.Serializable

@Serializable
data class QuestionDto(
    val id: String? = null,
    val year: Int,
    val month: String,
    val liberated: Boolean,
    val category: String,
    val examNumber: String,
    val examNumberInt: Int,
    val subject: String,
    val questionNumber: Int,
    val question: String,
    val options: List<QuestionOptionDto>
)