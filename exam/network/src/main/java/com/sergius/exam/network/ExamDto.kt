package com.sergius.exam.network

import android.annotation.SuppressLint
import com.sergius.core.domain.exam.QuestionDto
import kotlinx.serialization.Serializable
import org.bson.types.ObjectId
import java.time.Month

@SuppressLint("UnsafeOptInUsageError")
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

