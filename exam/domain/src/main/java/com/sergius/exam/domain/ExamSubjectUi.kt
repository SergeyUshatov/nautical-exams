package com.sergius.exam.domain

import com.sergius.core.domain.exam.ExamSubject

data class ExamSubjectUi(
    val subject: ExamSubject,
    val onClick: () -> Unit = {}
)
