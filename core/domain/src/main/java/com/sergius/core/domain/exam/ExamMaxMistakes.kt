package com.sergius.core.domain.exam

enum class ExamMaxMistakes(val maxMistakes: Int) {
    PNB(10),
    PER(13),
    PER_REDUCED(3),
    PY(12),
    CY(12)
}