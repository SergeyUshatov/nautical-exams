package com.sergius.core.domain.exam

import kotlinx.serialization.Serializable

@Serializable
data class ExamGroupBy(
    val year: Int,
    val month: String,
    val liberated: Boolean,
    val category: String,
    val examNumber: Int
)