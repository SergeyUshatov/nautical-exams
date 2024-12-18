package com.sergius.exam.network

import kotlinx.serialization.Serializable
import org.bson.types.ObjectId
import java.time.Month

@Serializable
data class ExamDto(
    val id: String? = ObjectId.get().toString(),
    val year: Int,
    val month: Month,
    val liberated: Boolean,
    val category: String,
    val examNumber: Int,
    val questions: List<QuestionDto>
)

