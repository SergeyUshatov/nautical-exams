package com.sergius.core.database.entities

import androidx.room.Embedded
import androidx.room.Relation

data class QuestionAndSubject(
    @Embedded val subject: QuestionSubjectEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "subjectId"
    )
    val question: QuestionEntity
)
