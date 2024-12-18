package com.sergius.core.database

import com.sergius.core.database.entities.ExamEntity
import com.sergius.core.domain.exam.Exam
import java.util.UUID

fun ExamEntity.toExam(): Exam {
    return Exam(
        id = id,
        year = year,
        month = month,
        liberated = liberated,
        categoryId = categoryId,
        examNumber = examNumber
    )
}

fun Exam.toExamEntity(): ExamEntity {
    return ExamEntity(
        id = id ?: UUID.randomUUID().toString(),
        year = year,
        month = month,
        liberated = liberated,
        categoryId = categoryId,
        examNumber = examNumber
    )
}