package com.sergius.core.domain.exam

enum class ExamCategory {
    PNB,
    PER,
    PER_Reducido,
    PY,
    CY,
    UNDEFINED;

    companion object {
        val allCategories = listOf(PNB, PER, PER_Reducido, PY, CY, UNDEFINED)
    }
}