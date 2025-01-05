package com.sergius.core.database.entities

import androidx.room.Embedded
import androidx.room.Relation

data class ExamResultWithAnswersEntity(
    @Embedded val examResult: ExamResultEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "examResultId"
    )
    val answers: List<AnswerEntity>,
)