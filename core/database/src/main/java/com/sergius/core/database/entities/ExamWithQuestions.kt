package com.sergius.core.database.entities

import androidx.room.Embedded
import androidx.room.Relation

data class ExamWithQuestions(
    @Embedded val exam: ExamEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "examId"
    )
    val questions: List<QuestionEntity>
)
