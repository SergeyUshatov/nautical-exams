package com.sergius.exam.network

import android.annotation.SuppressLint
import com.sergius.core.domain.exam.ExamSubject
import com.sergius.core.domain.exam.Question
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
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

fun QuestionDto.toQuestion(): Question {
    return Question(
        id = id,
        question = question,
        subject = ExamSubject.entries.find { it.title == subject && it.name.contains(category) }!!,
        options = options.map { it.toQuestionOption() }
    )
}