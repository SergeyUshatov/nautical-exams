package com.sergius.exam.network

import kotlinx.serialization.Serializable
import java.time.Month

@Serializable
data class CreateExamRequest(
    val id: String,
    val year: Int,
    val month: Month,
    val liberated: Boolean,
    val category: String,
    val examNumber: Int
)
