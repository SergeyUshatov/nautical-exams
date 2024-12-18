package com.sergius.exam.network

import kotlinx.serialization.Serializable

@Serializable
data class ExamGroupBy(
    val year: Int,
    val month: String,
    val liberated: Boolean,
    val category: String,
    val examNumber: Int
)
