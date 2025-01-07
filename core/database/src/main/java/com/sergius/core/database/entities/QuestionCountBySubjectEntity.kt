package com.sergius.core.database.entities

import com.sergius.core.domain.exam.ExamSubject

data class QuestionCountBySubjectEntity(
    val subject: ExamSubject,
    val count: Int
)
