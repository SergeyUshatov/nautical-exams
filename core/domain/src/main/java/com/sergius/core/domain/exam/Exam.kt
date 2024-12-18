package com.sergius.core.domain.exam

import java.time.Month

data class Exam(
    val id: String? = null,
    val year: Int,
    val month: Month,
    val liberated: Boolean,
    val categoryId: String,
    val examNumber: String
)