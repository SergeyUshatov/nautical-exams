package com.sergius.core.domain.exam

enum class ExamCategory {
    PNB,
    PER,
    PY,
    CY;

    companion object {
        val allCategories = listOf(PNB, PER, PY, CY)
    }
}