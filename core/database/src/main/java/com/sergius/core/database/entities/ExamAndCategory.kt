package com.sergius.core.database.entities

import androidx.room.Embedded
import androidx.room.Relation

data class ExamAndCategory(
    @Embedded val category: ExamCategoryEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "categoryId"
    )
    val exam: ExamEntity
)
