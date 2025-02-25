package com.sergius.core.database.entities

import androidx.room.Embedded
import androidx.room.Relation
import com.sergius.core.domain.exam.ExamResult

data class UserWithExamResult(
    @Embedded val user: UserEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "userId"
    )
    val examResult: ExamResult
)
