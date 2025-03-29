package com.sergius.exam.domain

import com.sergius.core.domain.exam.SubjectWithStatistics

data class ExamSubjectStatisticsUi(
    val subjectWithStats: SubjectWithStatistics,
    val onClick: () -> Unit = {}
)