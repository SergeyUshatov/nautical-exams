package com.sergius.exam.network

import kotlinx.serialization.Serializable

@Serializable
data class QuestionsResponseDto(
    val timestamp: String? = null,
    val statusCode: Int? = null,
    val message: String? = null,
    val data: QuestionsDto? = null,
    val error: ErrorDto? = null
)
