package com.sergius.exam.domain

import com.sergius.core.domain.exam.SubjectWithStatistics

data class ExamSubjectUi(
    val subjectWithStats: SubjectWithStatistics,
    val onClick: () -> Unit = {}
)