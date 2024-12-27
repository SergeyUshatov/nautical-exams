package com.sergius.core.database.entities

import androidx.room.Embedded
import androidx.room.Relation

data class QuestionAndAnswerEntity(
    @Embedded val question: QuestionEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "questionId"
    )
    val answer: AnswerEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "questionId"
    )
    val options: List<QuestionOptionEntity>
)
